package dev.lumenmp.uhc.team;

import dev.kurai.actionbar.ActionbarService;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.team.Team;
import dev.lumenmp.game.team.TeamDisplay;
import dev.lumenmp.paper.LumenEngine;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.List;

import static net.kyori.adventure.text.Component.join;
import static net.kyori.adventure.text.Component.text;

public final class ActionBarTeamDisplay implements TeamDisplay {

    private static final Key ACTIONBAR_KEY = Key.key("uhc", "teammates");

    @Override
    public String id() {
        return "action_bar";
    }

    @Override
    public void show(final GamePlayer viewer, final Team team, final Collection<GamePlayer> teammates) {
        final List<Component> entries = teammates.stream()
                .map(teammate -> this.entry(viewer.player(), teammate.player(), team))
                .toList();
        final ActionbarService actionbarService = LumenEngine.get().actionbarService();
        actionbarService
                .actionbar(viewer.id())
                .registerActionbarEntry(ACTIONBAR_KEY, join(actionbarService.joinConfiguration(), entries));
    }

    @Override
    public void hide(final GamePlayer viewer) {
        LumenEngine.get().actionbarService().actionbar(viewer.id()).unregisterActionbarEntry(ACTIONBAR_KEY);
    }

    private Component entry(final Player viewer, final Player teammate, final Team team) {
        final String distance = teammate.getWorld().equals(viewer.getWorld())
                ? Math.round(teammate.getLocation().distance(viewer.getLocation())) + "m"
                : "?";
        return text()
                .append(text(teammate.getName(), team.style().color()))
                .append(text(" " + Math.round(teammate.getHealth() / 2), NamedTextColor.RED))
                .append(text("❤", NamedTextColor.DARK_RED))
                .append(text(" " + distance, NamedTextColor.GRAY))
                .build();
    }
}
