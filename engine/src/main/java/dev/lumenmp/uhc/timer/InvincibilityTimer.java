package dev.lumenmp.uhc.timer;

import dev.kurai.actionbar.ActionbarService;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.paper.LumenEngine;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.time.Duration;

import static dev.lumenmp.uhc.configuration.TimerConfiguration.INVINCIBILITY_OPTION;
import static net.kyori.adventure.text.Component.text;

public final class InvincibilityTimer extends MatchTimer implements Listener {

    public static final String ID = "invincibility";

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.TIMER_KEY.append(ID);
    private static final Key ACTIONBAR_KEY = Key.key("uhc", ID);
    private static final Duration ACTIONBAR_DURATION = Duration.ofMillis(1500);
    private static final Sound END_SOUND =
            Sound.sound(org.bukkit.Sound.ENTITY_BLAZE_HURT, Sound.Source.MASTER, 1, 1);

    private final UltraHardcoreGame game;

    public InvincibilityTimer(final UltraHardcoreGame game) {
        super(ID, Duration.ofSeconds(INVINCIBILITY_OPTION.value()));
        this.game = game;
    }

    @Override
    public void onStart(final Match match) {
        this.showTimeLeft(match);
    }

    @Override
    public void onSecond(final Match match) {
        if (this.timeLeft() > 0) {
            this.showTimeLeft(match);
        }
    }

    @Override
    public void onEnd(final Match match) {
        final ActionbarService actionbarService = this.game.paperEngine().actionbarService();
        match.players()
                .forEach(gamePlayer ->
                        actionbarService.actionbar(gamePlayer.id()).unregisterActionbarEntry(ACTIONBAR_KEY));
        match.broadcast(KEY.append("end"));
        this.game.plugin().getServer().playSound(END_SOUND);
    }

    @EventHandler
    public void onDamage(final EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            event.setCancelled(true);
        }
    }

    private void showTimeLeft(final Match match) {
        final LumenEngine paperEngine = this.game.paperEngine();
        for (final GamePlayer gamePlayer : match.players(PlayerState.ALIVE)) {
            final Player player = gamePlayer.player();
            if (player != null) {
                paperEngine
                        .actionbarService()
                        .actionbar(gamePlayer.id())
                        .registerActionbarEntry(
                                ACTIONBAR_KEY,
                                paperEngine.player(player).render(KEY.append("remaining"), text(this.timeLeft())),
                                ACTIONBAR_DURATION);
            }
        }
    }
}
