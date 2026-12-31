package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.game.event.defaults.player.GamePlayerEliminationEvent;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.player.LastPosition;
import dev.lumenmp.uhc.scenario.Scenario;
import dev.lumenmp.uhc.scenario.timebomb.TimeBomb;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Collection;

public final class TimeBombScenario extends Scenario implements Listener {

    private final Plugin plugin;
    private final Collection<TimeBomb> timeBombs = new ArrayList<>();

    public TimeBombScenario(final Plugin plugin) {
        super("time_bomb");
        this.plugin = plugin;
    }

    @Override
    public Material icon() {
        return Material.TNT;
    }

    @Override
    public void onDeactivate(final Match match) {
        this.timeBombs.forEach(TimeBomb::defuse);
        this.timeBombs.clear();
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onElimination(final GamePlayerEliminationEvent event) {
        final LastPosition lastPosition = event.gamePlayer().component(LastPosition.class);
        if (lastPosition == null) {
            return;
        }

        final TimeBomb timeBomb = TimeBomb.arm(this.plugin, lastPosition.location(), lastPosition.items());
        if (timeBomb == null) {
            return;
        }

        this.timeBombs.removeIf(TimeBomb::isCancelled);
        this.timeBombs.add(timeBomb);
        event.gamePlayer().addComponent(lastPosition.withLoot(timeBomb));
    }
}
