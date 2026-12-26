package com.gtextras.gt.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MiningBeamEmitterBlock extends Block {

    private static final VoxelShape SHAPE = Shapes.or(
            box(1, 0, 1, 15, 5, 15), box(5, 5, 5, 11, 10, 11), box(3, 10, 3, 13, 16, 13));

    public MiningBeamEmitterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
