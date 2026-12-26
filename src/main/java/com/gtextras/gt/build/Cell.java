package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;

import com.gtextras.mixin.BlockPatternAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;

/** One place of a structure in the world. */
record Cell(BlockPos pos, TraceabilityPredicate place, int layer) {

    boolean open() {
        return place.isAny() || place.isAir();
    }

    /** Adds one slice of the pattern. */
    static void slice(List<Cell> out, BlockPattern pattern, int aisle, int z, int layer, BlockPos center, Direction front, Direction up, boolean flipped) {
        BlockPatternAccessor access = (BlockPatternAccessor) pattern;
        TraceabilityPredicate[][] rows = access.gtextras$blockMatches()[aisle];
        int[] offset = access.gtextras$centerOffset();
        for (int b = 0; b < rows.length; b++) {
            for (int a = 0; a < rows[b].length; a++) {
                BlockPos at = access.gtextras$offset(a - offset[0], b - offset[1], z, front, up, flipped);
                out.add(new Cell(at.offset(center.getX(), center.getY(), center.getZ()), rows[b][a], layer));
            }
        }
    }
}
