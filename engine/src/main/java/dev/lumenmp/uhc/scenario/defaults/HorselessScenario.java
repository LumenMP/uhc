package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTameEvent;

import java.util.Set;

public final class HorselessScenario extends Scenario implements Listener {

    private static final Set<EntityType> UNTAMABLE_TYPES =
            Set.of(EntityType.HORSE, EntityType.DONKEY, EntityType.MULE);

    public HorselessScenario() {
        super("horseless");
    }

    @Override
    public Material icon() {
        return Material.SADDLE;
    }

    @EventHandler
    public void onTame(final EntityTameEvent event) {
        if (UNTAMABLE_TYPES.contains(event.getEntityType())) {
            event.setCancelled(true);
        }
    }
}
