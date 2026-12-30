package dev.lumenmp.uhc.menu.whitelist;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.menu.PagedWindows;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.MenuIcons;
import dev.lumenmp.uhc.whitelist.WhitelistEntry;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import xyz.xenondevs.invui.gui.Markers;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static net.kyori.adventure.text.Component.text;

public final class WhitelistMenu {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.MENU_KEY.append("whitelist");
    private static final TranslationKey ENTRY_KEY = KEY.append("entry");
    private static final TranslationKey FILTER_KEY = KEY.append("filter");
    private static final TranslationKey OFFLINE_KEY = KEY.append("offline");

    private final LumenPlayer player;
    private final UltraHardcoreGame game;
    private final WhitelistService whitelistService;
    private final PagedGui<Item> gui;
    private final ItemProvider filler = MenuIcons.filler(Material.GRAY_STAINED_GLASS_PANE);
    private final Item offlineItem;

    private boolean offlineOnly;

    public WhitelistMenu(
            final LumenPlayer player, final UltraHardcoreGame game, final WhitelistService whitelistService) {
        this.player = player;
        this.game = game;
        this.whitelistService = whitelistService;
        this.offlineItem = this.offlineItem();
        this.gui = PagedGui.itemsBuilder()
                .setStructure(
                        "# # @ @ f @ @ # #",
                        "# x x x x x x x #",
                        "o x x x x x x x @",
                        "# x x x x x x x #",
                        "# # @ < @ > @ # #")
                .addIngredient('#', MenuIcons.filler(Material.CYAN_STAINED_GLASS_PANE))
                .addIngredient('@', this.filler)
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('f', this.filterItem())
                .addIngredient('o', this.offlineItem)
                .applyPreset(MenuButtons.pagination(this.filler))
                .setContent(this.entryItems())
                .build();
    }

    public void open() {
        PagedWindows.create(this.player, KEY.append("title"), this.gui).open();
    }

    private List<Item> entryItems() {
        return this.whitelistService.entries().stream()
                .filter(entry -> !this.offlineOnly || !this.isOnline(entry))
                .sorted(Comparator.comparing(WhitelistEntry::name, String.CASE_INSENSITIVE_ORDER))
                .map(this::entryItem)
                .toList();
    }

    private Item entryItem(final WhitelistEntry entry) {
        final boolean online = this.isOnline(entry);
        final Component executor = entry.executor() == null
                ? this.player.render(ENTRY_KEY.append("console"))
                : text(this.game.playerName(entry.executor()));
        final String source = entry.source().name().toLowerCase(Locale.ROOT);
        return Item.builder()
                .setItemProvider(MenuIcons.icon(
                                this.player,
                                Material.PLAYER_HEAD,
                                ENTRY_KEY,
                                this.player.render(ENTRY_KEY.append(online ? "online" : "offline")),
                                this.player.render(ENTRY_KEY.append("executor"), executor),
                                this.player.render(ENTRY_KEY.append("source").append(source)))
                        .setCustomName(this.player.render(ENTRY_KEY.append("name"), text(entry.name())))
                        .set(
                                DataComponentTypes.PROFILE,
                                ResolvableProfile.resolvableProfile()
                                        .uuid(entry.id())
                                        .build())
                        .hideTooltip(DataComponentTypes.PROFILE))
                .addClickHandler((_, click) -> {
                    if (click.clickType() == ClickType.DROP) {
                        this.whitelistService.unwhitelist(entry.id());
                        this.gui.setContent(this.entryItems());
                    }
                })
                .build();
    }

    private Item filterItem() {
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                                this.player,
                                Material.HOPPER,
                                FILTER_KEY,
                                this.player.render(FILTER_KEY.append(this.offlineOnly ? "offline" : "all")))
                        .setGlint(this.offlineOnly))
                .addClickHandler((item, _) -> {
                    this.offlineOnly = !this.offlineOnly;
                    item.notifyWindows();
                    this.offlineItem.notifyWindows();
                    this.gui.setPage(0);
                    this.gui.setContent(this.entryItems());
                })
                .build();
    }

    private Item offlineItem() {
        return Item.builder()
                .setItemProvider(_ ->
                        this.offlineOnly ? MenuIcons.icon(this.player, Material.PAPER, OFFLINE_KEY) : this.filler)
                .addClickHandler(_ -> {
                    if (this.offlineOnly) {
                        this.sendOfflinePlayers();
                    }
                })
                .build();
    }

    private void sendOfflinePlayers() {
        final List<String> names = this.whitelistService.entries().stream()
                .filter(entry -> !this.isOnline(entry))
                .map(WhitelistEntry::name)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        this.player.sendMessage(
                OFFLINE_KEY.append("list"),
                text(names.size()),
                text(String.join(", ", names)));
    }

    private boolean isOnline(final WhitelistEntry entry) {
        return this.game.plugin().getServer().getPlayer(entry.id()) != null;
    }
}
