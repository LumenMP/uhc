package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import dev.lumenmp.uhc.util.Smelting;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.ThreadLocalRandom;

public final class CutCleanScenario extends Scenario implements Listener {

    private static final int MIN_ORE_EXPERIENCE = 3;
    private static final int MAX_ORE_EXPERIENCE = 6;

    public CutCleanScenario() {
        super("cut_clean");
    }

    @Override
    public Material icon() {
        return Material.IRON_INGOT;
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        final Block block = event.getBlock();
        if (event.isDropItems() && Smelting.isOre(block.getType()) && dropsSmeltable(block, event.getPlayer())) {
            final int experience = ThreadLocalRandom.current().nextInt(MIN_ORE_EXPERIENCE, MAX_ORE_EXPERIENCE + 1);
            event.setExpToDrop(event.getExpToDrop() + experience);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrop(final BlockDropItemEvent event) {
        if (!Smelting.isOre(event.getBlockState().getType())) {
            return;
        }

        for (final Item item : event.getItems()) {
            final ItemStack drop = item.getItemStack();
            final Material smelted = Smelting.smelt(drop.getType());
            if (smelted != null) {
                item.setItemStack(drop.withType(smelted));
            }
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDeath(final EntityDeathEvent event) {
        if (!(event.getEntity() instanceof Animals)) {
            return;
        }

        event.getDrops().replaceAll(drop -> {
            final Material cooked = Smelting.smelt(drop.getType());
            return cooked == null ? drop : drop.withType(cooked);
        });
    }

    private static boolean dropsSmeltable(final Block block, final Player player) {
        return block.getDrops(player.getInventory().getItemInMainHand(), player).stream()
                .anyMatch(drop -> Smelting.smelt(drop.getType()) != null);
    }
}
