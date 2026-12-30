package dev.lumenmp.uhc.phase;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.timer.CountdownTimer;

public final class StartingPhase extends LobbyPhase {

    public StartingPhase(final UltraHardcoreGame game) {
        super("starting", game);
    }

    @Override
    public void onStart(final Match match) {
        super.onStart(match);
        match.timerService().start(new CountdownTimer(this.game));
    }
}
