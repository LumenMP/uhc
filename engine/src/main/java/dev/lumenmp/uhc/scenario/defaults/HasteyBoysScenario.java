package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public final class HasteyBoysScenario extends Scenario implements Listener {

    private static final int ENCHANTMENT_LEVEL = 3;
    private static final List<Tag<Material>> TOOL_TAGS =
            List.of(Tag.ITEMS_PICKAXES, Tag.ITEMS_AXES, Tag.ITEMS_SHOVELS, Tag.ITEMS_HOES);

    public HasteyBoysScenario() {
        super("hastey_boys");
    }

    @Override
    public Material icon() {
        return Material.IRON_PICKAXE;
    }

    @EventHandler
    public void onPrepareCraft(final PrepareItemCraftEvent event) {
        final ItemStack result = event.getInventory().getResult();
        if (result == null || event.isRepair() || !isTool(result.getType())) {
            return;
        }

        result.addUnsafeEnchantment(Enchantment.EFFICIENCY, ENCHANTMENT_LEVEL);
        result.addUnsafeEnchantment(Enchantment.UNBREAKING, ENCHANTMENT_LEVEL);
        event.getInventory().setResult(result);
    }

    private static boolean isTool(final Material material) {
        return material == Material.SHEARS || TOOL_TAGS.stream().anyMatch(tag -> tag.isTagged(material));
    }
}
