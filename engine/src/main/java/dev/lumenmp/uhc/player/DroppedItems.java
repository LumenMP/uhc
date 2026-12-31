package dev.lumenmp.uhc.player;

import org.bukkit.World;
import org.bukkit.entity.Entity;

import java.util.Collection;
import java.util.UUID;

public record DroppedItems(World world, Collection<UUID> itemIds) implements Loot {

    @Override
    public void remove() {
        for (final UUID itemId : this.itemIds) {
            final Entity entity = this.world.getEntity(itemId);
            if (entity != null) {
                entity.remove();
            }
        }
    }
}
