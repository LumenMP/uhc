package dev.lumenmp.uhc.menu.rules.border;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.menu.MenuIcons;
import dev.lumenmp.uhc.menu.numeric.NumericSetting;
import dev.lumenmp.uhc.menu.numeric.NumericSettingMenu;
import dev.lumenmp.uhc.menu.rules.RulesMenu;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.window.Window;

import java.util.Locale;

import static dev.lumenmp.uhc.configuration.BorderConfiguration.FINAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.INITIAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.SHRINK_SPEED_OPTION;

public final class BorderMenu {

    private static final TranslationKey KEY = RulesMenu.KEY.append("border");
    private static final double SPEED_PRECISION = 10;
    private static final int MIN_SPEED = 1;
    private static final int MAX_SPEED = 100;

    private final LumenPlayer player;
    private final UltraHardcoreGame game;
    private final Runnable openPreviousMenu;

    public BorderMenu(final LumenPlayer player, final UltraHardcoreGame game, final Runnable openPreviousMenu) {
        this.player = player;
        this.game = game;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # @ @ . @ @ # #",
                        "# @ i f . s . @ #",
                        "# # @ @ < @ @ # #")
                .addIngredient('#', MenuIcons.filler(Material.CYAN_STAINED_GLASS_PANE))
                .addIngredient('@', MenuIcons.filler(Material.GRAY_STAINED_GLASS_PANE))
                .addIngredient('i', NumericSettingMenu.button(this.player, this.initialSize(), this::open))
                .addIngredient('f', NumericSettingMenu.button(this.player, this.finalSize(), this::open))
                .addIngredient('s', NumericSettingMenu.button(this.player, this.speed(), this::open))
                .addIngredient('<', MenuButtons.previousMenu(this.openPreviousMenu))
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(KEY.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private NumericSetting initialSize() {
        return new NumericSetting(
                KEY.append("initial"),
                Material.LIGHT_BLUE_STAINED_GLASS,
                Material.GREEN_STAINED_GLASS_PANE,
                INITIAL_SIZE_OPTION::value,
                size -> {
                    if (this.game.match().phase().joinResult() == JoinResult.ALLOWED) {
                        INITIAL_SIZE_OPTION.value(Math.max(size, FINAL_SIZE_OPTION.value()));
                    }
                },
                String::valueOf,
                10,
                10,
                50,
                100);
    }

    private NumericSetting finalSize() {
        return new NumericSetting(
                KEY.append("final"),
                Material.RED_STAINED_GLASS,
                Material.RED_STAINED_GLASS_PANE,
                FINAL_SIZE_OPTION::value,
                size -> FINAL_SIZE_OPTION.value(Math.min(size, INITIAL_SIZE_OPTION.value())),
                String::valueOf,
                10,
                10,
                50,
                100);
    }

    private NumericSetting speed() {
        return new NumericSetting(
                KEY.append("shrink_speed"),
                Material.FEATHER,
                Material.CYAN_STAINED_GLASS_PANE,
                () -> (int) Math.round(SHRINK_SPEED_OPTION.value() * SPEED_PRECISION),
                speed -> SHRINK_SPEED_OPTION.value(Math.clamp(speed, MIN_SPEED, MAX_SPEED) / SPEED_PRECISION),
                speed -> String.format(Locale.ROOT, "%.1f", speed / SPEED_PRECISION),
                1,
                1,
                5,
                10);
    }
}
