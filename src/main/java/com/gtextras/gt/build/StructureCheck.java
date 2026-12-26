package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.block.MetaMachineBlock;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.error.PatternError;
import com.gregtechceu.gtceu.api.pattern.error.PatternStringError;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;

import com.gtextras.mixin.BlockPatternAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Finds every block that keeps a multiblock from forming, and says what belongs there. */
public final class StructureCheck {

    /** A place that is wrong. {@code spot} is one that is fine as it is, but could take a hatch that is still needed. */
    public record Problem(BlockPos pos, Component line, boolean spot) {}

    /** @param lines what is wrong, with equal things counted together */
    public record Report(List<Problem> places, List<Component> lines) {}

    static final Report NOTHING = new Report(List.of(), List.of());

    private static final String KEY = "gtextras.structure.";
    /** How many places are shown for a hatch that could go in any of them. */
    private static final int SPOTS = 12;

    private final IMultiController controller;
    private final BlockPattern pattern;
    private final Level level;
    private final BlockPos center;
    private final Direction front, up;
    private final Rules rules = new Rules();

    private StructureCheck(IMultiController controller) {
        this.controller = controller;
        this.pattern = controller.getPattern();
        this.level = controller.self().getLevel();
        this.center = controller.self().getPos();
        this.front = controller.self().getFrontFacing();
        this.up = controller.self().getUpwardsFacing();
    }

    public static Report of(IMultiController controller) {
        StructureCheck check = new StructureCheck(controller);
        return check.pattern == null ? NOTHING : check.report();
    }

    /** The structure as it stands, laid over the pattern in one of the ways that fit. */
    private static final class Try {
        final List<Cell> cells = new ArrayList<>();
        final Set<Cell> bad = new LinkedHashSet<>();
        final Set<Cell> shared = Collections.newSetFromMap(new IdentityHashMap<>());
        final Counts counts = new Counts();
        final Map<SimplePredicate, List<Cell>> used = new LinkedHashMap<>();
        boolean centered;
        boolean loaded = true;

        int faults() {
            return bad.size() + (centered ? 0 : 100000);
        }
    }

    private Report report() {
        int[] offset = ((BlockPatternAccessor) pattern).gtextras$centerOffset();
        Try best = null;
        for (int start = Math.min(-offset[4], -offset[3]); start <= Math.max(-offset[4], -offset[3]); start++) {
            for (int flip = 0; flip < (controller.self().allowFlip() ? 2 : 1); flip++) {
                Try now = lay(start, flip == 1);
                if (!now.loaded) return new Report(List.of(), List.of(Component.translatable(KEY + "unloaded")));
                if (best == null || now.faults() < best.faults()) best = now;
            }
        }
        return best == null ? NOTHING : sum(best);
    }

    private Try lay(int z, boolean flipped) {
        Try now = new Try();
        MultiblockState look = new MultiblockState(level, center);
        look.clean();
        int layer = 0;
        for (int aisle = 0; aisle < pattern.aisleRepetitions.length && now.loaded; aisle++) {
            int[] times = pattern.aisleRepetitions[aisle];
            for (int r = 0; r < times[1] && now.loaded; r++) {
                List<Cell> slice = new ArrayList<>();
                Cell.slice(slice, pattern, aisle, z, layer, center, front, up, flipped);
                Set<Cell> bad = Collections.newSetFromMap(new IdentityHashMap<>());
                for (Cell cell : slice) if (!cell.place().isAny() && !fits(now, look, cell)) bad.add(cell);
                if (!bad.isEmpty() && r >= times[0]) break;
                for (Cell cell : slice) {
                    now.cells.add(cell);
                    if (cell.place().isController && cell.pos().equals(center)) now.centered = true;
                    if (cell.place().isAny() || bad.contains(cell) || !look.update(cell.pos(), cell.place())) continue;
                    for (SimplePredicate rule : cell.place().limited) {
                        now.used.computeIfAbsent(rule, k -> new ArrayList<>());
                        if (!rule.predicate.test(look)) continue;
                        now.counts.add(rule, layer);
                        now.used.get(rule).add(cell);
                    }
                }
                now.bad.addAll(bad);
                z++;
                layer++;
            }
        }
        return now;
    }

    private boolean fits(Try now, MultiblockState look, Cell cell) {
        if (!look.update(cell.pos(), cell.place())) {
            now.loaded = false;
            return false;
        }
        boolean fits = false;
        for (SimplePredicate rule : cell.place().limited) if (!fits && rule.predicate.test(look)) fits = true;
        for (SimplePredicate rule : cell.place().common) if (!fits && rule.predicate.test(look)) fits = true;
        if (fits && look.getTileEntity() instanceof IMachineBlockEntity machine && machine.getMetaMachine() instanceof IMultiPart part
                && part.isFormed() && !part.canShared() && !part.hasController(center)) {
            now.shared.add(cell);
            return false;
        }
        return fits;
    }

    private enum Kind { MISSING, WRONG, EMPTY, SHARED }

    /** Equal faults share a line. */
    private record Fault(Kind kind, Component wanted, Component found) {

        Component line(int count) {
            return switch (kind) {
                case MISSING -> Component.translatable(KEY + "missing", count, wanted);
                case WRONG -> Component.translatable(KEY + "wrong", count, found, wanted);
                case EMPTY -> Component.translatable(KEY + "empty", count, found);
                case SHARED -> Component.translatable(KEY + "shared", count, found);
            };
        }
    }

    private Report sum(Try now) {
        List<Component> lines = new ArrayList<>();
        List<Problem> places = new ArrayList<>();
        Map<Cell, SimplePredicate> filled = new IdentityHashMap<>();
        needed(now, lines, places, filled);
        Map<Fault, List<Cell>> faults = new LinkedHashMap<>();
        for (Cell cell : now.bad) if (!filled.containsKey(cell)) faults.computeIfAbsent(fault(now, cell), k -> new ArrayList<>()).add(cell);
        faults.entrySet().stream().sorted(Comparator.comparingInt(entry -> -entry.getValue().size())).forEach(entry -> {
            lines.add(entry.getKey().line(entry.getValue().size()));
            Component single = entry.getKey().line(1);
            for (Cell cell : entry.getValue()) places.add(new Problem(cell.pos(), single, false));
        });
        if (now.bad.isEmpty()) tooMany(now, lines, places);
        return lines.isEmpty() ? rest() : new Report(places, lines);
    }

    /** Hatches that every structure of this kind needs and this one lacks. They can go in any place that takes them. */
    private void needed(Try now, List<Component> lines, List<Problem> places, Map<Cell, SimplePredicate> filled) {
        Set<SimplePredicate> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        List<SimplePredicate> needed = new ArrayList<>();
        for (Cell cell : now.cells) {
            if (cell.place().isController) continue;
            for (SimplePredicate rule : cell.place().limited) {
                if (seen.add(rule) && rule.minCount > now.counts.all(rule) && !rules.stacks(rule).isEmpty()) needed.add(rule);
            }
        }
        needed.sort(Comparator.comparingInt(rules::order));
        List<Cell> open = null;
        for (SimplePredicate rule : needed) {
            int missing = rule.minCount - now.counts.all(rule);
            if (!rules.hatch(rule)) {
                if (now.bad.isEmpty()) lines.add(Component.translatable(KEY + "too_few", missing, wanted(rule), rule.minCount));
                continue;
            }
            if (open == null) open = best(now, now.cells.stream().filter(cell -> !cell.open() && !cell.place().isController && rules.hasHatch(cell.place())
                    && (level.isEmptyBlock(cell.pos()) || !(level.getBlockState(cell.pos()).getBlock() instanceof MetaMachineBlock))).toList());
            List<Cell> fits = open.stream().filter(cell -> Rules.accepts(cell.place(), rule)).toList();
            Component line = null;
            for (Cell cell : fits) {
                List<ItemStack> casing = options(cell);
                if (line == null && rules.hasCasing(cell.place()) && !casing.isEmpty()) {
                    line = Component.translatable(KEY + "hatch_in", missing, wanted(rule), casing.get(0).getHoverName());
                }
            }
            lines.add(line == null ? Component.translatable(KEY + "hatch", missing, wanted(rule)) : line);
            Component single = Component.translatable(KEY + "hatch", 1, wanted(rule));
            int holes = 0;
            for (Cell cell : fits) {
                if (holes == missing || !now.bad.contains(cell) || !level.isEmptyBlock(cell.pos()) || filled.containsKey(cell)) continue;
                filled.put(cell, rule);
                places.add(new Problem(cell.pos(), single, false));
                holes++;
            }
            if (holes < missing) fits.stream().filter(cell -> !level.isEmptyBlock(cell.pos())).limit(SPOTS)
                    .forEach(cell -> places.add(new Problem(cell.pos(), single, true)));
        }
    }

    private List<Cell> best(Try now, List<Cell> free) {
        Spots spots = TerminalBuild.spots(level, now.cells, center, front);
        Map<Cell, Double> scores = new IdentityHashMap<>();
        for (Cell cell : free) scores.put(cell, spots.score(cell.pos()));
        List<Cell> sorted = new ArrayList<>(free);
        sorted.sort(Comparator.comparingDouble(scores::get));
        return sorted;
    }

    private Fault fault(Try now, Cell cell) {
        Component found = level.getBlockState(cell.pos()).getBlock().getName();
        if (now.shared.contains(cell)) return new Fault(Kind.SHARED, null, found);
        if (cell.place().isAir()) return new Fault(Kind.EMPTY, null, found);
        Component wanted = wanted(cell);
        return level.isEmptyBlock(cell.pos()) ? new Fault(Kind.MISSING, wanted, null) : new Fault(Kind.WRONG, wanted, found);
    }

    private List<ItemStack> options(Cell cell) {
        List<ItemStack> all = new ArrayList<>(), plain = new ArrayList<>();
        for (List<SimplePredicate> group : List.of(cell.place().limited, cell.place().common)) {
            for (SimplePredicate rule : group) {
                all.addAll(rules.stacks(rule));
                if (!rules.hatch(rule)) plain.addAll(rules.stacks(rule));
            }
        }
        return plain.isEmpty() ? all : plain;
    }

    private Component wanted(Cell cell) {
        if (!rules.hasCasing(cell.place())) {
            for (List<SimplePredicate> group : List.of(cell.place().limited, cell.place().common)) {
                for (SimplePredicate rule : group) if (rules.hatch(rule)) return wanted(rule);
            }
        }
        List<ItemStack> options = options(cell);
        return options.isEmpty() ? Component.translatable(KEY + "something") : some(options);
    }

    private Component wanted(SimplePredicate rule) {
        Component part = rules.part(rule);
        return part != null ? part : some(rules.stacks(rule));
    }

    private static Component some(List<ItemStack> options) {
        Component first = options.get(0).getHoverName();
        return options.size() == 1 ? first : Component.translatable(KEY + "or_similar", first);
    }

    private void tooMany(Try now, List<Component> lines, List<Problem> places) {
        now.used.forEach((rule, cells) -> {
            if (rule.maxCount == -1 || now.counts.all(rule) <= rule.maxCount) return;
            Component line = Component.translatable(KEY + "too_many", now.counts.all(rule) - rule.maxCount, wanted(rule), rule.maxCount);
            lines.add(line);
            for (Cell cell : cells) places.add(new Problem(cell.pos(), line, false));
        });
    }

    /** What only GregTech's own check knows. */
    private Report rest() {
        MultiblockState look = new MultiblockState(level, center);
        if (look.getController() == null || pattern.checkPatternAt(look, false)) return NOTHING;
        PatternError error = look.error;
        if (error == null) return NOTHING;
        Component text = error instanceof PatternStringError plain ? Component.translatable(plain.translateKey) : error.getErrorInfo();
        return new Report(List.of(new Problem(look.getPos(), text, false)), List.of(text));
    }
}
