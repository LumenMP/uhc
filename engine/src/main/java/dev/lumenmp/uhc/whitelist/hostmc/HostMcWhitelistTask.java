package dev.lumenmp.uhc.whitelist.hostmc;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import dev.kurai.i18n4j.TranslationKey;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.whitelist.WhitelistService;
import dev.lumenmp.uhc.whitelist.WhitelistSource;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static net.kyori.adventure.text.Component.text;

public final class HostMcWhitelistTask extends BukkitRunnable {

    private static final TranslationKey KEY = UltraHardcoreTranslationKeys.WHITELIST_KEY.append("host_mc");
    private static final Gson GSON = new Gson();
    private static final Duration TIMEOUT = Duration.ofSeconds(2);
    private static final HttpClient CLIENT =
            HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    private final UltraHardcoreGame game;
    private final WhitelistService whitelistService;
    private final String baseUrl;
    private final String token;
    private final String code;

    public HostMcWhitelistTask(
            final UltraHardcoreGame game,
            final WhitelistService whitelistService,
            final String baseUrl,
            final String token,
            final String code) {
        this.game = game;
        this.whitelistService = whitelistService;
        this.baseUrl = baseUrl;
        this.token = token;
        this.code = code;
    }

    @Override
    public void run() {
        try {
            final HttpResponse<String> response = CLIENT.send(this.request(), HttpResponse.BodyHandlers.ofString());
            switch (response.statusCode()) {
                case 200 -> {
                    final HostMcGame hostMcGame = GSON.fromJson(response.body(), HostMcGame.class);
                    this.sync(() -> this.apply(hostMcGame));
                }
                case 401, 403 -> this.stop("invalid_token");
                case 404 -> this.stop("unknown_game");
                default -> {}
            }
        } catch (final IOException | JsonParseException exception) {
            this.game.plugin().getLogger().log(Level.WARNING, "Failed to fetch the Host MC whitelist", exception);
            this.stop("unavailable");
        } catch (final InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private HttpRequest request() {
        final String onlinePlayers = this.game.plugin().getServer().getOnlinePlayers().stream()
                .map(Player::getName)
                .collect(Collectors.joining(","));
        final String players =
                URLEncoder.encode(onlinePlayers.isEmpty() ? "null" : onlinePlayers, StandardCharsets.UTF_8);
        return HttpRequest.newBuilder(
                        URI.create("%s/games/%s/autowhitelist?players=%s".formatted(this.baseUrl, this.code, players)))
                .header("Authorization", this.token)
                .header("User-Agent", "UHC-Engine")
                .timeout(TIMEOUT)
                .build();
    }

    private void apply(final HostMcGame hostMcGame) {
        for (final HostMcPlayer player : hostMcGame.players()) {
            final UUID id = player.id();
            if (id == null) {
                continue;
            }

            this.whitelistService.whitelist(id, player.name(), null, WhitelistSource.HOST_MC);
            if (player.moderator()) {
                this.spectate(id);
            }
        }
    }

    private void spectate(final UUID id) {
        final Match match = this.game.match();
        final GamePlayer gamePlayer = match.player(id);
        if (gamePlayer != null && gamePlayer.state() == PlayerState.PENDING) {
            match.eliminate(gamePlayer);
        }
    }

    private void stop(final String reason) {
        this.cancel();
        this.sync(() -> this.game.match().broadcast(KEY.append(reason), text(this.code)));
    }

    private void sync(final Runnable runnable) {
        this.game.plugin().getServer().getScheduler().runTask(this.game.plugin(), runnable);
    }
}
