package dev.lumenmp.uhc.listener;

import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.game.event.defaults.host.HostUpdateEvent;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import io.papermc.paper.event.player.PlayerServerFullCheckEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.translation.GlobalTranslator;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

import static dev.lumenmp.uhc.configuration.AccessConfiguration.WHITELIST_OPTION;

public final class AccessListener implements Listener {

    private final UltraHardcoreGame game;
    private final WhitelistService whitelistService;

    public AccessListener(final UltraHardcoreGame game, final WhitelistService whitelistService) {
        this.game = game;
        this.whitelistService = whitelistService;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onFullCheck(final PlayerServerFullCheckEvent event) {
        final UUID id = event.getPlayerProfile().getId();
        if (!event.isAllowed() && id != null && this.game.hasHostAccess(id)) {
            event.allow(true);
        }
    }

    @EventHandler
    public void onPreLogin(final AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() == AsyncPlayerPreLoginEvent.Result.ALLOWED && !this.canJoin(event.getUniqueId())) {
            event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_WHITELIST,
                    GlobalTranslator.render(
                            Component.translatable(UltraHardcoreTranslationKeys.WHITELIST_KEY
                                    .append("denied")
                                    .key()),
                            this.locale(event.getUniqueId())));
        }
    }

    @EventHandler
    public void onHostUpdate(final HostUpdateEvent event) {
        Stream.of(event.previousHost(), event.host())
                .filter(Objects::nonNull)
                .map(this.game.plugin().getServer()::getPlayer)
                .filter(Objects::nonNull)
                .forEach(Player::updateCommands);
    }

    private boolean canJoin(final UUID id) {
        return !WHITELIST_OPTION.value()
                || this.whitelistService.whitelisted(id)
                || this.game.match().player(id) != null
                || this.game.hasHostAccess(id);
    }

    private Locale locale(final UUID id) {
        return this.game
                .paperEngine()
                .client()
                .profileService()
                .findProfileById(id)
                .map(Profile::locale)
                .orElse(Locale.ENGLISH);
    }
}
