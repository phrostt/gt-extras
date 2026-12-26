package com.gtextras.gt.build;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.Collection;
import java.util.function.Predicate;

/** Which places of a structure are easy to reach: close to the controller and open to the outside, best of all on its front. */
final class Spots {

    private final LongOpenHashSet outside = new LongOpenHashSet();
    private final BlockPos center;
    private final Direction front;

    /**
     * @param blocks  every place of the structure that ends up with a block in it
     * @param blocked whether something of the world is in the way there
     */
    Spots(Collection<BlockPos> blocks, Predicate<BlockPos> blocked, BlockPos center, Direction front) {
        this.center = center;
        this.front = front;
        LongOpenHashSet full = new LongOpenHashSet(blocks.size());
        int x0 = center.getX(), y0 = center.getY(), z0 = center.getZ(), x1 = x0, y1 = y0, z1 = z0;
        full.add(center.asLong());
        for (BlockPos p : blocks) {
            full.add(p.asLong());
            x0 = Math.min(x0, p.getX());
            y0 = Math.min(y0, p.getY());
            z0 = Math.min(z0, p.getZ());
            x1 = Math.max(x1, p.getX());
            y1 = Math.max(y1, p.getY());
            z1 = Math.max(z1, p.getZ());
        }
        x0--;
        y0--;
        z0--;
        x1++;
        y1++;
        z1++;
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        for (BlockPos p : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) {
            boolean edge = p.getX() == x0 || p.getX() == x1 || p.getY() == y0 || p.getY() == y1 || p.getZ() == z0 || p.getZ() == z1;
            if (edge && !blocked.test(p) && outside.add(p.asLong())) queue.enqueue(p.asLong());
        }
        while (!queue.isEmpty()) {
            BlockPos p = BlockPos.of(queue.dequeueLong());
            for (Direction side : Direction.values()) {
                BlockPos next = p.relative(side);
                if (next.getX() < x0 || next.getX() > x1 || next.getY() < y0 || next.getY() > y1 || next.getZ() < z0 || next.getZ() > z1) continue;
                long key = next.asLong();
                if (outside.contains(key) || full.contains(key) || blocked.test(next)) continue;
                outside.add(key);
                queue.enqueue(key);
            }
        }
    }

    private boolean open(BlockPos pos, Direction side) {
        return outside.contains(pos.relative(side).asLong());
    }

    /** Lower is better. */
    double score(BlockPos pos) {
        double far = Math.sqrt(pos.distSqr(center));
        if (open(pos, front)) return far;
        for (Direction side : Direction.Plane.HORIZONTAL) if (open(pos, side)) return far + 2;
        if (open(pos, Direction.UP)) return far + 3;
        if (open(pos, Direction.DOWN)) return far + 6;
        return far + 500;
    }
}
