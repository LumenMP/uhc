package dev.lumenmp.uhc.phase;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.Collection;
import java.util.stream.Collectors;

import static net.kyori.adventure.text.Component.text;

public final class EndingPhase extends Phase implements Listener {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.BASE_KEY.append("ending");

    private final UltraHardcoreGame game;
    private final Collection<GamePlayer> winners;

    public EndingPhase(final UltraHardcoreGame game, final Collection<GamePlayer> winners) {
        super("ending");
        this.game = game;
        this.winners = winners;
    }

    @Override
    public JoinResult joinResult() {
        return JoinResult.SPECTATE;
    }

    @Override
    public void onStart(final Match match) {
        if (this.winners.isEmpty()) {
            match.broadcast(KEY.append("draw"));
            return;
        }

        final String names = this.winners.stream()
                .map(winner -> this.game.playerName(winner.id()))
                .collect(Collectors.joining(", "));
        match.broadcast(KEY.append("victory"), text(names));
    }

    @EventHandler
    public void onDamage(final EntityDamageEvent event) {
        if (event.getEntity() instanceof Player) {
            event.setCancelled(true);
        }
    }
}
