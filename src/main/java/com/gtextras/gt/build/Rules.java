package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What the rules of a pattern accept. Looked up once per structure, because lists of hatches are long. */
final class Rules {

    private static final Map<PartAbility, String> PARTS = new LinkedHashMap<>();

    static {
        PARTS.put(PartAbility.MAINTENANCE, "maintenance");
        PARTS.put(PartAbility.INPUT_ENERGY, "energy");
        PARTS.put(PartAbility.OUTPUT_ENERGY, "dynamo");
        PARTS.put(PartAbility.INPUT_LASER, "laser_target");
        PARTS.put(PartAbility.OUTPUT_LASER, "laser_source");
        PARTS.put(PartAbility.MUFFLER, "muffler");
        PARTS.put(PartAbility.IMPORT_ITEMS, "input_bus");
        PARTS.put(PartAbility.EXPORT_ITEMS, "output_bus");
        PARTS.put(PartAbility.IMPORT_FLUIDS, "input_hatch");
        PARTS.put(PartAbility.EXPORT_FLUIDS, "output_hatch");
        PARTS.put(PartAbility.PARALLEL_HATCH, "parallel");
    }

    private final Map<SimplePredicate, List<ItemStack>> stacks = new IdentityHashMap<>();
    private final Map<SimplePredicate, Boolean> hatches = new IdentityHashMap<>();

    List<ItemStack> stacks(SimplePredicate rule) {
        List<ItemStack> known = stacks.get(rule);
        if (known == null) read(rule);
        return stacks.get(rule);
    }

    /** Whether only machine parts fit. */
    boolean hatch(SimplePredicate rule) {
        if (!hatches.containsKey(rule)) read(rule);
        return hatches.get(rule);
    }

    private void read(SimplePredicate rule) {
        List<ItemStack> found = new ArrayList<>();
        boolean parts = false, blocks = false;
        BlockInfo[] infos = rule.candidates == null ? null : rule.candidates.get();
        if (infos != null) {
            for (BlockInfo info : infos) {
                if (info == null || info.getBlockState().getBlock() == Blocks.AIR) continue;
                if (info.getBlockState().getBlock() instanceof MetaMachineBlock) parts = true;
                else blocks = true;
                found.add(info.getItemStackForm());
            }
        }
        stacks.put(rule, found);
        hatches.put(rule, parts && !blocks);
    }

    boolean hasHatch(TraceabilityPredicate place) {
        if (place.isController) return false;
        for (SimplePredicate rule : place.limited) if (hatch(rule)) return true;
        for (SimplePredicate rule : place.common) if (hatch(rule)) return true;
        return false;
    }

    /** Whether an ordinary block fits as well. */
    boolean hasCasing(TraceabilityPredicate place) {
        for (SimplePredicate rule : place.limited) if (!hatch(rule) && !stacks(rule).isEmpty()) return true;
        for (SimplePredicate rule : place.common) if (!hatch(rule) && !stacks(rule).isEmpty()) return true;
        return false;
    }

    static boolean accepts(TraceabilityPredicate place, SimplePredicate rule) {
        return place.limited.contains(rule) || place.common.contains(rule);
    }

    /** Maintenance first, then energy, then the rest that is needed, then what is optional. */
    int order(SimplePredicate rule) {
        if (fits(rule, PartAbility.MAINTENANCE)) return 0;
        if (fits(rule, PartAbility.INPUT_ENERGY) || fits(rule, PartAbility.OUTPUT_ENERGY)) return 1;
        return rule.minCount > 0 || rule.minLayerCount > 0 ? 2 : 3;
    }

    /** A plain name for a hatch that comes in many versions, or null. */
    Component part(SimplePredicate rule) {
        if (!hatch(rule)) return null;
        for (Map.Entry<PartAbility, String> entry : PARTS.entrySet()) if (fits(rule, entry.getKey())) return Component.translatable("gtextras.part." + entry.getValue());
        return null;
    }

    private boolean fits(SimplePredicate rule, PartAbility ability) {
        List<ItemStack> options = stacks(rule);
        return !options.isEmpty() && ability.isApplicable(Block.byItem(options.get(0).getItem()));
    }
}
