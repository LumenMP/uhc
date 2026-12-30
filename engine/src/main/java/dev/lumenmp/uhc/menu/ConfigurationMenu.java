package dev.lumenmp.uhc.menu;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.numeric.NumericSetting;
import dev.lumenmp.uhc.menu.numeric.NumericSettingMenu;
import dev.lumenmp.uhc.menu.rules.RulesMenu;
import dev.lumenmp.uhc.menu.scenario.ScenarioMenu;
import dev.lumenmp.uhc.menu.team.TeamSettingsMenu;
import dev.lumenmp.uhc.phase.StartingPhase;
import dev.lumenmp.uhc.phase.WaitingPhase;
import org.bukkit.Material;
import org.bukkit.Server;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.window.Window;

import static dev.lumenmp.uhc.configuration.AccessConfiguration.WHITELIST_OPTION;

public final class ConfigurationMenu {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.MENU_KEY.append("configuration");
    private static final int MAX_SLOTS = 500;

    private final LumenPlayer player;
    private final UltraHardcoreGame game;

    public ConfigurationMenu(final LumenPlayer player, final UltraHardcoreGame game) {
        this.player = player;
        this.game = game;
    }

    public void open() {
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # . . . . . # #",
                        "# . . . s . . . #",
                        ". . . . . . . . .",
                        "c . . t r . . . .",
                        "# . . . . . . a #",
                        "# # . . g . . # #")
                .addIngredient('#', MenuIcons.filler(Material.ORANGE_STAINED_GLASS_PANE))
                .addIngredient('s', NumericSettingMenu.button(this.player, this.slots(), this::open))
                .addIngredient('c', this.scenariosItem())
                .addIngredient('t', this.teamsItem())
                .addIngredient('r', this.rulesItem())
                .addIngredient('a', this.accessItem())
                .addIngredient('g', this.startItem())
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(KEY.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private NumericSetting slots() {
        final Server server = this.game.plugin().getServer();
        return new NumericSetting(
                UltraHardcoreTranslationKeys.MENU_KEY.append("slots"),
                Material.PLAYER_HEAD,
                Material.LIME_STAINED_GLASS_PANE,
                server::getMaxPlayers,
                slots -> server.setMaxPlayers(
                        Math.clamp(slots, Math.max(1, server.getOnlinePlayers().size()), MAX_SLOTS)),
                String::valueOf,
                1,
                1,
                3,
                5);
    }

    private Item scenariosItem() {
        return Item.builder()
                .setItemProvider(MenuIcons.icon(this.player, Material.WRITABLE_BOOK, KEY.append("scenarios"))
                        .setGlint(true))
                .addClickHandler(_ -> new ScenarioMenu(this.player, this.game.scenarioService(), this::open).open())
                .build();
    }

    private Item teamsItem() {
        return Item.builder()
                .setItemProvider(MenuIcons.icon(this.player, Material.RED_BANNER, KEY.append("teams")))
                .addClickHandler(_ -> new TeamSettingsMenu(this.player, this.game, this::open).open())
                .build();
    }

    private Item rulesItem() {
        return Item.builder()
                .setItemProvider(MenuIcons.icon(this.player, Material.COMPARATOR, KEY.append("rules"))
                        .setGlint(true))
                .addClickHandler(_ -> new RulesMenu(this.player, this.game, this::open).open())
                .build();
    }

    private Item accessItem() {
        final TranslationKey key = KEY.append("access");
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                                this.player,
                                Material.MINECART,
                                key,
                                this.player.render(key.append(WHITELIST_OPTION.value() ? "closed" : "public")))
                        .setGlint(!WHITELIST_OPTION.value()))
                .addClickHandler((item, _) -> {
                    WHITELIST_OPTION.value(!WHITELIST_OPTION.value());
                    item.notifyWindows();
                })
                .build();
    }

    private Item startItem() {
        return Item.builder()
                .setItemProvider(_ -> this.startIcon())
                .addClickHandler((item, _) -> {
                    final Match match = this.game.match();
                    if (this.game.cancelCountdown(match)) {
                        item.notifyWindows();
                    } else if (this.game.startCountdown(match)) {
                        this.player.player().closeInventory();
                    }
                })
                .build();
    }

    private ItemProvider startIcon() {
        final Phase phase = this.game.match().phase();
        if (phase instanceof StartingPhase) {
            return new ItemBuilder(Material.RED_DYE).setCustomName(this.player.render(KEY.append("cancel")));
        }
        if (phase instanceof WaitingPhase) {
            return new ItemBuilder(Material.LIME_DYE).setCustomName(this.player.render(KEY.append("start")));
        }
        return ItemProvider.EMPTY;
    }
}
