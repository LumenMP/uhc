package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import dev.lumenmp.uhc.util.Smelting;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Animals;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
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
    public void onDrop(final BlockDropItemEvent event) {
        if (!Smelting.isOre(event.getBlockState().getType())) {
            return;
        }

        boolean oreSmelted = false;
        for (final Item item : event.getItems()) {
            final ItemStack drop = item.getItemStack();
            final Material smelted = Smelting.smelt(drop.getType());
            if (smelted != null) {
                item.setItemStack(drop.withType(smelted));
                oreSmelted = true;
            }
        }

        if (oreSmelted) {
            this.dropExperience(event.getBlock().getLocation().toCenterLocation());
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

    private void dropExperience(final Location location) {
        final int experience = ThreadLocalRandom.current().nextInt(MIN_ORE_EXPERIENCE, MAX_ORE_EXPERIENCE + 1);
        location.getWorld().spawn(location, ExperienceOrb.class, orb -> orb.setExperience(experience));
    }
}
