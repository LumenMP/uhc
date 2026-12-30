package dev.lumenmp.uhc.scenario.defaults;

import dev.lumenmp.uhc.util.Smelting;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.Plugin;

public final class VeinMinerScenario extends ConnectedBlocksScenario {

    private static final int MAX_ORES = 100;
    private static final int RUN_PERIOD_TICKS = 1;

    private boolean breakingVein;

    public VeinMinerScenario(final Plugin plugin) {
        super("vein_miner", plugin, MAX_ORES, RUN_PERIOD_TICKS);
    }

    @Override
    public Material icon() {
        return Material.DIAMOND_ORE;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(final BlockBreakEvent event) {
        final Material ore = event.getBlock().getType();
        if (this.breakingVein || !Smelting.isOre(ore)) {
            return;
        }

        this.breakConnected(
                event.getPlayer(), event.getBlock(), block -> Smelting.isSameOre(block.getType(), ore));
    }

    @Override
    protected void breakBlock(final Player player, final Block block) {
        if (!block.isPreferredTool(player.getInventory().getItemInMainHand())) {
            return;
        }

        final Sound sound = block.getBlockSoundGroup().getBreakSound();
        this.breakingVein = true;
        try {
            if (player.breakBlock(block)) {
                player.playSound(block.getLocation(), sound, 1, 1);
            }
        } finally {
            this.breakingVein = false;
        }
    }
}
