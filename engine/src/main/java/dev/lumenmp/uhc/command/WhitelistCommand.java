package dev.lumenmp.uhc.command;

import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.menu.whitelist.WhitelistMenu;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import dev.lumenmp.uhc.whitelist.WhitelistSource;
import dev.lumenmp.uhc.whitelist.hostmc.HostMcWhitelistTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.ComponentLike;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;
import revxrsal.commands.annotation.Command;
import revxrsal.commands.annotation.Subcommand;

import java.util.UUID;
import java.util.regex.Pattern;

import static net.kyori.adventure.text.Component.text;

@Command({"whitelist", "wl"})
public final class WhitelistCommand {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.COMMAND_KEY.append("whitelist");
    private static final Pattern HOST_MC_CODE = Pattern.compile("[a-zA-Z0-9]{4}-[a-zA-Z0-9]{4}");
    private static final String HOST_MC_URL = "https://api.bot-mc.fr/v1";
    private static final String HOST_MC_TOKEN_VARIABLE = "LUMEN_HOST_MC_TOKEN";
    private static final int HOST_MC_PERIOD_TICKS = 10 * 20;

    private final UltraHardcoreGame game;
    private final WhitelistService whitelistService;

    private @Nullable HostMcWhitelistTask hostMcTask;

    public WhitelistCommand(final UltraHardcoreGame game, final WhitelistService whitelistService) {
        this.game = game;
        this.whitelistService = whitelistService;
    }

    @Subcommand("add")
    public void add(final CommandSender sender, final Profile[] players) {
        if (!this.hasHostAccess(sender)) {
            return;
        }

        final UUID executor = sender instanceof final Player player ? player.getUniqueId() : null;
        for (final Profile target : players) {
            final boolean added =
                    this.whitelistService.whitelist(target.id(), target.name(), executor, WhitelistSource.MANUAL);
            this.send(sender, KEY.append("add").append(added ? "success" : "unchanged"), text(target.name()));
        }
    }

    @Subcommand("remove")
    public void remove(final CommandSender sender, final Profile[] players) {
        if (!this.hasHostAccess(sender)) {
            return;
        }

        for (final Profile target : players) {
            final boolean removed = this.whitelistService.unwhitelist(target.id());
            this.send(sender, KEY.append("remove").append(removed ? "success" : "unchanged"), text(target.name()));
        }
    }

    @Subcommand("clear")
    public void clear(final CommandSender sender) {
        if (this.hasHostAccess(sender)) {
            this.whitelistService.clear();
            this.send(sender, KEY.append("clear"));
        }
    }

    @Subcommand("list")
    public void list(final Player sender) {
        if (this.hasHostAccess(sender)) {
            new WhitelistMenu(this.game.paperEngine().player(sender), this.game, this.whitelistService).open();
        }
    }

    @Subcommand("setup")
    public void setup(final CommandSender sender, final String code) {
        if (!this.hasHostAccess(sender)) {
            return;
        }

        final String token = System.getenv(HOST_MC_TOKEN_VARIABLE);
        if (token == null || token.isBlank()) {
            this.send(sender, KEY.append("setup").append("unavailable"));
            return;
        }
        if (!HOST_MC_CODE.matcher(code).matches()) {
            this.send(sender, KEY.append("setup").append("invalid_code"), text(code));
            return;
        }

        if (this.hostMcTask != null) {
            this.hostMcTask.cancel();
        }
        this.hostMcTask = new HostMcWhitelistTask(this.game, this.whitelistService, HOST_MC_URL, token, code);
        this.hostMcTask.runTaskTimerAsynchronously(this.game.plugin(), 0, HOST_MC_PERIOD_TICKS);
        this.send(sender, KEY.append("setup").append("success"));
    }

    private boolean hasHostAccess(final CommandSender sender) {
        if (sender instanceof final Player player && !this.game.hasHostAccess(player.getUniqueId())) {
            this.send(sender, UltraHardcoreTranslationKeys.COMMAND_KEY.append("host.denied"));
            return false;
        }
        return true;
    }

    private void send(final CommandSender sender, final TranslationKey key, final ComponentLike... args) {
        if (sender instanceof final Player player) {
            this.game.paperEngine().player(player).sendMessage(key, args);
        } else {
            sender.sendMessage(Component.translatable(key.key()).arguments(args));
        }
    }
}
