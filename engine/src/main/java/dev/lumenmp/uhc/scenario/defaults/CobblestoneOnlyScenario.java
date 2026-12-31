package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;
import java.util.Set;

public final class CobblestoneOnlyScenario extends Scenario implements Listener {

    private static final Set<Material> STONE_VARIANTS = Set.of(
            Material.STONE,
            Material.GRANITE,
            Material.DIORITE,
            Material.ANDESITE,
            Material.DEEPSLATE,
            Material.COBBLED_DEEPSLATE,
            Material.TUFF);

    public CobblestoneOnlyScenario() {
        super("cobblestone_only");
    }

    @Override
    public Material icon() {
        return Material.COBBLESTONE;
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(final BlockDropItemEvent event) {
        if (!STONE_VARIANTS.contains(event.getBlockState().getType())) {
            return;
        }

        for (final Item item : event.getItems()) {
            final ItemStack drop = item.getItemStack();
            if (STONE_VARIANTS.contains(drop.getType())) {
                item.setItemStack(drop.withType(Material.COBBLESTONE));
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(final BlockExplodeEvent event) {
        convert(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(final EntityExplodeEvent event) {
        convert(event.blockList());
    }

    private static void convert(final Collection<Block> explodedBlocks) {
        for (final Block block : explodedBlocks) {
            if (STONE_VARIANTS.contains(block.getType())) {
                block.setType(Material.COBBLESTONE, false);
            }
        }
    }
}
