package dev.lumenmp.uhc.sidebar;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import dev.lumenmp.game.team.TeamSettings;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import net.kyori.adventure.text.Component;

import java.util.List;
import java.util.UUID;

import static dev.lumenmp.uhc.UltraHardcoreTranslationKeys.SIDEBAR_KEY;
import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

public final class LobbySidebar implements PhaseSidebar {

    private final UltraHardcoreGame game;
    private final Match match;

    public LobbySidebar(final UltraHardcoreGame game, final Match match) {
        this.game = game;
        this.match = match;
    }

    @Override
    public Component title(final LumenPlayer viewer, final GamePlayer gamePlayer) {
        return viewer.render(SIDEBAR_KEY.append("title"));
    }

    @Override
    public List<Component> lines(final LumenPlayer viewer, final GamePlayer gamePlayer) {
        final UUID host = this.game.ultraHardcore().gameEngine().hostService().host();
        return List.of(
                empty(),
                host == null
                        ? viewer.render(SIDEBAR_KEY.append("no_host"))
                        : viewer.render(SIDEBAR_KEY.append("host"), text(this.game.playerName(host))),
                viewer.render(
                        SIDEBAR_KEY.append("waiting_players"),
                        text(this.match.players(PlayerState.PENDING).size()),
                        text(this.game.plugin().getServer().getMaxPlayers())),
                this.teamsLine(viewer),
                empty(),
                viewer.render(SIDEBAR_KEY.append("footer")));
    }

    private Component teamsLine(final LumenPlayer viewer) {
        final TeamSettings settings = this.match.teamService().settings();
        final String mode = settings.ffa() ? "ffa" : settings.random() ? "random" : "chosen";
        return viewer.render(SIDEBAR_KEY.append("teams").append(mode), text(settings.size()));
    }
}
