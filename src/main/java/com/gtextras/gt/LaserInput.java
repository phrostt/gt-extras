package com.gtextras.gt;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.predicates.PredicateBlocks;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;

import com.gtextras.GTExtras;
import com.gtextras.mixin.BlockPatternAccessor;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Multiblocks whose energy hatches can also be laser target hatches, whether a script made them or GregTech did. */
public final class LaserInput {

    private static final Set<ResourceLocation> MACHINES = new HashSet<>();

    private LaserInput() {}

    public static void allow(String... machines) {
        for (String machine : machines) MACHINES.add(ResourceLocation.tryParse(machine.indexOf(':') < 0 ? "gtceu:" + machine : machine));
    }

    /** Lets every place of a pattern that takes an energy hatch take a laser hatch as well. One laser hatch is enough on its own. */
    public static BlockPattern open(ResourceLocation machine, BlockPattern pattern) {
        if (!MACHINES.contains(machine)) return pattern;
        Set<Block> energy = new HashSet<>(PartAbility.INPUT_ENERGY.getAllBlocks());
        Collection<Block> lasers = PartAbility.INPUT_LASER.getAllBlocks();
        Set<SimplePredicate> done = Collections.newSetFromMap(new IdentityHashMap<>());
        int opened = 0;
        for (TraceabilityPredicate[][] layer : ((BlockPatternAccessor) pattern).gtextras$blockMatches()) {
            for (TraceabilityPredicate[] row : layer) {
                for (TraceabilityPredicate place : row) {
                    if (place == null) continue;
                    for (SimplePredicate rule : place.limited) if (done.add(rule) && open(rule, energy, lasers)) opened++;
                    for (SimplePredicate rule : place.common) if (done.add(rule) && open(rule, energy, lasers)) opened++;
                }
            }
        }
        if (opened == 0) GTExtras.LOGGER.warn("[{}] {} takes no energy hatches, so it can't take laser hatches in their place", GTExtras.MOD_ID, machine);
        return pattern;
    }

    private static boolean open(SimplePredicate rule, Set<Block> energy, Collection<Block> lasers) {
        if (!(rule instanceof PredicateBlocks hatches) || hatches.blocks.length == 0 || !energy.containsAll(List.of(hatches.blocks))) return false;
        Set<Block> all = new LinkedHashSet<>(List.of(hatches.blocks));
        all.addAll(lasers);
        hatches.blocks = all.toArray(Block[]::new);
        if (hatches.minCount > 1) hatches.minCount = 1;
        return true;
    }
}
