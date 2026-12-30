package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public final class NoFallScenario extends Scenario implements Listener {

    public NoFallScenario() {
        super("no_fall");
    }

    @Override
    public Material icon() {
        return Material.FEATHER;
    }

    @EventHandler
    public void onDamage(final EntityDamageEvent event) {
        if (event.getEntity() instanceof Player && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
        }
    }
}
