package com.gtextras.gt.basin;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** What both basins hold at one moment, the power it makes, or what is wrong with it. */
final class BasinReading {

    /** One basin. The weakest lining counts for all of it, and so do the lowest and the highest block. */
    private static final class Side {

        final boolean hot;
        final Set<Block> blocks = new LinkedHashSet<>();
        int cells, filled, lining = Integer.MAX_VALUE, lowest = Integer.MAX_VALUE, highest = 0;
        double degrees;
        Block wrong, strongest;

        Side(boolean hot) {
            this.hot = hot;
        }

        MutableComponent name() {
            return Component.translatable(hot ? "gtextras.basin.hot" : "gtextras.basin.cold");
        }
    }

    private final Side hot, cold;
    final long power;
    final Component problem;

    private BasinReading(Side hot, Side cold, long power, Component problem) {
        this.hot = hot;
        this.cold = cold;
        this.power = power;
        this.problem = problem;
    }

    static BasinReading of(Level level, BasinSetup setup, long[] hotCells, long[] coldCells) {
        Side hot = read(level, setup, true, hotCells), cold = read(level, setup, false, coldCells);
        Component problem = problem(setup, hot, cold);
        long power = problem == null ? setup.power(hot.degrees / hot.cells, cold.degrees / cold.cells) : 0;
        return new BasinReading(hot, cold, power, problem);
    }

    private static Side read(Level level, BasinSetup setup, boolean isHot, long[] cells) {
        Side side = new Side(isHot);
        side.cells = cells.length;
        for (long cell : cells) {
            BlockPos pos = BlockPos.of(cell);
            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            side.lining = Math.min(side.lining, setup.liningTier(level.getBlockState(pos.below())));
            BasinSetup.Source source = setup.source(isHot, state);
            if (source == null) {
                boolean flowing = state.getBlock() instanceof LiquidBlock && !state.getFluidState().isSource();
                if (!state.isAir() && !flowing && side.wrong == null) side.wrong = state.getBlock();
                continue;
            }
            side.filled++;
            side.degrees += source.degrees();
            side.blocks.add(state.getBlock());
            side.lowest = Math.min(side.lowest, source.tier());
            if (source.tier() > side.highest) {
                side.highest = source.tier();
                side.strongest = state.getBlock();
            }
        }
        return side;
    }

    private static Component problem(BasinSetup setup, Side hot, Side cold) {
        for (Side side : List.of(hot, cold)) {
            if (side.wrong != null) return Component.translatable(side.hot ? "gtextras.basin.not_hot" : "gtextras.basin.not_cold", side.wrong.getName());
        }
        for (Side side : List.of(hot, cold)) {
            if (side.filled < side.cells || side.cells == 0) return Component.translatable("gtextras.basin.empty", side.name(), side.filled, side.cells);
        }
        for (Side side : List.of(hot, cold)) {
            if (side.highest <= side.lining) continue;
            Block needed = setup.lining(side.highest);
            return Component.translatable("gtextras.basin.lining", side.strongest.getName(), needed == null ? GTValues.VNF[side.highest] : needed.getName());
        }
        if (hot.highest - cold.lowest > 1) return apart(setup, hot);
        if (cold.highest - hot.lowest > 1) return apart(setup, cold);
        return null;
    }

    private static Component apart(BasinSetup setup, Side strong) {
        MutableComponent names = Component.empty();
        List<Block> partners = setup.partners(!strong.hot, strong.highest);
        for (int i = 0; i < partners.size(); i++) {
            if (i > 0) names.append(i == partners.size() - 1 ? Component.translatable("gtextras.basin.or") : Component.literal(", "));
            names.append(partners.get(i).getName());
        }
        return Component.translatable("gtextras.basin.apart", strong.strongest.getName(), names);
    }

    void describe(List<Component> text) {
        for (Side side : List.of(hot, cold)) {
            if (side.filled == 0) continue;
            Component what = side.blocks.size() == 1 ? side.strongest.getName() : Component.translatable("gtextras.basin.mixed", side.blocks.size());
            text.add(Component.translatable("gtextras.basin.side", side.name(), what, GTValues.VNF[side.highest]));
        }
        if (problem != null) text.add(problem.copy().withStyle(ChatFormatting.RED));
    }
}
