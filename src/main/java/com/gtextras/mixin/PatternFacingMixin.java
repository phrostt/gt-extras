package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiPredicate;
import java.util.function.Consumer;

/**
 * Previews and the terminal turn every block that can face six ways towards open air. That is right for hatches, but it
 * lays bowls, rods and the like on their side, so those keep the way they stand by default.
 */
@Mixin(value = BlockPattern.class, remap = false)
public abstract class PatternFacingMixin {

    @Inject(method = "resetFacing", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtextras$keepStanding(BlockPos pos, BlockState state, Direction facing, BiPredicate<BlockPos, Direction> checker, Consumer<BlockState> consumer,
                                       CallbackInfo ci) {
        if (state.getBlock() instanceof MetaMachineBlock || !state.hasProperty(BlockStateProperties.FACING)) return;
        ci.cancel();
        Direction standing = state.getBlock().defaultBlockState().getValue(BlockStateProperties.FACING);
        consumer.accept(state.setValue(BlockStateProperties.FACING, standing));
    }
}
