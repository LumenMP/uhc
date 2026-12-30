package dev.lumenmp.uhc.phase;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.uhc.UltraHardcoreGame;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public final class ScatterPhase extends LobbyPhase {

    public ScatterPhase(final UltraHardcoreGame game) {
        super("scatter", game);
    }

    @Override
    public JoinResult joinResult() {
        return JoinResult.SPECTATE;
    }

    @Override
    public void onStart(final Match match) {
        super.onStart(match);

        final List<GamePlayer> gamePlayers = new ArrayList<>(match.players(PlayerState.PENDING));
        Collections.shuffle(gamePlayers);

        match.teamService().assign(gamePlayers.stream().map(GamePlayer::id).toList());

        final List<List<GamePlayer>> groups = match.teamService().group(gamePlayers);
        final double angleStep = 2 * Math.PI / Math.max(1, groups.size());
        final List<CompletableFuture<Boolean>> teleports = new ArrayList<>();
        for (int index = 0; index < groups.size(); index++) {
            final Location location = this.game.scatterLocation(match, angleStep * index);
            for (final GamePlayer gamePlayer : groups.get(index)) {
                final Player player = gamePlayer.player();
                if (player != null) {
                    teleports.add(player.teleportAsync(location));
                }
            }
        }

        CompletableFuture.allOf(teleports.toArray(CompletableFuture[]::new))
                .whenComplete((_, failure) -> this.game
                        .plugin()
                        .getServer()
                        .getScheduler()
                        .runTask(this.game.plugin(), () -> this.finish(match, failure)));
    }

    private void finish(final Match match, final Throwable failure) {
        if (match.phase() != this) {
            return;
        }

        if (failure == null) {
            match.phase(new PlayingPhase(this.game));
            return;
        }

        this.game.plugin().getLogger().log(Level.SEVERE, "The scatter failed, going back to the lobby", failure);
        this.game.plugin().getServer().getOnlinePlayers().forEach(player -> player.teleport(this.game.lobbyLocation()));
        match.phase(new WaitingPhase(this.game));
    }
}
