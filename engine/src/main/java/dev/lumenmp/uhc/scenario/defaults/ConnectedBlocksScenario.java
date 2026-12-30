package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.game.match.Match;
import dev.lumenmp.uhc.scenario.Scenario;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

abstract class ConnectedBlocksScenario extends Scenario implements Listener {

    private static final int BLOCKS_PER_RUN = 4;

    private final Plugin plugin;
    private final int maxBlocks;
    private final int runPeriodTicks;
    private final Collection<BreakTask> tasks = new ArrayList<>();

    private boolean breaking;

    protected ConnectedBlocksScenario(
            final String id, final Plugin plugin, final int maxBlocks, final int runPeriodTicks) {
        super(id);
        this.plugin = plugin;
        this.maxBlocks = maxBlocks;
        this.runPeriodTicks = runPeriodTicks;
    }

    @Override
    public void onDeactivate(final Match match) {
        this.tasks.forEach(BukkitRunnable::cancel);
        this.tasks.clear();
    }

    protected boolean canBreak(final Player player, final Block block) {
        return true;
    }

    protected final boolean breaking() {
        return this.breaking;
    }

    protected final void breakConnected(final Player player, final Block origin, final Predicate<Block> filter) {
        this.tasks.removeIf(BukkitRunnable::isCancelled);
        final BreakTask task = new BreakTask(player, this.connectedBlocks(origin, filter), filter);
        task.runTaskTimer(this.plugin, 0, this.runPeriodTicks);
        this.tasks.add(task);
    }

    private void breakBlock(final Player player, final Block block) {
        final Sound sound = block.getBlockSoundGroup().getBreakSound();
        this.breaking = true;
        try {
            if (player.breakBlock(block)) {
                player.playSound(block.getLocation(), sound, 1, 1);
            }
        } finally {
            this.breaking = false;
        }
    }

    private Queue<Block> connectedBlocks(final Block origin, final Predicate<Block> filter) {
        final Set<Block> visited = new HashSet<>(Set.of(origin));
        final Queue<Block> pending = new ArrayDeque<>(Set.of(origin));
        final Queue<Block> connected = new ArrayDeque<>();
        while (!pending.isEmpty() && connected.size() < this.maxBlocks) {
            final Block current = pending.remove();
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        final Block neighbor = current.getRelative(x, y, z);
                        if (visited.add(neighbor) && filter.test(neighbor)) {
                            pending.add(neighbor);
                            connected.add(neighbor);
                        }
                    }
                }
            }
        }
        return connected;
    }

    private final class BreakTask extends BukkitRunnable {

        private final Player player;
        private final Queue<Block> blocks;
        private final Predicate<Block> filter;

        private BreakTask(final Player player, final Queue<Block> blocks, final Predicate<Block> filter) {
            this.player = player;
            this.blocks = blocks;
            this.filter = filter;
        }

        @Override
        public void run() {
            if (!this.player.isOnline() || this.player.getGameMode() == GameMode.SPECTATOR) {
                this.cancel();
                return;
            }

            for (int count = 0; count < BLOCKS_PER_RUN && !this.blocks.isEmpty(); count++) {
                final Block block = this.blocks.remove();
                if (this.filter.test(block) && ConnectedBlocksScenario.this.canBreak(this.player, block)) {
                    ConnectedBlocksScenario.this.breakBlock(this.player, block);
                }
            }

            if (this.blocks.isEmpty()) {
                this.cancel();
            }
        }
    }
}
