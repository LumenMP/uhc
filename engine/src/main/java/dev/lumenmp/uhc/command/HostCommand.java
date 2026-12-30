package dev.lumenmp.uhc.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.paper.player.LumenPlayer;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.ConfigurationMenu;
import dev.lumenmp.uhc.phase.PlayingPhase;
import dev.lumenmp.uhc.timer.BorderTimer;
import dev.lumenmp.uhc.timer.InvincibilityTimer;
import dev.lumenmp.uhc.timer.PvPTimer;
import org.bukkit.entity.Player;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;
import revxrsal.commands.annotation.Suggest;

import static net.kyori.adventure.text.Component.text;

@Command("host")
public final class HostCommand {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.COMMAND_KEY.append("host");

    private final UltraHardcoreGame game;

    public HostCommand(final UltraHardcoreGame game) {
        this.game = game;
    }

    @Subcommand("force")
    public void force(
            final LumenPlayer sender,
            @Suggest({InvincibilityTimer.ID, PvPTimer.ID, BorderTimer.ID}) final String timer) {
        if (!this.hasHostAccess(sender)) {
            return;
        }

        final Match match = this.game.match();
        final boolean forced = match.phase() instanceof PlayingPhase
                && match.timerService().end(timer);
        sender.sendMessage(KEY.append("force").append(forced ? "success" : "unavailable"), text(timer));
    }

    @Subcommand("revive")
    public void revive(final LumenPlayer sender, final Player target) {
        if (!this.hasHostAccess(sender)) {
            return;
        }

        final Match match = this.game.match();
        final GamePlayer gamePlayer = match.player(target.getUniqueId());
        final boolean revived = gamePlayer != null
                && match.phase() instanceof final PlayingPhase playingPhase
                && playingPhase.revive(gamePlayer);
        sender.sendMessage(KEY.append("revive").append(revived ? "success" : "unavailable"), text(target.getName()));
    }

    @Subcommand("config")
    public void config(final LumenPlayer sender) {
        if (this.hasHostAccess(sender)) {
            new ConfigurationMenu(sender, this.game).open();
        }
    }

    private boolean hasHostAccess(final LumenPlayer sender) {
        final Player player = sender.player();
        if (player == null) {
            return false;
        }

        if (this.game.hasHostAccess(player.getUniqueId())) {
            return true;
        }

        sender.sendMessage(KEY.append("denied"));
        return false;
    }
}
