package dev.lumenmp.uhc.timer;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import org.bukkit.GameRules;

import java.time.Duration;

import static dev.lumenmp.uhc.configuration.TimerConfiguration.PVP_OPTION;

public final class PvPTimer extends MatchTimer {

    public static final String ID = "pvp";

    private final UltraHardcoreGame game;

    public PvPTimer(final UltraHardcoreGame game) {
        super(ID, Duration.ofSeconds(PVP_OPTION.value()));
        this.game = game;
    }

    @Override
    public void onStart(final Match match) {
        this.game.gameWorlds(match).forEach(world -> world.setGameRule(GameRules.PVP, false));
    }

    @Override
    public void onEnd(final Match match) {
        this.game.gameWorlds(match).forEach(world -> world.setGameRule(GameRules.PVP, true));
        match.broadcast(UltraHardcoreTranslationKeys.TIMER_KEY.append(ID).append("end"));
    }
}
