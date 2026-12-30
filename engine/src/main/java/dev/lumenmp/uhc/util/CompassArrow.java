package dev.lumenmp.uhc.util;

import org.bukkit.Location;
import org.bukkit.util.Vector;

public final class CompassArrow {

    private static final String[] ARROWS = {"⬆", "⬈", "➡", "⬊", "⬇", "⬋", "⬅", "⬉"};
    private static final double DEGREES_PER_ARROW = 360.0 / ARROWS.length;

    private CompassArrow() {}

    public static String towards(final Location from, final double x, final double z) {
        final Vector direction = from.getDirection();
        final double facing = Math.toDegrees(Math.atan2(direction.getX(), direction.getZ()));
        final double target = Math.toDegrees(Math.atan2(x - from.getX(), z - from.getZ()));
        final int index = Math.floorMod(Math.round((facing - target) / DEGREES_PER_ARROW), ARROWS.length);
        return ARROWS[index];
    }
}
