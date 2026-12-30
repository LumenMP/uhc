package dev.lumenmp.uhc.scenario;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.paper.event.EventService;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ScenarioServiceImpl implements ScenarioService {

    private final EventService eventService;
    private final Map<String, Scenario> scenarios = new LinkedHashMap<>();
    private final Set<Scenario> enabledScenarios = new LinkedHashSet<>();

    private @Nullable Match playingMatch;

    public ScenarioServiceImpl(final EventService eventService) {
        this.eventService = eventService;
    }

    @Override
    public Collection<Scenario> scenarios() {
        return List.copyOf(this.scenarios.values());
    }

    @Override
    public Collection<Scenario> enabledScenarios() {
        return List.copyOf(this.enabledScenarios);
    }

    @Override
    public @Nullable Scenario findScenario(final String id) {
        return this.scenarios.get(id);
    }

    @Override
    public void registerScenario(final Scenario scenario) {
        if (this.scenarios.putIfAbsent(scenario.id(), scenario) != null) {
            throw new IllegalArgumentException("Scenario already registered: " + scenario.id());
        }
    }

    @Override
    public boolean enable(final Scenario scenario) {
        if (this.scenarios.get(scenario.id()) != scenario) {
            throw new IllegalArgumentException("Scenario not registered: " + scenario.id());
        }
        if (!this.enabledScenarios.add(scenario)) {
            return false;
        }

        if (this.playingMatch != null) {
            this.activate(scenario, this.playingMatch);
        }
        return true;
    }

    @Override
    public boolean disable(final Scenario scenario) {
        if (!this.enabledScenarios.remove(scenario)) {
            return false;
        }

        if (this.playingMatch != null) {
            this.deactivate(scenario, this.playingMatch);
        }
        return true;
    }

    @Override
    public boolean enabled(final Scenario scenario) {
        return this.enabledScenarios.contains(scenario);
    }

    @Override
    public boolean active(final Scenario scenario) {
        return this.playingMatch != null && this.enabled(scenario);
    }

    public void startPlaying(final Match match) {
        this.playingMatch = match;
        this.enabledScenarios().forEach(scenario -> this.activate(scenario, match));
    }

    public void stopPlaying() {
        final Match match = this.playingMatch;
        if (match == null) {
            return;
        }

        this.playingMatch = null;
        this.enabledScenarios().forEach(scenario -> this.deactivate(scenario, match));
    }

    private void activate(final Scenario scenario, final Match match) {
        if (scenario instanceof final Listener listener) {
            this.eventService.registerListener(listener);
        }
        scenario.onActivate(match);
    }

    private void deactivate(final Scenario scenario, final Match match) {
        if (scenario instanceof final Listener listener) {
            HandlerList.unregisterAll(listener);
        }
        scenario.onDeactivate(match);
    }
}
