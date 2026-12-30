package dev.lumenmp.uhc.timer;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.phase.ScatterPhase;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Server;

import java.time.Duration;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public final class CountdownTimer extends MatchTimer {

    public static final String ID = "countdown";

    private static final Duration DURATION = Duration.ofSeconds(10);
    private static final int FINAL_SECONDS = 5;
    private static final Title.Times TITLE_TIMES =
            Title.Times.times(Duration.ZERO, Duration.ofSeconds(3), Duration.ZERO);
    private static final Sound SOUND =
            Sound.sound(org.bukkit.Sound.BLOCK_NOTE_BLOCK_PLING, Sound.Source.MASTER, 1, 1);

    private final UltraHardcoreGame game;

    public CountdownTimer(final UltraHardcoreGame game) {
        super(ID, DURATION);
        this.game = game;
    }

    @Override
    public void onStart(final Match match) {
        this.announce();
    }

    @Override
    public void onSecond(final Match match) {
        if (match.players(PlayerState.PENDING).isEmpty()) {
            this.game.cancelCountdown(match);
            return;
        }

        if (this.timeLeft() > 0 && this.timeLeft() <= FINAL_SECONDS) {
            this.announce();
        }
    }

    @Override
    public void onEnd(final Match match) {
        match.phase(new ScatterPhase(this.game));
    }

    private void announce() {
        final Server server = this.game.plugin().getServer();
        server.showTitle(Title.title(text(this.timeLeft(), NamedTextColor.GREEN), empty(), TITLE_TIMES));
        server.playSound(SOUND);
    }
}
