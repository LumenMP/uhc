package dev.lumenmp.uhc.scenario.timebomb;

import dev.lumenmp.uhc.player.Loot;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static net.kyori.adventure.text.Component.text;

public final class TimeBomb extends BukkitRunnable implements Loot {

    private static final int TICKS_PER_SECOND = 20;
    private static final int FUSE_SECONDS = 30;
    private static final int FINAL_SECONDS = 5;

    private static final float EXPLOSION_POWER = 4;

    private static final double LABEL_HEIGHT = 1;

    private final Plugin plugin;
    private final DoubleChest chest;
    private final Location center;
    private final TextDisplay label;

    private int secondsLeft = FUSE_SECONDS;
    private boolean chestRemoved;

    private TimeBomb(final Plugin plugin, final DoubleChest chest) {
        this.plugin = plugin;
        this.chest = chest;
        this.center = chest.center();
        this.label = this.center
                .getWorld()
                .spawn(this.center.clone().add(0, LABEL_HEIGHT, 0), TextDisplay.class, display -> {
                    display.setPersistent(false);
                    display.setBillboard(Display.Billboard.CENTER);
                    display.text(this.countdown());
                });
    }

    public static @Nullable TimeBomb arm(final Plugin plugin, final Location location, final List<ItemStack> items) {
        final DoubleChest chest = DoubleChest.findSpot(location);
        if (chest == null) {
            return null;
        }

        chest.place(items);
        final TimeBomb timeBomb = new TimeBomb(plugin, chest);
        timeBomb.center.getChunk().addPluginChunkTicket(plugin);
        timeBomb.runTaskTimer(plugin, TICKS_PER_SECOND, TICKS_PER_SECOND);
        return timeBomb;
    }

    @Override
    public void run() {
        this.secondsLeft--;
        if (this.secondsLeft <= 0) {
            this.explode();
            return;
        }

        this.label.text(this.countdown());
        this.center.getWorld().playSound(this.center, Sound.BLOCK_NOTE_BLOCK_HAT, 1, 1);
    }

    @Override
    public void remove() {
        if (this.chestRemoved) {
            return;
        }

        this.defuse();
        this.chest.remove();
        this.chestRemoved = true;
    }

    public void defuse() {
        if (this.isCancelled()) {
            return;
        }

        this.cancel();
        this.label.remove();
        this.center.getChunk().removePluginChunkTicket(this.plugin);
    }

    private void explode() {
        this.remove();
        this.center.getWorld().createExplosion(this.center, EXPLOSION_POWER, false, true);
    }

    private Component countdown() {
        return text(
                this.secondsLeft + "s",
                this.secondsLeft <= FINAL_SECONDS ? NamedTextColor.RED : NamedTextColor.YELLOW);
    }
}
