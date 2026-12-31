package dev.lumenmp.uhc.scenario.timebomb;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.TileState;
import org.bukkit.block.data.type.Chest.Type;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

record DoubleChest(Block left, Block right, BlockFace facing) {

    private static final int HALF_SIZE = 27;

    static @Nullable DoubleChest findSpot(final Location location) {
        final World world = location.getWorld();
        if (location.getBlockY() < world.getMinHeight() || location.getBlockY() + 2 >= world.getMaxHeight()) {
            return null;
        }

        final Block block = location.getBlock();
        final List<DoubleChest> spots = Stream.of(block, block.getRelative(BlockFace.UP))
                .flatMap(DoubleChest::spotsAround)
                .toList();
        return spots.stream()
                .filter(spot -> spot.bothMatch(DoubleChest::isFree))
                .findFirst()
                .or(() -> spots.stream()
                        .filter(spot -> spot.bothMatch(DoubleChest::canBeCleared))
                        .findFirst())
                .orElse(null);
    }

    void place(final List<ItemStack> items) {
        this.placeHalf(this.left, Type.LEFT);
        this.placeHalf(this.right, Type.RIGHT);
        for (int index = 0; index < items.size(); index++) {
            final Block half = index < HALF_SIZE ? this.left : this.right;
            ((Chest) half.getState(false)).getBlockInventory().setItem(index % HALF_SIZE, items.get(index));
        }
    }

    void remove() {
        for (final Block half : List.of(this.left, this.right)) {
            if (half.getState(false) instanceof final Chest chest) {
                chest.getBlockInventory().clear();
                half.setType(Material.AIR);
            }
        }
    }

    Location center() {
        return this.left
                .getLocation()
                .toCenterLocation()
                .add(this.right.getLocation().toCenterLocation())
                .multiply(0.5);
    }

    private static Stream<DoubleChest> spotsAround(final Block block) {
        return Stream.of(
                new DoubleChest(block, block.getRelative(BlockFace.EAST), BlockFace.NORTH),
                new DoubleChest(block.getRelative(BlockFace.WEST), block, BlockFace.NORTH),
                new DoubleChest(block, block.getRelative(BlockFace.SOUTH), BlockFace.EAST),
                new DoubleChest(block.getRelative(BlockFace.NORTH), block, BlockFace.EAST));
    }

    private static boolean isFree(final Block block) {
        return block.isReplaceable() && !blocksOpening(block);
    }

    private static boolean canBeCleared(final Block block) {
        return isDestructible(block) && (!blocksOpening(block) || isDestructible(block.getRelative(BlockFace.UP)));
    }

    private static boolean isDestructible(final Block block) {
        return block.getType().getHardness() >= 0 && !(block.getState(false) instanceof TileState);
    }

    private static boolean blocksOpening(final Block block) {
        return block.getRelative(BlockFace.UP).getType().isOccluding();
    }

    private boolean bothMatch(final Predicate<Block> predicate) {
        return predicate.test(this.left) && predicate.test(this.right);
    }

    private void placeHalf(final Block block, final Type type) {
        if (blocksOpening(block)) {
            block.getRelative(BlockFace.UP).setType(Material.AIR);
        }

        final var chestData = (org.bukkit.block.data.type.Chest) Material.CHEST.createBlockData();
        chestData.setFacing(this.facing);
        chestData.setType(type);
        block.setBlockData(chestData, false);
    }
}
