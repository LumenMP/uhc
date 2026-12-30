package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

public final class InstantInventoryScenario extends Scenario implements Listener {

    public InstantInventoryScenario() {
        super("instant_inventory");
    }

    @Override
    public Material icon() {
        return Material.CHEST;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(final BlockDropItemEvent event) {
        event.getItems().removeIf(item -> storeEntirely(event.getPlayer(), item));
    }

    private static boolean storeEntirely(final Player player, final Item item) {
        final Collection<ItemStack> leftovers =
                player.getInventory().addItem(item.getItemStack()).values();
        leftovers.forEach(item::setItemStack);
        return leftovers.isEmpty();
    }
}
