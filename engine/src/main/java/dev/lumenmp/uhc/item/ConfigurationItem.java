package dev.lumenmp.uhc.item;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.item.CustomItem;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.ConfigurationMenu;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

import static net.kyori.adventure.text.Component.empty;

public final class ConfigurationItem extends CustomItem {

    public static final int SLOT = 4;

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.ITEM_KEY.append("configuration");

    private final UltraHardcoreGame game;

    public ConfigurationItem(final UltraHardcoreGame game) {
        super("uhc_configuration");
        this.game = game;
    }

    @Override
    public ItemStack buildIcon(final LumenPlayer player) {
        final ItemStack item = ItemStack.of(Material.COMPARATOR);
        item.editMeta(meta -> {
            meta.displayName(player.render(KEY.append("name")));
            meta.lore(List.of(empty(), player.render(KEY.append("description")), empty()));
            meta.setEnchantmentGlintOverride(true);
        });
        return item;
    }

    @Override
    public void onInteract(final LumenPlayer player, final PlayerInteractEvent event) {
        event.setCancelled(true);
        if (event.getAction().isRightClick()
                && this.game.hasHostAccess(event.getPlayer().getUniqueId())) {
            new ConfigurationMenu(player, this.game).open();
        }
    }

    @Override
    public void onDrop(final LumenPlayer player, final PlayerDropItemEvent event) {
        event.setCancelled(true);
    }

    @Override
    public void onHandSwap(final LumenPlayer player, final PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
    }

    @Override
    public void onInventoryClick(final LumenPlayer player, final InventoryClickEvent event) {
        event.setCancelled(true);
    }
}
