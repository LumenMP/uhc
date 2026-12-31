package dev.lumenmp.uhc.player;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public record LastPosition(Location location, @Nullable ItemStack[] contents, @Nullable Loot loot) {

    public static LastPosition of(final Player player) {
        final ItemStack[] contents = Arrays.stream(player.getInventory().getContents())
                .map(item -> item == null ? null : item.clone())
                .toArray(ItemStack[]::new);
        return new LastPosition(player.getLocation(), contents, null);
    }

    public List<ItemStack> items() {
        return Arrays.stream(this.contents)
                .filter(item -> item != null && !item.isEmpty())
                .toList();
    }

    public LastPosition withLoot(final Loot loot) {
        return new LastPosition(this.location, this.contents, loot);
    }

    public LastPosition dropContents() {
        final List<UUID> itemIds = this.items().stream()
                .map(item -> this.location.getWorld().dropItem(this.location, item).getUniqueId())
                .toList();
        return this.withLoot(new DroppedItems(this.location.getWorld(), itemIds));
    }

    public void restore(final Player player) {
        if (this.loot != null) {
            this.loot.remove();
        }
        player.getInventory().setContents(this.contents);
    }
}
