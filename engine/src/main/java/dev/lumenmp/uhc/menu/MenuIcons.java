package dev.lumenmp.uhc.menu;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.paper.player.LumenPlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import xyz.xenondevs.invui.item.ItemBuilder;
import xyz.xenondevs.invui.item.ItemProvider;

import java.util.ArrayList;
import java.util.List;

import static net.kyori.adventure.text.Component.empty;

public final class MenuIcons {

    private static final int MAX_AMOUNT = 64;

    private MenuIcons() {}

    public static ItemProvider filler(final Material material) {
        return new ItemBuilder(material).hideTooltip(true);
    }

    public static ItemBuilder icon(
            final LumenPlayer player, final Material material, final TranslationKey key, final Component... values) {
        return icon(player, material, key.append("name"), key.append("description"), values);
    }

    public static ItemBuilder icon(
            final LumenPlayer player,
            final Material material,
            final TranslationKey name,
            final TranslationKey description,
            final Component... values) {
        final List<Component> lore = new ArrayList<>();
        lore.add(empty());
        if (values.length > 0) {
            lore.addAll(List.of(values));
            lore.add(empty());
        }
        lore.add(player.render(description));
        lore.add(empty());
        return new ItemBuilder(material)
                .setCustomName(player.render(name))
                .setLore(lore);
    }

    public static int amount(final int amount) {
        return Math.clamp(amount, 1, MAX_AMOUNT);
    }
}
