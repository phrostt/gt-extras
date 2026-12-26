package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Bowls, orbs and the like turn towards wherever the player looks, so a multiblock built by hand often has them on their side.
 * They stand up once it forms.
 */
@Mixin(value = MultiblockControllerMachine.class, remap = false)
public abstract class StraightenMixin {

    @Inject(method = "onStructureFormed", at = @At("TAIL"), remap = false)
    private void gtextras$straighten(CallbackInfo ci) {
        MultiblockControllerMachine self = (MultiblockControllerMachine) (Object) this;
        if (!(self.getLevel() instanceof ServerLevel level)) return;
        List<BlockPos> lying = self.getMultiblockState().getCache().stream().filter(pos -> gtextras$standing(level, pos) != null).toList();
        if (lying.isEmpty()) return;
        level.getServer().tell(new net.minecraft.server.TickTask(level.getServer().getTickCount() + 1, () -> {
            if (self.isInValid() || !self.isFormed()) return;
            for (BlockPos pos : lying) {
                BlockState standing = gtextras$standing(level, pos);
                if (standing != null) level.setBlock(pos, standing, 3);
            }
        }));
    }

    /** The block standing up, or null if there is nothing to turn. */
    private static BlockState gtextras$standing(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof MetaMachineBlock || !state.hasProperty(BlockStateProperties.FACING)) return null;
        Direction up = state.getBlock().defaultBlockState().getValue(BlockStateProperties.FACING);
        if (up.getAxis() != Direction.Axis.Y || state.getValue(BlockStateProperties.FACING) == up) return null;
        BlockState standing = state.setValue(BlockStateProperties.FACING, up);
        return standing.canSurvive(level, pos) ? standing : null;
    }
}
