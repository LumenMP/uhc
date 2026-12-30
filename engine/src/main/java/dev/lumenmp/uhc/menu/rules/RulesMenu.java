package dev.lumenmp.uhc.menu.rules;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.MenuIcons;
import dev.lumenmp.uhc.menu.numeric.NumericSetting;
import dev.lumenmp.uhc.menu.numeric.NumericSettingMenu;
import dev.lumenmp.uhc.menu.rules.border.BorderMenu;
import dev.lumenmp.uhc.menu.rules.disconnection.DisconnectionMenu;
import dev.lumenmp.uhc.option.Option;
import dev.lumenmp.uhc.timer.BorderTimer;
import dev.lumenmp.uhc.timer.InvincibilityTimer;
import dev.lumenmp.uhc.timer.PvPTimer;
import dev.lumenmp.uhc.util.TimeFormat;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.window.Window;

import java.time.Duration;

import static dev.lumenmp.uhc.configuration.BorderConfiguration.FINAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.INITIAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.SHRINK_SPEED_OPTION;
import static dev.lumenmp.uhc.configuration.DisconnectionConfiguration.TIME_OPTION;
import static dev.lumenmp.uhc.configuration.TimerConfiguration.BORDER_OPTION;
import static dev.lumenmp.uhc.configuration.TimerConfiguration.INVINCIBILITY_OPTION;
import static dev.lumenmp.uhc.configuration.TimerConfiguration.PVP_OPTION;
import static net.kyori.adventure.text.Component.text;

public final class RulesMenu {

    public static final TranslationKey KEY = UltraHardcoreTranslationKeys.MENU_KEY.append("rules");

    private final LumenPlayer player;
    private final UltraHardcoreGame game;
    private final Runnable openPreviousMenu;

    public RulesMenu(final LumenPlayer player, final UltraHardcoreGame game, final Runnable openPreviousMenu) {
        this.player = player;
        this.game = game;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # @ @ . @ @ # #",
                        "# @ . . . s b @ #",
                        ". . . . . . . . i",
                        "# @ . . . p d @ #",
                        "# # @ @ < @ @ # #")
                .addIngredient('#', MenuIcons.filler(Material.RED_STAINED_GLASS_PANE))
                .addIngredient('@', MenuIcons.filler(Material.GRAY_STAINED_GLASS_PANE))
                .addIngredient('s', this.button(this.shrinkDelay()))
                .addIngredient('b', this.borderItem())
                .addIngredient('i', this.button(this.invincibility()))
                .addIngredient('p', this.button(this.pvp()))
                .addIngredient('d', this.disconnectionItem())
                .addIngredient('<', MenuButtons.previousMenu(this.openPreviousMenu))
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(KEY.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private Item button(final NumericSetting setting) {
        return NumericSettingMenu.button(this.player, setting, this::open);
    }

    private Item borderItem() {
        final TranslationKey key = KEY.append("border");
        return Item.builder()
                .setItemProvider(MenuIcons.icon(
                        this.player,
                        Material.CYAN_STAINED_GLASS,
                        key,
                        this.player.render(key.append("initial_radius"), text(INITIAL_SIZE_OPTION.value())),
                        this.player.render(key.append("final_radius"), text(FINAL_SIZE_OPTION.value())),
                        this.player.render(key.append("speed"), text(SHRINK_SPEED_OPTION.value()))))
                .addClickHandler(_ -> new BorderMenu(this.player, this.game, this::open).open())
                .build();
    }

    private NumericSetting invincibility() {
        return this.timer(InvincibilityTimer.ID, Material.GOLDEN_APPLE, INVINCIBILITY_OPTION, 1, 5, 10, 30);
    }

    private NumericSetting pvp() {
        return this.timer(PvPTimer.ID, Material.DIAMOND_SWORD, PVP_OPTION, 60, 30, 60, 5 * 60);
    }

    private NumericSetting shrinkDelay() {
        return this.timer(BorderTimer.ID, Material.IRON_BARS, BORDER_OPTION, 60, 30, 60, 5 * 60);
    }

    private NumericSetting timer(
            final String id,
            final Material icon,
            final Option<Integer> option,
            final int unitsPerItem,
            final int smallStep,
            final int mediumStep,
            final int largeStep) {
        return NumericSetting.duration(
                KEY.append("timer").append(id),
                icon,
                Material.ORANGE_STAINED_GLASS_PANE,
                () -> {
                    final MatchTimer timer = this.game.match().timerService().timer(id);
                    return timer == null ? option.value() : timer.timeLeft();
                },
                seconds -> {
                    final Match match = this.game.match();
                    final MatchTimer timer = match.timerService().timer(id);
                    if (timer != null) {
                        timer.timeLeft(Math.max(1, seconds));
                    } else if (match.phase().joinResult() == JoinResult.ALLOWED) {
                        option.value(seconds);
                    }
                },
                unitsPerItem,
                smallStep,
                mediumStep,
                largeStep);
    }

    private Item disconnectionItem() {
        final String time = TimeFormat.format(Duration.ofSeconds(TIME_OPTION.value()));
        return Item.builder()
                .setItemProvider(MenuIcons.icon(
                        this.player,
                        Material.DARK_OAK_DOOR,
                        DisconnectionMenu.KEY,
                        this.player.render(DisconnectionMenu.KEY.append("value"), text(time))))
                .addClickHandler(_ -> new DisconnectionMenu(this.player, this::open).open())
                .build();
    }
}
