package dev.lumenmp.uhc.timer;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import net.kyori.adventure.sound.Sound;

import java.time.Duration;

import static dev.lumenmp.uhc.configuration.BorderConfiguration.FINAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.INITIAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.BorderConfiguration.SHRINK_SPEED_OPTION;
import static dev.lumenmp.uhc.configuration.TimerConfiguration.BORDER_OPTION;
import static net.kyori.adventure.text.Component.text;

public final class BorderTimer extends MatchTimer {

    public static final String ID = "border";

    private static final Sound END_SOUND =
            Sound.sound(org.bukkit.Sound.ENTITY_ENDER_DRAGON_GROWL, Sound.Source.MASTER, 1, 1);

    private final UltraHardcoreGame game;

    public BorderTimer(final UltraHardcoreGame game) {
        super(ID, Duration.ofSeconds(BORDER_OPTION.value()));
        this.game = game;
    }

    @Override
    public void onEnd(final Match match) {
        final int finalSize = FINAL_SIZE_OPTION.value();
        final double shrinkSeconds = (INITIAL_SIZE_OPTION.value() - finalSize) / SHRINK_SPEED_OPTION.value();
        match.world().getWorldBorder().changeSize(finalSize * 2, Math.round(shrinkSeconds * 20));
        match.broadcast(UltraHardcoreTranslationKeys.TIMER_KEY.append(ID).append("end"), text(finalSize));
        this.game.plugin().getServer().playSound(END_SOUND);
    }
}
