package dev.lumenmp.uhc.scenario;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.common.description.Describable;
import dev.lumenmp.common.identifier.Identifiable;
import dev.lumenmp.common.name.Nameable;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import org.bukkit.Material;

public abstract class Scenario
        implements Identifiable<String>, Nameable<TranslationKey>, Describable<TranslationKey> {

    protected final String id;
    protected final TranslationKey key;

    protected Scenario(final String id) {
        this.id = id;
        this.key = UltraHardcoreTranslationKeys.SCENARIO_KEY.append(id);
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public TranslationKey name() {
        return this.key.append("name");
    }

    @Override
    public TranslationKey description() {
        return this.key.append("description");
    }

    public abstract Material icon();

    public void onActivate(final Match match) {}

    public void onDeactivate(final Match match) {}
}
