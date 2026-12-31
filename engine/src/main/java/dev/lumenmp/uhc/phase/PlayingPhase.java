package dev.lumenmp.uhc.phase;

import dev.lumenmp.game.event.defaults.match.MatchVictoryEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerDeathEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerEliminationEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerJoinEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerQuitEvent;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.JoinResult;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.player.GamePlayer;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import dev.lumenmp.game.team.Team;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.UltraHardcoreTranslationKeys;
import dev.lumenmp.uhc.configuration.DisconnectionStrategy;
import dev.lumenmp.uhc.player.DisconnectionAllowance;
import dev.lumenmp.uhc.player.FallProtection;
import dev.lumenmp.uhc.player.KillCount;
import dev.lumenmp.uhc.player.LastPosition;
import dev.lumenmp.uhc.sidebar.PlayingSidebar;
import dev.lumenmp.uhc.timer.BorderTimer;
import dev.lumenmp.uhc.timer.InvincibilityTimer;
import dev.lumenmp.uhc.timer.PvPTimer;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.GameMode;
import org.bukkit.GameRules;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Objects;

import static dev.lumenmp.uhc.configuration.BorderConfiguration.INITIAL_SIZE_OPTION;
import static dev.lumenmp.uhc.configuration.DisconnectionConfiguration.STRATEGY_OPTION;
import static dev.lumenmp.uhc.configuration.DisconnectionConfiguration.TIME_OPTION;
import static net.kyori.adventure.text.Component.text;

public final class PlayingPhase extends Phase implements Listener {

    private static final int KILL_REWARD_LEVELS = 3;
    private static final Sound DEATH_SOUND =
            Sound.sound(org.bukkit.Sound.ENTITY_WITHER_DEATH, Sound.Source.HOSTILE, 1, 1);

    private final UltraHardcoreGame game;

    private Match match;
    private PhaseSidebar sidebar;

    public PlayingPhase(final UltraHardcoreGame game) {
        super("playing");
        this.game = game;
    }

    @Override
    public JoinResult joinResult() {
        return JoinResult.SPECTATE;
    }

    @Override
    public PhaseSidebar sidebar() {
        return this.sidebar;
    }

    @Override
    public @Nullable Collection<GamePlayer> winners(final Match match) {
        return match.teamService().lastTeamStanding();
    }

    @Override
    public @Nullable Duration reconnectionDelay(final GamePlayer gamePlayer) {
        if (STRATEGY_OPTION.value() == DisconnectionStrategy.DISABLED) {
            return null;
        }

        final DisconnectionAllowance allowance = gamePlayer.component(DisconnectionAllowance.class);
        return allowance == null ? Duration.ofSeconds(TIME_OPTION.value()) : allowance.timeLeft();
    }

    @Override
    public void onStart(final Match match) {
        this.match = match;
        this.sidebar = new PlayingSidebar(match, Instant.now());

        this.prepareWorlds();
        for (final GamePlayer gamePlayer : match.players(PlayerState.PENDING)) {
            final Player player = gamePlayer.player();
            if (player != null) {
                gamePlayer.reset();
                gamePlayer.addComponent(KillCount.ZERO);
                gamePlayer.addComponent(new FallProtection());
                gamePlayer.state(PlayerState.ALIVE);
                player.setGameMode(GameMode.SURVIVAL);
            }
        }

        match.timerService().start(new InvincibilityTimer(this.game));
        match.timerService().start(new PvPTimer(this.game));
        match.timerService().start(new BorderTimer(this.game));
        this.game.scenarioService().startPlaying(match);
        match.broadcast(UltraHardcoreTranslationKeys.BASE_KEY.append("start"));
    }

    @Override
    public void onEnd(final Match match) {
        this.game.scenarioService().stopPlaying();
    }

    public boolean revive(final GamePlayer gamePlayer) {
        final Player player = gamePlayer.player();
        if (player == null || gamePlayer.state() != PlayerState.ELIMINATED) {
            return false;
        }

        final LastPosition lastPosition = gamePlayer.component(LastPosition.class);
        this.match.revive(gamePlayer, this.revivalLocation(gamePlayer, lastPosition));
        player.setGameMode(GameMode.SURVIVAL);
        gamePlayer.addComponent(new FallProtection());
        gamePlayer.removeComponent(DisconnectionAllowance.class);
        if (gamePlayer.component(KillCount.class) == null) {
            gamePlayer.addComponent(KillCount.ZERO);
        }
        if (lastPosition != null) {
            lastPosition.restore(player);
            gamePlayer.removeComponent(LastPosition.class);
        }
        return true;
    }

    @EventHandler
    public void onJoin(final GamePlayerJoinEvent event) {
        final GamePlayer gamePlayer = event.gamePlayer();
        if (gamePlayer.state() != PlayerState.ALIVE) {
            event.getPlayer().teleport(this.match.world().getSpawnLocation());
            return;
        }

        gamePlayer.removeComponent(LastPosition.class);
        final DisconnectionAllowance allowance = gamePlayer.component(DisconnectionAllowance.class);
        if (STRATEGY_OPTION.value() == DisconnectionStrategy.ONCE) {
            gamePlayer.removeComponent(DisconnectionAllowance.class);
        } else if (allowance != null) {
            final Instant now = Instant.now();
            gamePlayer.addComponent(new DisconnectionAllowance(allowance.timeLeftAt(now), now));
        }
    }

    @EventHandler
    public void onQuit(final GamePlayerQuitEvent event) {
        final GamePlayer gamePlayer = event.gamePlayer();
        if (gamePlayer.state() == PlayerState.ALIVE) {
            gamePlayer.addComponent(LastPosition.of(event.getPlayer()));
            final Duration delay = this.reconnectionDelay(gamePlayer);
            if (delay != null) {
                gamePlayer.addComponent(new DisconnectionAllowance(delay, Instant.now()));
            }
        }
    }

    @EventHandler
    public void onDeath(final GamePlayerDeathEvent event) {
        final GamePlayer victim = event.gamePlayer();
        if (victim.state() != PlayerState.ALIVE) {
            return;
        }

        event.setCancelled(true);
        if (this.match.timerService().timer(PvPTimer.ID) != null) {
            this.resurrect(event.getPlayer(), event.deathEvent());
            return;
        }

        victim.addComponent(LastPosition.of(event.getPlayer()));
        this.announceDeath(victim, event.killer());
        if (event.killer() != null) {
            this.rewardKiller(event.killer());
        }
        this.match.eliminate(victim);
    }

    @EventHandler
    public void onElimination(final GamePlayerEliminationEvent event) {
        final GamePlayer gamePlayer = event.gamePlayer();
        final LastPosition lastPosition = gamePlayer.component(LastPosition.class);
        if (lastPosition != null && lastPosition.loot() == null) {
            gamePlayer.addComponent(lastPosition.dropContents());
        }
        if (gamePlayer.player() == null) {
            this.announceDeath(gamePlayer, null);
        }
        this.game.plugin().getServer().playSound(DEATH_SOUND);
    }

    @EventHandler
    public void onVictory(final MatchVictoryEvent event) {
        this.match.phase(new EndingPhase(this.game, event.winners()));
    }

    @EventHandler
    public void onFall(final EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) {
            return;
        }

        final GamePlayer gamePlayer = this.match.player(event.getEntity().getUniqueId());
        if (gamePlayer != null && gamePlayer.removeComponent(FallProtection.class)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onTeamInventoryOpen(final InventoryOpenEvent event) {
        final Team team = this.match.teamService().teamOf(event.getPlayer().getUniqueId());
        if (team != null
                && event.getInventory().equals(team.inventory())
                && event.getPlayer() instanceof final Player player) {
            event.titleOverride(this.game
                    .paperEngine()
                    .player(player)
                    .render(UltraHardcoreTranslationKeys.TEAM_KEY.append("inventory")));
        }
    }

    private Location revivalLocation(final GamePlayer gamePlayer, final @Nullable LastPosition lastPosition) {
        if (lastPosition != null && !this.isInVoid(lastPosition.location())) {
            return lastPosition.location();
        }

        return this.match.teamService().aliveTeammates(gamePlayer.id()).stream()
                .map(GamePlayer::player)
                .filter(Objects::nonNull)
                .findFirst()
                .map(Player::getLocation)
                .orElseGet(() -> this.game.randomScatterLocation(this.match));
    }

    private void prepareWorlds() {
        for (final World world : this.game.gameWorlds(this.match)) {
            world.setGameRule(GameRules.NATURAL_HEALTH_REGENERATION, false);
            world.setGameRule(GameRules.ADVANCE_WEATHER, false);
            world.setGameRule(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0);
        }

        final WorldBorder border = this.match.world().getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(INITIAL_SIZE_OPTION.value() * 2);
    }

    private void resurrect(final Player player, final PlayerDeathEvent deathEvent) {
        deathEvent.setReviveHealth(player.getAttribute(Attribute.MAX_HEALTH).getValue());
        player.setFireTicks(0);
        player.setFoodLevel(20);

        if (this.isInVoid(player.getLocation())) {
            this.match.player(player.getUniqueId()).addComponent(new FallProtection());
            player.setFallDistance(0);
            player.teleport(this.game.randomScatterLocation(this.match));
        }
        this.game.paperEngine().player(player).sendMessage(UltraHardcoreTranslationKeys.DEATH_KEY.append("resurrected"));
    }

    private boolean isInVoid(final Location location) {
        return location.getY() < location.getWorld().getMinHeight();
    }

    private void announceDeath(final GamePlayer victim, final @Nullable GamePlayer killer) {
        if (killer == null) {
            this.match.broadcast(
                    UltraHardcoreTranslationKeys.DEATH_KEY.append("self"), this.nameWithTeam(victim));
            return;
        }

        this.match.broadcast(
                UltraHardcoreTranslationKeys.DEATH_KEY.append("player"),
                this.nameWithTeam(victim),
                this.nameWithTeam(killer));
    }

    private Component nameWithTeam(final GamePlayer gamePlayer) {
        final Component name = text(this.game.playerName(gamePlayer.id()));
        final Team team = this.match.teamService().teamOf(gamePlayer.id());
        if (team == null) {
            return name;
        }

        return text()
                .append(name, text(" (", NamedTextColor.DARK_GRAY))
                .append(team.style().displayName(), text(")", NamedTextColor.DARK_GRAY))
                .build();
    }

    private void rewardKiller(final GamePlayer killer) {
        final KillCount killCount = killer.component(KillCount.class);
        if (killCount != null) {
            killer.addComponent(killCount.increment());
        }

        final Player player = killer.player();
        if (player != null && killer.state() == PlayerState.ALIVE) {
            player.give(ItemStack.of(Material.GOLDEN_APPLE));
            player.giveExpLevels(KILL_REWARD_LEVELS);
        }
    }
}
