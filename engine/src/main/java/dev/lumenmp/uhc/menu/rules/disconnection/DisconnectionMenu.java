package dev.lumenmp.uhc.menu.rules.disconnection;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.configuration.DisconnectionStrategy;
import dev.lumenmp.uhc.menu.MenuIcons;
import dev.lumenmp.uhc.menu.numeric.NumericSetting;
import dev.lumenmp.uhc.menu.numeric.NumericSettingMenu;
import dev.lumenmp.uhc.menu.rules.RulesMenu;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.window.Window;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Stream;

import static dev.lumenmp.uhc.configuration.DisconnectionConfiguration.STRATEGY_OPTION;
import static dev.lumenmp.uhc.configuration.DisconnectionConfiguration.TIME_OPTION;

public final class DisconnectionMenu {

    public static final TranslationKey KEY = RulesMenu.KEY.append("disconnection");

    private static final TranslationKey STRATEGY_KEY = KEY.append("strategy");
    private static final DisconnectionStrategy[] STRATEGIES = DisconnectionStrategy.values();

    private final LumenPlayer player;
    private final Runnable openPreviousMenu;

    public DisconnectionMenu(final LumenPlayer player, final Runnable openPreviousMenu) {
        this.player = player;
        this.openPreviousMenu = openPreviousMenu;
    }

    public void open() {
        final NumericSetting time = NumericSetting.duration(
                KEY.append("time"),
                Material.CLOCK,
                Material.RED_STAINED_GLASS_PANE,
                TIME_OPTION::value,
                TIME_OPTION::value,
                60,
                30,
                60,
                5 * 60);
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # . . . . . # #",
                        "# . . t . s . . #",
                        "# # . . < . . # #")
                .addIngredient('#', MenuIcons.filler(Material.RED_STAINED_GLASS_PANE))
                .addIngredient('t', NumericSettingMenu.button(this.player, time, this::open))
                .addIngredient('s', this.strategyItem())
                .addIngredient('<', MenuButtons.previousMenu(this.openPreviousMenu))
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(KEY.append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private Item strategyItem() {
        return Item.builder()
                .setItemProvider(_ -> this.strategyIcon())
                .addClickHandler((item, _) -> {
                    STRATEGY_OPTION.value(STRATEGIES[(STRATEGY_OPTION.value().ordinal() + 1) % STRATEGIES.length]);
                    item.notifyWindows();
                })
                .build();
    }

    private ItemProvider strategyIcon() {
        final Component current = this.player.render(
                STRATEGY_KEY.append("value"),
                this.player.render(this.strategyKey(STRATEGY_OPTION.value()).append("name")));
        final Stream<Component> descriptions = Arrays.stream(STRATEGIES)
                .map(strategy -> this.player.render(this.strategyKey(strategy).append("description")));
        return MenuIcons.icon(
                this.player,
                Material.COMPARATOR,
                STRATEGY_KEY,
                Stream.concat(Stream.of(current), descriptions).toArray(Component[]::new));
    }

    private TranslationKey strategyKey(final DisconnectionStrategy strategy) {
        return STRATEGY_KEY.append("type").append(strategy.name().toLowerCase(Locale.ROOT));
    }
}
