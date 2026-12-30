package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

public final class TimberScenario extends Scenario implements Listener {

    private static final int MAX_LOGS = 300;
    private static final int PROTECTED_CENTER_RADIUS = 300;
    private static final int LOGS_PER_RUN = 4;
    private static final int RUN_PERIOD_TICKS = 4;

    private final Plugin plugin;
    private final Collection<TimberTask> tasks = new ArrayList<>();

    public TimberScenario(final Plugin plugin) {
        super("timber");
        this.plugin = plugin;
    }

    @Override
    public Material icon() {
        return Material.OAK_LOG;
    }

    @Override
    public void onDeactivate(final Match match) {
        this.tasks.forEach(BukkitRunnable::cancel);
        this.tasks.clear();
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        final Block block = event.getBlock();
        if (!isLog(block) || isNearCenter(block)) {
            return;
        }

        final Player player = event.getPlayer();
        event.setDropItems(false);
        giveLog(player, block);

        this.tasks.removeIf(BukkitRunnable::isCancelled);
        final TimberTask task = new TimberTask(player, connectedLogs(block));
        task.runTaskTimer(this.plugin, 0, RUN_PERIOD_TICKS);
        this.tasks.add(task);
    }

    private static Queue<Block> connectedLogs(final Block origin) {
        final Set<Block> visited = new HashSet<>(Set.of(origin));
        final Queue<Block> pending = new ArrayDeque<>(Set.of(origin));
        final Queue<Block> logs = new ArrayDeque<>();
        while (!pending.isEmpty() && logs.size() < MAX_LOGS) {
            final Block current = pending.remove();
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        final Block neighbor = current.getRelative(x, y, z);
                        if (visited.add(neighbor) && isLog(neighbor)) {
                            pending.add(neighbor);
                            logs.add(neighbor);
                        }
                    }
                }
            }
        }
        return logs;
    }

    private static boolean isLog(final Block block) {
        return Tag.LOGS.isTagged(block.getType());
    }

    private static boolean isNearCenter(final Block block) {
        final Location center = block.getWorld().getWorldBorder().getCenter();
        return Math.hypot(block.getX() + 0.5 - center.getX(), block.getZ() + 0.5 - center.getZ())
                < PROTECTED_CENTER_RADIUS;
    }

    private static void giveLog(final Player player, final Block log) {
        for (final ItemStack leftover :
                player.getInventory().addItem(ItemStack.of(log.getType())).values()) {
            log.getWorld().dropItemNaturally(log.getLocation(), leftover);
        }
    }

    private static final class TimberTask extends BukkitRunnable {

        private final Player player;
        private final Queue<Block> logs;

        private TimberTask(final Player player, final Queue<Block> logs) {
            this.player = player;
            this.logs = logs;
        }

        @Override
        public void run() {
            if (!this.player.isOnline() || this.player.getGameMode() == GameMode.SPECTATOR) {
                this.cancel();
                return;
            }

            for (int count = 0; count < LOGS_PER_RUN && !this.logs.isEmpty(); count++) {
                final Block log = this.logs.remove();
                if (isLog(log)) {
                    giveLog(this.player, log);
                    log.getWorld().playSound(log.getLocation(), Sound.BLOCK_WOOD_BREAK, 1, 1);
                    log.setType(Material.AIR);
                }
            }

            if (this.logs.isEmpty()) {
                this.cancel();
            }
        }
    }
}
