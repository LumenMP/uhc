package dev.lumenmp.uhc.menu.team;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.team.TeamDisplay;
import dev.lumenmp.game.team.TeamDisplayService;
import dev.lumenmp.game.team.TeamService;
import dev.lumenmp.game.team.TeamSettings;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.MenuIcons;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.window.Window;

import java.util.function.BiFunction;
import java.util.function.Function;

import static net.kyori.adventure.text.Component.text;

public final class TeamSettingsMenu {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.MENU_KEY.append("teams");
    private static final TranslationKey DISPLAY_KEY = KEY.append("display");
    private static final TranslationKey SIZE_KEY = KEY.append("size");

    private final LumenPlayer player;
    private final Match match;
    private final TeamService teamService;
    private final TeamDisplayService teamDisplayService;
    private final Runnable openPreviousMenu;

    public TeamSettingsMenu(final LumenPlayer player, final UltraHardcoreGame game, final Runnable openPreviousMenu) {
        this.player = player;
        this.match = game.match();
        this.teamService = this.match.teamService();
        this.teamDisplayService = game.ultraHardcore().gameEngine().teamDisplayService();
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # . . . . . # #",
                        "# . d i s f r . #",
                        "# # . . < . . # #")
                .addIngredient('#', MenuIcons.filler(Material.LIME_STAINED_GLASS_PANE))
                .addIngredient('d', this.displayItem())
                .addIngredient(
                        'i',
                        this.toggle(
                                Material.CHEST,
                                KEY.append("inventory"),
                                TeamSettings::inventory,
                                TeamSettings::withInventory))
                .addIngredient('s', this.sizeItem())
                .addIngredient(
                        'f',
                        this.toggle(
                                Material.DIAMOND_SWORD,
                                KEY.append("friendly_fire"),
                                TeamSettings::friendlyFire,
                                TeamSettings::withFriendlyFire))
                .addIngredient('r', this.randomItem())
                .addIngredient('<', MenuButtons.previousMenu(this.openPreviousMenu))
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(KEY.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private Item toggle(
            final Material material,
            final TranslationKey key,
            final Function<TeamSettings, Boolean> value,
            final BiFunction<TeamSettings, Boolean, TeamSettings> update) {
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                        this.player, material, key, this.status(key, value.apply(this.teamService.settings()))))
                .addClickHandler((item, _) -> {
                    final TeamSettings settings = this.teamService.settings();
                    this.teamService.settings(update.apply(settings, !value.apply(settings)));
                    item.notifyWindows();
                })
                .build();
    }

    private Item displayItem() {
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                        this.player,
                        Material.ENDER_EYE,
                        DISPLAY_KEY,
                        this.teamDisplayService.displays().stream()
                                .map(this::displayOption)
                                .toArray(Component[]::new)))
                .addClickHandler((item, _) -> {
                    final TeamSettings settings = this.teamService.settings();
                    final TeamDisplay nextDisplay = this.teamDisplayService.nextDisplay(settings.display());
                    this.teamService.settings(settings.withDisplay(nextDisplay));
                    item.notifyWindows();
                })
                .build();
    }

    private Component displayOption(final TeamDisplay display) {
        final boolean selected = display == this.teamService.settings().display();
        return this.player.render(
                DISPLAY_KEY.append(selected ? "selected" : "available"),
                this.player.render(DISPLAY_KEY.append("type").append(display.id())));
    }

    private Item randomItem() {
        final TranslationKey key = KEY.append("random");
        return Item.builder()
                .setItemProvider(_ -> MenuIcons.icon(
                        this.player,
                        Material.NAME_TAG,
                        key,
                        this.status(key, this.teamService.settings().random())))
                .addClickHandler((item, _) -> {
                    if (this.match.phase().joinResult() == JoinResult.ALLOWED) {
                        final TeamSettings settings = this.teamService.settings();
                        this.teamService.settings(settings.withRandom(!settings.random()));
                        item.notifyWindows();
                    }
                })
                .build();
    }

    private Item sizeItem() {
        return Item.builder()
                .setItemProvider(_ -> {
                    final int size = this.teamService.settings().size();
                    return MenuIcons.icon(
                            this.player,
                            Material.SADDLE,
                            SIZE_KEY,
                            this.player.render(
                                    SIZE_KEY.append("value"), text(size == 1 ? "FFA" : size + "vs" + size)));
                })
                .addClickHandler((item, click) -> {
                    if (this.match.phase().joinResult() == JoinResult.ALLOWED) {
                        this.resize(click.clickType());
                        item.notifyWindows();
                    }
                })
                .build();
    }

    private void resize(final ClickType clickType) {
        final TeamSettings settings = this.teamService.settings();
        if (clickType.isLeftClick()) {
            this.teamService.settings(settings.withSize(settings.size() + 1));
        } else if (clickType.isRightClick() && !settings.ffa()) {
            this.teamService.settings(settings.withSize(settings.size() - 1));
        }
    }

    private Component status(final TranslationKey key, final boolean enabled) {
        return this.player.render(key.append(enabled ? "enabled" : "disabled"));
    }
}
