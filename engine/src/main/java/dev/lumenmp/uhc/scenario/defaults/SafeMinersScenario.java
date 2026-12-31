package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;

import java.util.Set;

public final class SafeMinersScenario extends Scenario implements Listener {

    private static final int MAX_PROTECTED_HEIGHT = 40;
    private static final Set<DamageCause> PREVENTED_CAUSES = Set.of(
            DamageCause.FALL, DamageCause.FALLING_BLOCK, DamageCause.FIRE, DamageCause.FIRE_TICK, DamageCause.LAVA);

    public SafeMinersScenario() {
        super("safe_miners");
    }

    @Override
    public Material icon() {
        return Material.LAVA_BUCKET;
    }

    @EventHandler
    public void onDamage(final EntityDamageEvent event) {
        if (event.getEntity() instanceof final Player player
                && PREVENTED_CAUSES.contains(event.getCause())
                && player.getLocation().getY() <= MAX_PROTECTED_HEIGHT) {
            event.setCancelled(true);
        }
    }
}
