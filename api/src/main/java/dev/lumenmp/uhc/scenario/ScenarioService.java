package dev.lumenmp.uhc.scenario;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

public interface ScenarioService {

    Collection<Scenario> scenarios();

    Collection<Scenario> enabledScenarios();

    @Nullable Scenario findScenario(final String id);

    void registerScenario(final Scenario scenario);

    boolean enable(final Scenario scenario);

    boolean disable(final Scenario scenario);

    boolean enabled(final Scenario scenario);

    boolean active(final Scenario scenario);
}
