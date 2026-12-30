package dev.lumenmp.uhc.team;

import dev.lumenmp.game.team.TeamDisplay;

import java.util.List;

public final class TeamDisplays {

    public static final List<TeamDisplay> ALL = List.of(TeamDisplay.NONE, new ActionBarTeamDisplay());

    private TeamDisplays() {}

    public static TeamDisplay next(final TeamDisplay display) {
        return ALL.get((ALL.indexOf(display) + 1) % ALL.size());
    }
}
