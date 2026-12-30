package dev.lumenmp.uhc.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.team.Team;
import dev.lumenmp.game.team.TeamService;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.phase.PlayingPhase;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jspecify.annotations.Nullable;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;

import java.util.UUID;
import java.util.stream.Collectors;

import static net.kyori.adventure.text.Component.text;

@Command("team")
public final class TeamCommand {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.COMMAND_KEY.append("team");

    private final UltraHardcoreGame game;

    public TeamCommand(final UltraHardcoreGame game) {
        this.game = game;
    }

    @Subcommand("create")
    public void create(final Player sender) {
        if (!this.canEditTeams(sender)) {
            return;
        }

        final Team team = this.teamService().create(sender.getUniqueId());
        if (team == null) {
            this.send(sender, KEY.append("create").append("unavailable"));
            return;
        }
        this.send(sender, KEY.append("create").append("success"), team.style().displayName());
    }

    @Subcommand("invite")
    public void invite(final Player sender, final Player target) {
        if (!this.canEditTeams(sender) || this.findTeam(sender) == null) {
            return;
        }

        if (!this.teamService().invite(sender.getUniqueId(), target.getUniqueId())) {
            this.send(sender, KEY.append("invite").append("unavailable"), text(target.getName()));
            return;
        }
        this.send(sender, KEY.append("invite").append("success"), text(target.getName()));
        this.send(target, KEY.append("invite").append("received"), text(sender.getName()));
    }

    @Subcommand("accept")
    public void accept(final Player sender, final Player inviter) {
        if (!this.canEditTeams(sender)) {
            return;
        }

        final Team team = this.teamService().invitation(inviter.getUniqueId(), sender.getUniqueId());
        if (team == null) {
            this.send(sender, KEY.append("accept").append("not_invited"), text(inviter.getName()));
            return;
        }
        if (!this.teamService().join(team, sender.getUniqueId())) {
            this.send(sender, KEY.append("accept").append("unavailable"));
            return;
        }
        this.sendToMembers(team, KEY.append("accept").append("success"), text(sender.getName()));
    }

    @Subcommand("leave")
    public void leave(final Player sender) {
        if (!this.canEditTeams(sender)) {
            return;
        }

        final Team team = this.findTeam(sender);
        if (team != null) {
            this.teamService().leave(sender.getUniqueId());
            this.send(sender, KEY.append("leave").append("success"));
            this.sendToMembers(team, KEY.append("leave").append("announcement"), text(sender.getName()));
        }
    }

    @Subcommand("list")
    public void list(final Player sender) {
        final Team team = this.findTeam(sender);
        if (team != null) {
            final String names =
                    team.members().stream().map(this.game::playerName).collect(Collectors.joining(", "));
            this.send(sender, KEY.append("list"), team.style().displayName(), text(names));
        }
    }

    @Command("ti")
    public void inventory(final Player sender) {
        if (!(this.game.match().phase() instanceof PlayingPhase)) {
            this.send(sender, KEY.append("inventory").append("not_started"));
            return;
        }

        final Team team = this.findTeam(sender);
        if (team == null) {
            return;
        }

        final Inventory inventory = team.inventory();
        if (inventory == null) {
            this.send(sender, KEY.append("inventory").append("disabled"));
            return;
        }
        sender.openInventory(inventory);
    }

    private TeamService teamService() {
        return this.game.match().teamService();
    }

    private boolean canEditTeams(final Player sender) {
        if (!this.teamService().enabled()) {
            this.send(sender, KEY.append("disabled"));
            return false;
        }
        if (this.teamService().settings().random()) {
            this.send(sender, KEY.append("random"));
            return false;
        }
        if (this.game.match().phase().joinResult() != JoinResult.ALLOWED) {
            this.send(sender, KEY.append("started"));
            return false;
        }
        return true;
    }

    private @Nullable Team findTeam(final Player sender) {
        final Team team = this.teamService().teamOf(sender.getUniqueId());
        if (team == null) {
            this.send(sender, KEY.append(this.teamService().enabled() ? "none" : "disabled"));
        }
        return team;
    }

    private void sendToMembers(final Team team, final TranslationKey key, final ComponentLike... args) {
        for (final UUID memberId : team.members()) {
            final Player member = this.game.plugin().getServer().getPlayer(memberId);
            if (member != null) {
                this.send(member, key, args);
            }
        }
    }

    private void send(final Player player, final TranslationKey key, final ComponentLike... args) {
        final LumenPlayer lumenPlayer = this.game.paperEngine().player(player);
        lumenPlayer.sendMessage(key, args);
    }
}
