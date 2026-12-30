package dev.lumenmp.uhc.scenario.defaults;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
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
        if (!isLog(block) || isNearCenter(block)) {
            return;
        }

        event.setDropItems(false);
        giveLog(event.getPlayer(), block);
        this.breakConnected(event.getPlayer(), block, TimberScenario::isLog);
    }

    @Override
    protected void breakBlock(final Player player, final Block block) {
        giveLog(player, block);
        block.getWorld().playSound(block.getLocation(), Sound.BLOCK_WOOD_BREAK, 1, 1);
        block.setType(Material.AIR);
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
}
