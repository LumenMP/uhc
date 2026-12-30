package dev.lumenmp.uhc.menu.numeric;

import dev.lumenmp.paper.menu.MenuButtons;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.menu.MenuIcons;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.window.Window;

import static net.kyori.adventure.text.Component.text;

public final class NumericSettingMenu {

    private final LumenPlayer player;
    private final NumericSetting setting;
    private final Runnable openPreviousMenu;
    private final Item valueItem;

    NumericSettingMenu(final LumenPlayer player, final NumericSetting setting, final Runnable openPreviousMenu) {
        this.player = player;
        this.setting = setting;
        this.openPreviousMenu = openPreviousMenu;
        this.valueItem = Item.builder()
                .setItemProvider(_ -> icon(player, setting))
                .build();
    }

    public static Item button(final LumenPlayer player, final NumericSetting setting, final Runnable openPreviousMenu) {
        return Item.builder()
                .setItemProvider(_ -> icon(player, setting))
                .addClickHandler(_ -> new NumericSettingMenu(player, setting, openPreviousMenu).open())
                .build();
    }

    void open() {
        final Gui gui = Gui.builder()
                .setStructure(
                        "# # . . . . . # #",
                        "# a b c v d e f #",
                        "# # . . < . . # #")
                .addIngredient('#', MenuIcons.filler(this.setting.border()))
                .addIngredient('a', this.stepItem(Material.RED_BANNER, -this.setting.largeStep()))
                .addIngredient('b', this.stepItem(Material.ORANGE_BANNER, -this.setting.mediumStep()))
                .addIngredient('c', this.stepItem(Material.YELLOW_BANNER, -this.setting.smallStep()))
                .addIngredient('v', this.valueItem)
                .addIngredient('d', this.stepItem(Material.LIGHT_BLUE_BANNER, this.setting.smallStep()))
                .addIngredient('e', this.stepItem(Material.LIME_BANNER, this.setting.mediumStep()))
                .addIngredient('f', this.stepItem(Material.GREEN_BANNER, this.setting.largeStep()))
                .addIngredient('<', MenuButtons.previousMenu(this.openPreviousMenu))
                .build();

        Window.builder()
                .setViewer(this.player.player())
                .setTitle(this.player.render(this.setting.key().append("title")))
                .setUpperGui(gui)
                .build()
                .open();
    }

    private Item stepItem(final Material banner, final int step) {
        final int distance = Math.abs(step);
        final String label = (step > 0 ? "+" : "-") + this.setting.format().apply(distance);
        return Item.builder()
                .setItemProvider(new ItemBuilder(banner)
                        .setName(text(label, step > 0 ? NamedTextColor.GREEN : NamedTextColor.RED))
                        .setAmount(MenuIcons.amount(distance / this.setting.unitsPerItem())))
                .addClickHandler(_ -> {
                    this.setting.update().accept(this.setting.value().getAsInt() + step);
                    this.valueItem.notifyWindows();
                })
                .build();
    }

    private static ItemBuilder icon(final LumenPlayer player, final NumericSetting setting) {
        final int value = setting.value().getAsInt();
        return MenuIcons.icon(
                        player,
                        setting.icon(),
                        setting.key(),
                        player.render(
                                setting.key().append("value"),
                                text(setting.format().apply(value))))
                .setAmount(MenuIcons.amount(value / setting.unitsPerItem()));
    }
}
