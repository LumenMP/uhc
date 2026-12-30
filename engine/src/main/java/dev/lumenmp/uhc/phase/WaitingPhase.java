package dev.lumenmp.uhc.phase;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.UltraHardcoreGame;

public final class WaitingPhase extends LobbyPhase {

    public WaitingPhase(final UltraHardcoreGame game) {
        super("waiting", game);
    }

    @Override
    public void onStart(final Match match) {
        super.onStart(match);
        match.world().getWorldBorder().reset();
    }
}
