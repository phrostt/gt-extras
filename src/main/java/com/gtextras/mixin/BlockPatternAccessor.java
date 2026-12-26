package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.BiPredicate;
import java.util.function.Consumer;

@Mixin(value = BlockPattern.class, remap = false)
public interface BlockPatternAccessor {

    @Accessor(value = "blockMatches", remap = false)
    TraceabilityPredicate[][][] gtextras$blockMatches();

    @Accessor(value = "centerOffset", remap = false)
    int[] gtextras$centerOffset();

    @Invoker(value = "setActualRelativeOffset", remap = false)
    BlockPos gtextras$offset(int x, int y, int z, Direction facing, Direction upwardsFacing, boolean isFlipped);

    @Invoker(value = "resetFacing", remap = false)
    void gtextras$resetFacing(BlockPos pos, BlockState state, Direction facing, BiPredicate<BlockPos, Direction> checker, Consumer<BlockState> consumer);
}
