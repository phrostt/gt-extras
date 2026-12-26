package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;
import com.gregtechceu.gtceu.utils.GTUtil;

import com.gtextras.GTExtras;
import com.gtextras.mixin.BlockPatternAccessor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Builds a structure like GregTech's terminal does, but gives the hatches their places first: next to the controller, where they
 * can be reached. Everything else is filled in afterwards.
 */
public final class TerminalBuild {

    private final BlockPattern pattern;
    private final Player player;
    private final Level level;
    private final BlockPos center;
    private final IMultiController controller;
    private final Rules rules = new Rules();
    private final Counts counts = new Counts();
    private final Map<BlockPos, Object> blocks = new HashMap<>();
    private final Set<BlockPos> placed = new HashSet<>();

    private TerminalBuild(BlockPattern pattern, Player player, IMultiController controller) {
        this.pattern = pattern;
        this.player = player;
        this.level = player.level();
        this.controller = controller;
        this.center = controller.self().getPos();
    }

    /** False if GregTech has to do it. */
    public static boolean run(BlockPattern pattern, Player player, MultiblockState state) {
        IMultiController controller = state.getController();
        if (controller == null) return false;
        TerminalBuild build = new TerminalBuild(pattern, player, controller);
        try {
            build.fill();
            return true;
        } catch (RuntimeException e) {
            GTExtras.LOGGER.error("[{}] could not build {} with the terminal", GTExtras.MOD_ID, controller.self().getDefinition().getId(), e);
            return !build.placed.isEmpty();
        }
    }

    private void fill() {
        Direction front = controller.self().getFrontFacing(), up = controller.self().getUpwardsFacing();
        boolean flipped = controller.self().isFlipped();
        List<Cell> cells = new ArrayList<>();
        int z = -((BlockPatternAccessor) pattern).gtextras$centerOffset()[4], layer = 0;
        for (int aisle = 0; aisle < pattern.aisleRepetitions.length; aisle++) {
            for (int r = 0; r < pattern.aisleRepetitions[aisle][0]; r++) Cell.slice(cells, pattern, aisle, z++, layer++, center, front, up, flipped);
        }
        MultiblockState look = new MultiblockState(level, center);
        look.clean();
        blocks.put(center, controller);
        List<Cell> empty = new ArrayList<>();
        for (Cell cell : cells) {
            if (cell.pos().equals(center)) continue;
            if (level.isEmptyBlock(cell.pos())) {
                empty.add(cell);
                continue;
            }
            blocks.put(cell.pos(), level.getBlockState(cell.pos()));
            if (cell.open() || !look.update(cell.pos(), cell.place())) continue;
            for (SimplePredicate rule : cell.place().limited) if (rule.predicate.test(look)) counts.add(rule, cell.layer());
            for (SimplePredicate rule : cell.place().common) if (rules.hatch(rule) && rule.predicate.test(look)) counts.add(rule, cell.layer());
        }
        Set<Cell> taken = hatches(cells, empty, front);
        for (Cell cell : empty) if (!taken.contains(cell)) casing(cell);
        turn(front);
    }

    private Set<Cell> hatches(List<Cell> cells, List<Cell> empty, Direction front) {
        Set<Cell> taken = Collections.newSetFromMap(new IdentityHashMap<>());
        List<Cell> open = new ArrayList<>();
        Set<SimplePredicate> wanted = Collections.newSetFromMap(new IdentityHashMap<>());
        List<SimplePredicate> order = new ArrayList<>();
        for (Cell cell : empty) {
            if (!rules.hasHatch(cell.place()) || !rules.hasCasing(cell.place())) continue;
            open.add(cell);
            for (SimplePredicate rule : cell.place().limited) if (rules.hatch(rule) && wanted.add(rule)) order.add(rule);
            for (SimplePredicate rule : cell.place().common) if (rules.hatch(rule) && wanted.add(rule)) order.add(rule);
        }
        if (open.isEmpty()) return taken;
        Spots spots = spots(level, cells, center, front);
        Map<Cell, Double> scores = new IdentityHashMap<>();
        for (Cell cell : open) scores.put(cell, spots.score(cell.pos()));
        open.sort(Comparator.comparingDouble(scores::get));
        order.sort(Comparator.comparingInt(rules::order));
        for (SimplePredicate rule : order) {
            if (rule.minLayerCount > 0) {
                for (Cell cell : open) {
                    if (counts.layer(rule, cell.layer()) < rule.minLayerCount) take(rule, cell, taken);
                }
            }
            int goal = goal(rule);
            for (Cell cell : open) {
                if (counts.all(rule) >= goal) break;
                take(rule, cell, taken);
            }
        }
        return taken;
    }

    static Spots spots(Level level, List<Cell> cells, BlockPos center, Direction front) {
        List<BlockPos> full = new ArrayList<>();
        for (Cell cell : cells) if (!cell.open()) full.add(cell.pos());
        return new Spots(full, pos -> !level.isEmptyBlock(pos) && level.getBlockState(pos).isCollisionShapeFullBlock(level, pos), center, front);
    }

    private void take(SimplePredicate rule, Cell cell, Set<Cell> taken) {
        if (taken.contains(cell) || !Rules.accepts(cell.place(), rule) || counts.full(rule, cell.layer())) return;
        taken.add(cell);
        counts.add(rule, cell.layer());
        place(cell.pos(), rules.stacks(rule), true);
    }

    /** One of everything that is needed or carried, and up to the limit of what has one. */
    private int goal(SimplePredicate rule) {
        int needed = Math.max(0, rule.minCount), carried = count(player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null), rules.stacks(rule));
        int extra = 0;
        if (carried > 0) extra = rule.maxCount > 0 ? Math.min(carried, Math.min(rule.maxCount, 4)) : Math.max(1, rule.previewCount);
        else if (player.isCreative() && rule.previewCount != 0) extra = Math.max(1, rule.previewCount);
        int goal = Math.max(needed, extra);
        return rule.maxCount == -1 ? goal : Math.min(goal, rule.maxCount);
    }

    private void casing(Cell cell) {
        boolean plain = rules.hasCasing(cell.place());
        List<SimplePredicate> limited = new ArrayList<>(), common = new ArrayList<>();
        for (SimplePredicate rule : cell.place().limited) if (!plain || !rules.hatch(rule)) limited.add(rule);
        for (SimplePredicate rule : cell.place().common) if (!plain || !rules.hatch(rule)) common.add(rule);
        SimplePredicate needed = null;
        for (SimplePredicate rule : limited) {
            if (needed == null && rule.minLayerCount > 0 && counts.layer(rule, cell.layer()) < rule.minLayerCount && !counts.full(rule, cell.layer())) needed = rule;
        }
        for (SimplePredicate rule : limited) {
            if (needed == null && rule.minCount > 0 && counts.all(rule) < rule.minCount && !counts.full(rule, cell.layer())) needed = rule;
        }
        if (needed != null) {
            counts.add(needed, cell.layer());
            place(cell.pos(), rules.stacks(needed), false);
            return;
        }
        List<ItemStack> options = new ArrayList<>();
        for (SimplePredicate rule : limited) {
            if (!counts.full(rule, cell.layer())) options.addAll(rules.stacks(rule));
        }
        for (SimplePredicate rule : common) options.addAll(rules.stacks(rule));
        ItemStack used = place(cell.pos(), options, false);
        for (SimplePredicate rule : limited) if (matches(used, rules.stacks(rule))) counts.add(rule, cell.layer());
    }

    private record Slot(IItemHandler from, int index) {}

    private static boolean matches(ItemStack stack, List<ItemStack> options) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) return false;
        for (ItemStack option : options) if (GTUtil.isSameItemSameTags(option, stack)) return true;
        return false;
    }

    private static Slot find(IItemHandler from, List<ItemStack> options) {
        if (from == null) return null;
        for (int i = 0; i < from.getSlots(); i++) {
            ItemStack stack = from.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            IItemHandler inner = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
            if (inner != null) {
                Slot found = find(inner, options);
                if (found != null) return found;
            } else if (matches(stack, options)) return new Slot(from, i);
        }
        return null;
    }

    private static int count(IItemHandler from, List<ItemStack> options) {
        if (from == null) return 0;
        int count = 0;
        for (int i = 0; i < from.getSlots(); i++) {
            ItemStack stack = from.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            IItemHandler inner = stack.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
            if (inner != null) count += count(inner, options);
            else if (matches(stack, options)) count += stack.getCount();
        }
        return count;
    }

    /** What was placed, or nothing. */
    private ItemStack place(BlockPos pos, List<ItemStack> options, boolean hatch) {
        if (options.isEmpty()) return ItemStack.EMPTY;
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = null;
        if (!player.isCreative() || hatch) {
            slot = find(player.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null), options);
            if (slot != null) stack = slot.from().getStackInSlot(slot.index()).copy();
        }
        if (stack.isEmpty() && player.isCreative()) {
            for (ItemStack option : options) {
                if (option.isEmpty() || !(option.getItem() instanceof BlockItem)) continue;
                stack = option.copy();
                break;
            }
        }
        if (!(stack.getItem() instanceof BlockItem item)) return ItemStack.EMPTY;
        ItemStack used = stack.copy();
        BlockPlaceContext context = new BlockPlaceContext(level, player, InteractionHand.MAIN_HAND, stack,
                BlockHitResult.miss(player.getEyePosition(0), Direction.UP, pos));
        if (item.place(context) != InteractionResult.FAIL) {
            placed.add(pos);
            if (slot != null && !player.isCreative()) slot.from().extractItem(slot.index(), 1, false);
        }
        if (level.getBlockEntity(pos) instanceof IMachineBlockEntity machine) blocks.put(pos, machine.getMetaMachine());
        else blocks.put(pos, level.getBlockState(pos));
        return placed.contains(pos) ? used : ItemStack.EMPTY;
    }

    /** Turns what was placed towards open air, the front first. */
    private void turn(Direction front) {
        BlockPatternAccessor access = (BlockPatternAccessor) pattern;
        blocks.forEach((pos, block) -> {
            if (!placed.contains(pos)) return;
            if (block instanceof BlockState state) {
                access.gtextras$resetFacing(pos, state, front, (p, side) -> free(p.relative(side)), turned -> level.setBlock(pos, turned, 3));
            } else if (block instanceof MetaMachine machine && !(block instanceof IMultiController)) {
                access.gtextras$resetFacing(pos, machine.getBlockState(), front,
                        (p, side) -> free(p.relative(side)) && machine.isFacingValid(side), turned -> level.setBlock(pos, turned, 3));
            }
        });
    }

    private boolean free(BlockPos pos) {
        Object block = blocks.get(pos);
        return block == null || block instanceof BlockState state && state.isAir();
    }
}
