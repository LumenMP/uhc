package dev.lumenmp.uhc.util;

import org.bukkit.Material;
import org.jspecify.annotations.Nullable;

import java.util.Map;

import static java.util.Map.entry;

public final class Smelting {

    private static final Map<Material, Material> RESULTS = Map.ofEntries(
            entry(Material.RAW_IRON, Material.IRON_INGOT),
            entry(Material.RAW_GOLD, Material.GOLD_INGOT),
            entry(Material.RAW_COPPER, Material.COPPER_INGOT),
            entry(Material.IRON_ORE, Material.IRON_INGOT),
            entry(Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT),
            entry(Material.GOLD_ORE, Material.GOLD_INGOT),
            entry(Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT),
            entry(Material.NETHER_GOLD_ORE, Material.GOLD_INGOT),
            entry(Material.COPPER_ORE, Material.COPPER_INGOT),
            entry(Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT),
            entry(Material.COAL_ORE, Material.COAL),
            entry(Material.DEEPSLATE_COAL_ORE, Material.COAL),
            entry(Material.REDSTONE_ORE, Material.REDSTONE),
            entry(Material.DEEPSLATE_REDSTONE_ORE, Material.REDSTONE),
            entry(Material.LAPIS_ORE, Material.LAPIS_LAZULI),
            entry(Material.DEEPSLATE_LAPIS_ORE, Material.LAPIS_LAZULI),
            entry(Material.DIAMOND_ORE, Material.DIAMOND),
            entry(Material.DEEPSLATE_DIAMOND_ORE, Material.DIAMOND),
            entry(Material.EMERALD_ORE, Material.EMERALD),
            entry(Material.DEEPSLATE_EMERALD_ORE, Material.EMERALD),
            entry(Material.NETHER_QUARTZ_ORE, Material.QUARTZ),
            entry(Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP),
            entry(Material.BEEF, Material.COOKED_BEEF),
            entry(Material.PORKCHOP, Material.COOKED_PORKCHOP),
            entry(Material.CHICKEN, Material.COOKED_CHICKEN),
            entry(Material.MUTTON, Material.COOKED_MUTTON),
            entry(Material.RABBIT, Material.COOKED_RABBIT));

    private Smelting() {}

    public static boolean isOre(final Material material) {
        return material.isBlock() && RESULTS.containsKey(material);
    }

    public static boolean isSameOre(final Material first, final Material second) {
        return isOre(first) && isOre(second) && RESULTS.get(first) == RESULTS.get(second);
    }

    public static @Nullable Material smelt(final Material material) {
        return RESULTS.get(material);
    }
}
