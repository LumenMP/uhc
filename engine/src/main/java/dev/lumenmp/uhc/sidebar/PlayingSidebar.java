package dev.lumenmp.uhc.sidebar;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import dev.lumenmp.game.timer.MatchTimer;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.player.KillCount;
import dev.lumenmp.uhc.timer.BorderTimer;
import dev.lumenmp.uhc.timer.PvPTimer;
import dev.lumenmp.uhc.util.CompassArrow;
import dev.lumenmp.uhc.util.TimeFormat;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

import static dev.lumenmp.uhc.UltraHardcoreTranslationKeys.SIDEBAR_KEY;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public final class PlayingSidebar implements PhaseSidebar {

    private static final List<String> DISPLAYED_TIMERS = List.of(PvPTimer.ID, BorderTimer.ID);

    private final Match match;
    private final Instant startedAt;

    public PlayingSidebar(final Match match, final Instant startedAt) {
        this.match = match;
        this.startedAt = startedAt;
    }

    @Override
    public Component title(final LumenPlayer viewer, final GamePlayer gamePlayer) {
        return viewer.render(SIDEBAR_KEY.append("title"));
    }

    @Override
    public List<Component> lines(final LumenPlayer viewer, final GamePlayer gamePlayer) {
        final List<Component> lines = new ArrayList<>();
        lines.add(empty());
        final Collection<GamePlayer> survivors = this.match.players(PlayerState.ALIVE);
        lines.add(
                this.match.teamService().enabled()
                        ? viewer.render(
                                SIDEBAR_KEY.append("players_and_teams"),
                                text(survivors.size()),
                                text(this.match.teamService().group(survivors).size()))
                        : viewer.render(SIDEBAR_KEY.append("players"), text(survivors.size())));

        final KillCount killCount = gamePlayer.component(KillCount.class);
        if (killCount != null && killCount.kills() > 0) {
            lines.add(viewer.render(SIDEBAR_KEY.append("kills"), text(killCount.kills())));
        }
        lines.add(viewer.render(
                SIDEBAR_KEY.append("duration"),
                text(TimeFormat.format(Duration.between(this.startedAt, Instant.now())))));
        lines.add(empty());

        this.addTimers(viewer, lines);
        this.addBorder(viewer, lines);
        lines.add(empty());
        lines.add(viewer.render(SIDEBAR_KEY.append("footer")));
        return lines;
    }

    private void addTimers(final LumenPlayer viewer, final List<Component> lines) {
        for (final String id : DISPLAYED_TIMERS) {
            final MatchTimer timer = this.match.timerService().timer(id);
            if (timer != null) {
                lines.add(viewer.render(
                        SIDEBAR_KEY.append("timer").append(id),
                        text(TimeFormat.format(Duration.ofSeconds(timer.timeLeft())))));
            }
        }
    }

    private void addBorder(final LumenPlayer viewer, final List<Component> lines) {
        final WorldBorder border = this.match.world().getWorldBorder();
        lines.add(viewer.render(
                SIDEBAR_KEY.append("border_radius"),
                text(String.format(Locale.ROOT, "%.1f", border.getSize() / 2))));

        final Player player = viewer.player();
        if (player != null && player.getWorld().equals(this.match.world())) {
            final Location location = player.getLocation();
            final Location center = border.getCenter();
            lines.add(viewer.render(
                    SIDEBAR_KEY.append("center"),
                    text(CompassArrow.towards(location, center.getX(), center.getZ())),
                    text(Math.round(Math.hypot(
                            center.getX() - location.getX(), center.getZ() - location.getZ())))));
        }
    }
}
