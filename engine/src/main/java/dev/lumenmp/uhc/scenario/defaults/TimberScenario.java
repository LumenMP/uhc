package dev.lumenmp.uhc.scenario.defaults;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.plugin.Plugin;

public final class TimberScenario extends ConnectedBlocksScenario {

    private static final int MAX_LOGS = 300;
    private static final int RUN_PERIOD_TICKS = 4;
    private static final int PROTECTED_CENTER_RADIUS = 300;

    public TimberScenario(final Plugin plugin) {
        super("timber", plugin, MAX_LOGS, RUN_PERIOD_TICKS);
    }

    @Override
    public Material icon() {
        return Material.OAK_LOG;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        final Block block = event.getBlock();
        if (this.breaking() || !isLog(block) || isNearCenter(block)) {
            return;
        }

        this.breakConnected(event.getPlayer(), block, TimberScenario::isLog);
    }

    @EventHandler(ignoreCancelled = true)
    public void onToolDamage(final PlayerItemDamageEvent event) {
        if (this.breaking()) {
            event.setCancelled(true);
        }
    }

    private static boolean isLog(final Block block) {
        return Tag.LOGS.isTagged(block.getType());
    }

    private static boolean isNearCenter(final Block block) {
        final Location center = block.getWorld().getWorldBorder().getCenter();
        return Math.hypot(block.getX() + 0.5 - center.getX(), block.getZ() + 0.5 - center.getZ())
                < PROTECTED_CENTER_RADIUS;
    }
}
