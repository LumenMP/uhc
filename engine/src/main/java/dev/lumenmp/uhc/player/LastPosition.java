package dev.lumenmp.uhc.player;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public record LastPosition(Location location, @Nullable ItemStack[] contents, Collection<UUID> droppedItems) {

    public static LastPosition of(final Player player) {
        final ItemStack[] contents = Arrays.stream(player.getInventory().getContents())
                .map(item -> item == null ? null : item.clone())
                .toArray(ItemStack[]::new);
        return new LastPosition(player.getLocation(), contents, List.of());
    }

    public LastPosition dropContents() {
        final List<UUID> droppedItems = Arrays.stream(this.contents)
                .filter(item -> item != null && !item.isEmpty())
                .map(item -> this.location.getWorld().dropItem(this.location, item).getUniqueId())
                .toList();
        return new LastPosition(this.location, this.contents, droppedItems);
    }

    public void restore(final Player player) {
        for (final UUID droppedItem : this.droppedItems) {
            final Entity entity = this.location.getWorld().getEntity(droppedItem);
            if (entity != null) {
                entity.remove();
            }
        }
        player.getInventory().setContents(this.contents);
    }
}
