package dev.lumenmp.uhc.phase;

import dev.lumenmp.game.event.defaults.host.HostUpdateEvent;
import dev.lumenmp.game.event.defaults.player.GamePlayerJoinEvent;
import dev.lumenmp.game.match.Match;
import dev.lumenmp.game.phase.Phase;
import dev.lumenmp.game.player.PlayerState;
import dev.lumenmp.game.sidebar.PhaseSidebar;
import dev.lumenmp.paper.item.ItemService;
import dev.lumenmp.uhc.UltraHardcoreGame;
import dev.lumenmp.uhc.item.ConfigurationItem;
import dev.lumenmp.uhc.sidebar.LobbySidebar;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.Objects;
import java.util.stream.Stream;

public abstract class LobbyPhase extends Phase implements Listener {

    protected final UltraHardcoreGame game;

    private PhaseSidebar sidebar;

    protected LobbyPhase(final String id, final UltraHardcoreGame game) {
        super(id);
        this.game = game;
    }

    @Override
    public final PhaseSidebar sidebar() {
        return this.sidebar;
    }

    @Override
    public void onStart(final Match match) {
        this.sidebar = new LobbySidebar(this.game, match);
    }

    @EventHandler
    public final void onJoin(final GamePlayerJoinEvent event) {
        final Player player = event.getPlayer();
        player.teleport(this.game.lobbyLocation());
        if (event.gamePlayer().state() == PlayerState.PENDING) {
            event.gamePlayer().reset();
            player.setGameMode(GameMode.SURVIVAL);
            this.updateConfigurationItem(player);
        }
    }

    @EventHandler
    public final void onHostUpdate(final HostUpdateEvent event) {
        Stream.of(event.previousHost(), event.host())
                .filter(Objects::nonNull)
                .map(this.game.plugin().getServer()::getPlayer)
                .filter(Objects::nonNull)
                .filter(player -> player.getGameMode() != GameMode.SPECTATOR)
                .forEach(this::updateConfigurationItem);
    }

    @EventHandler
    public final void onDamage(final EntityDamageEvent event) {
        event.setCancelled(true);
        if (event.getCause() == EntityDamageEvent.DamageCause.VOID
                && event.getEntity() instanceof final Player player) {
            player.teleport(this.game.lobbyLocation());
        }
    }

    @EventHandler
    public final void onFoodLevelChange(final FoodLevelChangeEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public final void onArmorStandManipulate(final PlayerArmorStandManipulateEvent event) {
        event.setCancelled(true);
    }

    @EventHandler
    public final void onBlockPlace(final BlockPlaceEvent event) {
        if (!event.getPlayer().isOp()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public final void onBlockBreak(final BlockBreakEvent event) {
        if (!event.getPlayer().isOp()) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public final void onInteract(final PlayerInteractEvent event) {
        if (!event.getPlayer().isOp()) {
            event.setCancelled(true);
        }
    }

    private void updateConfigurationItem(final Player player) {
        final ItemService itemService = this.game.paperEngine().itemService();
        final ConfigurationItem item = itemService.findItem(ConfigurationItem.class);
        player.getInventory()
                .setItem(
                        ConfigurationItem.SLOT,
                        this.game.hasHostAccess(player.getUniqueId())
                                ? itemService.buildItem(item, this.game.paperEngine().player(player))
                                : null);
    }
}
