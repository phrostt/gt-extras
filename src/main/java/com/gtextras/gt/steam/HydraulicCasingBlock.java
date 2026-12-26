package com.gtextras.gt.steam;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Joins with its neighbours into one long cylinder, standing or lying. A standing one comes first. */
public class HydraulicCasingBlock extends Block {

    public enum Part implements StringRepresentable {
        SINGLE, BOTTOM, MIDDLE, TOP;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    private static final Direction.Axis[] ORDER = { Direction.Axis.Y, Direction.Axis.X, Direction.Axis.Z };

    public HydraulicCasingBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y).setValue(PART, Part.SINGLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS, PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return join(defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis()), context.getLevel(), context.getClickedPos());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return join(state, level, pos);
    }

    private BlockState join(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction.Axis axis : ORDER) {
            boolean below = level.getBlockState(pos.relative(axis, -1)).is(this), above = level.getBlockState(pos.relative(axis, 1)).is(this);
            if (!below && !above) continue;
            return state.setValue(AXIS, axis).setValue(PART, below ? above ? Part.MIDDLE : Part.TOP : Part.BOTTOM);
        }
        return state.setValue(PART, Part.SINGLE);
    }
}
