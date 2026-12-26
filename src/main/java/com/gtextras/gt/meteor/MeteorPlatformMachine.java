package com.gtextras.gt.meteor;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockDisplayText;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;
import com.gtextras.gt.trait.HatchConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import wayoftime.bloodmagic.entity.projectile.EntityMeteor;
import wayoftime.bloodmagic.recipe.RecipeMeteor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Calls Blood Magic meteors, stops them above itself and takes them apart from the bottom up.
 * The pattern is free: the pad is centred on the tractor beam casings, or on the whole structure if there are none.
 */
public class MeteorPlatformMachine extends WorkableElectricMultiblockMachine implements IMachineLife {

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            MeteorPlatformMachine.class, WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    public static final int IDLE = 0, BRAKING = 1, HARVESTING = 2;
    public static final int GAP = 6;
    public static final int MIN_TIER = GTValues.HV;
    private static final int CATCH_MARGIN = 4;
    private static final int NEXT_DELAY = 20;
    private static final int BRAKE_TICKS = 60;
    private static final int CALL_TIMEOUT = 600;
    private static final int FLUSH_INTERVAL = 5;
    private static final int DEFAULT_BEAMS = 16;
    private static final int SLOW_BEAM = 8, VISIBLE_BREAK = 4;
    private static final int OFFSET = 512;
    private static final ItemStack TOOL = new ItemStack(Items.NETHERITE_PICKAXE);

    @DescSynced
    private int phase = IDLE;
    @DescSynced
    private boolean shielded;
    @DescSynced
    private boolean outputFull;

    @DescSynced
    private BlockPos padTop = BlockPos.ZERO;
    @DescSynced
    private int radius;
    @DescSynced
    private int layer;
    @DescSynced
    private int heldY;
    @DescSynced
    private boolean beaming;
    /** Three characters per emitter: its offset from the pad, each plus OFFSET. */
    @DescSynced
    private String emitters = "";
    /** One character per emitter: the block it burns, as an index into the meteor's shape plus one, or 0. */
    @DescSynced
    private String targets = "";

    private EntityMeteor held;
    private double brakeFrom;
    private double brakeSpeed;
    private int falling;
    private Component missing;
    private BlockPos centre = BlockPos.ZERO;
    private BitSet placed = new BitSet();
    private int total;
    private int[] target = new int[0];
    private int[] left = new int[0];
    private int cooldown;
    private final List<ItemStack> pending = new ArrayList<>();
    private final List<ItemStack> waiting = new ArrayList<>();

    private AABB pad;
    private TickableSubscription ticker;

    public MeteorPlatformMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public boolean isRecipeLogicAvailable() {
        return false;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (isRemote()) MeteorField.add(getLevel(), this);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        stop();
        MeteorField.remove(getLevel(), this);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        measure();
        MeteorField.add(getLevel(), this);
        ticker = subscribeServerTick(ticker, this::tick);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        stop();
        if (!isRemote()) MeteorField.remove(getLevel(), this);
    }

    @Override
    public void onPartUnload() {
        super.onPartUnload();
        stop();
    }

    @Override
    public void onMachineRemoved() {
        Level level = getLevel();
        if (level != null) {
            pending.forEach(stack -> Block.popResource(level, getPos(), stack));
            waiting.forEach(stack -> Block.popResource(level, getPos(), stack));
        }
        pending.clear();
        waiting.clear();
    }

    private void stop() {
        if (ticker != null) {
            ticker.unsubscribe();
            ticker = null;
        }
        shielded = false;
        beaming = false;
        if (phase == BRAKING) phase = IDLE;
        held = null;
    }

    private void measure() {
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        AABB tractor = null;
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : getMultiblockState().getCache()) {
            BlockState state = getLevel().getBlockState(pos);
            if (state.isAir()) continue;
            if (state.is(MeteorBlocks.TRACTOR.get())) tractor = tractor == null ? new AABB(pos) : tractor.minmax(new AABB(pos));
            if (state.is(MeteorBlocks.EMITTER.get())) found.add(pos.immutable());
            minX = Math.min(minX, pos.getX());
            minY = Math.min(minY, pos.getY());
            minZ = Math.min(minZ, pos.getZ());
            maxX = Math.max(maxX, pos.getX());
            maxY = Math.max(maxY, pos.getY());
            maxZ = Math.max(maxZ, pos.getZ());
        }
        if (minX > maxX) return;
        pad = new AABB(minX, minY, minZ, maxX + 1, maxY + 1, maxZ + 1);
        padTop = tractor == null ? new BlockPos((minX + maxX) >> 1, maxY, (minZ + maxZ) >> 1) :
                BlockPos.containing(tractor.getCenter().x, tractor.maxY - 1, tractor.getCenter().z);
        StringBuilder packed = new StringBuilder();
        found.sort(Comparator.comparingLong(BlockPos::asLong));
        for (BlockPos pos : found) {
            packed.append((char) (pos.getX() - padTop.getX() + OFFSET)).append((char) (pos.getY() - padTop.getY() + OFFSET))
                    .append((char) (pos.getZ() - padTop.getZ() + OFFSET));
        }
        emitters = packed.toString();
    }

    /** How many ticks one beam needs for one block. */
    public int getTicksPerBlock() {
        return HatchConfig.beamTicks(Math.max(MIN_TIER, getTier()));
    }

    public int getBeams() {
        return emitters.isEmpty() ? DEFAULT_BEAMS : emitters.length() / 3;
    }

    /** The emitter's offset from the pad's top block. */
    public BlockPos getEmitter(int beam) {
        int at = beam * 3;
        if (at + 2 >= emitters.length()) return BlockPos.ZERO;
        return new BlockPos(emitters.charAt(at) - OFFSET, emitters.charAt(at + 1) - OFFSET, emitters.charAt(at + 2) - OFFSET);
    }

    /** The block a beam burns, as an offset from the pad's top block, or null if it has none. */
    public BlockPos getTarget(int beam) {
        int index = beam < targets.length() ? targets.charAt(beam) - 1 : -1;
        int[][] shape = MeteorShape.of(radius);
        if (index < 0 || index >= shape.length) return null;
        return new BlockPos(shape[index][0], GAP + radius + shape[index][1], shape[index][2]);
    }

    public long getUpkeep() {
        return GTValues.VA[Math.max(MIN_TIER, getTier())];
    }

    /** One and a half times the harvest cost: a full energy hatch fed one amp lasts the whole stop. */
    public long getBrakeCost() {
        return getUpkeep() * 3 / 2;
    }

    public boolean isPartOfPlatform(BlockPos pos) {
        return getMultiblockState().isPosInCache(pos);
    }

    public boolean isShielded() {
        return isFormed() && shielded;
    }

    public int getPhase() {
        return phase;
    }

    public int getRadius() {
        return radius;
    }

    public BlockPos getPadTop() {
        return padTop;
    }

    public int getLayer() {
        return layer;
    }

    public int getHeldY() {
        return heldY;
    }

    public boolean isBeaming() {
        return beaming;
    }

    public String getMissing() {
        return missing == null ? "" : missing.getString();
    }

    public int getWaiting() {
        return waiting.size();
    }

    private long reserve() {
        long capacity = energyContainer == null ? 0 : energyContainer.getEnergyCapacity();
        return Math.max(getBrakeCost(), Math.min(getBrakeCost() * BRAKE_TICKS, capacity * 9 / 10));
    }

    private boolean drain(long cost) {
        if (energyContainer == null || energyContainer.getEnergyStored() < cost) return false;
        energyContainer.changeEnergy(-cost);
        return true;
    }

    private void tick() {
        if (!(getLevel() instanceof ServerLevel level) || !isFormed() || pad == null) return;
        boolean on = recipeLogic.isWorkingEnabled() && getTier() >= MIN_TIER;
        long stored = energyContainer == null ? 0 : energyContainer.getEnergyStored();
        shielded = on && stored >= getUpkeep();
        beaming = false;
        if (falling > 0) falling--;
        if (shielded) {
            List<EntityMeteor> sky = sky(level);
            if (phase == IDLE && stored >= getBrakeCost()) grab(level, sky);
            absorb(level, sky);
        }
        if (phase == BRAKING) brake(level, on);
        else if (phase == HARVESTING) harvest(level, on);
        else if (shielded) next(level, stored);
    }

    private List<EntityMeteor> sky(ServerLevel level) {
        AABB box = new AABB(pad.minX, pad.maxY, pad.minZ, pad.maxX, padTop.getY() + GAP + 96, pad.maxZ);
        List<EntityMeteor> found = level.getEntitiesOfClass(EntityMeteor.class, box,
                meteor -> meteor != held && fits(level, size(level, meteor)));
        found.sort(Comparator.comparingDouble(EntityMeteor::getY));
        return found;
    }

    private int size(ServerLevel level, EntityMeteor meteor) {
        RecipeMeteor recipe = MeteorRecipes.find(level, meteor.getContainedStack());
        return recipe == null ? 0 : MeteorRecipes.radius(recipe);
    }

    boolean fits(ServerLevel level, int size) {
        return size > 0 && padTop.getY() + GAP + size * 2 < level.getMaxBuildHeight();
    }

    private void grab(ServerLevel level, List<EntityMeteor> sky) {
        if (sky.isEmpty() || !waiting.isEmpty()) return;
        EntityMeteor meteor = sky.get(0);
        int size = size(level, meteor);
        double left = meteor.getY() - (padTop.getY() + GAP + size);
        if (left > BRAKE_TICKS) return;
        held = meteor;
        radius = size;
        brakeFrom = Math.max(1, left);
        brakeSpeed = Math.max(-meteor.getDeltaMovement().y, 2 * brakeFrom / BRAKE_TICKS);
        phase = BRAKING;
        falling = 0;
        sky.remove(0);
        level.playSound(null, padTop, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 4f, 0.6f);
    }

    private void brake(ServerLevel level, boolean on) {
        if (held == null || held.isRemoved() || !on || !drain(getBrakeCost())) {
            held = null;
            phase = IDLE;
            level.playSound(null, padTop, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 4f, 0.6f);
            return;
        }
        beaming = true;
        heldY = (int) Math.floor(held.getY());
        double left = held.getY() - (padTop.getY() + GAP + radius);
        if (left <= 0.4) {
            RecipeMeteor recipe = MeteorRecipes.find(level, held.getContainedStack());
            held.discard();
            held = null;
            form(level, recipe, new BlockPos(padTop.getX(), padTop.getY() + GAP + radius, padTop.getZ()));
            return;
        }
        double speed = Math.min(left, Math.max(0.1, brakeSpeed * Math.sqrt(Math.min(1, left / brakeFrom))));
        held.setDeltaMovement(new Vec3((padTop.getX() + 0.5 - held.getX()) * 0.1, 0.04 - speed,
                (padTop.getZ() + 0.5 - held.getZ()) * 0.1));
        held.hurtMarked = true;
    }

    private void absorb(ServerLevel level, List<EntityMeteor> sky) {
        for (EntityMeteor meteor : sky) {
            double limit = level.getHeight(Heightmap.Types.MOTION_BLOCKING, meteor.getBlockX(), meteor.getBlockZ());
            if (phase == BRAKING) limit = Math.max(limit, held.getY());
            else if (phase == HARVESTING) limit = Math.max(limit, padTop.getY() + GAP + radius * 2);
            else limit = Math.max(limit, padTop.getY() + GAP + size(level, meteor));
            if (meteor.getY() - CATCH_MARGIN > limit) continue;
            waiting.add(meteor.getContainedStack().copyWithCount(1));
            meteor.discard();
            falling = 0;
            markDirty();
        }
    }

    private void next(ServerLevel level, long stored) {
        if (cooldown > 0) {
            cooldown--;
            return;
        }
        if (waiting.isEmpty()) {
            if (falling > 0 || getOffsetTimer() % 10 != 0) return;
            missing = MeteorCall.attempt(this, level, padTop, stored, reserve());
            if (missing == null) {
                falling = CALL_TIMEOUT;
                markDirty();
            }
            return;
        }
        ItemStack catalyst = waiting.get(0);
        RecipeMeteor recipe = MeteorRecipes.find(level, catalyst);
        int size = recipe == null ? 0 : MeteorRecipes.radius(recipe);
        if (!fits(level, size)) {
            waiting.remove(0);
            store(catalyst);
            flush();
            return;
        }
        if (!drain(getUpkeep())) return;
        waiting.remove(0);
        radius = size;
        form(level, recipe, new BlockPos(padTop.getX(), padTop.getY() + GAP + size, padTop.getZ()));
    }

    private void form(ServerLevel level, RecipeMeteor recipe, BlockPos at) {
        int[][] shape = MeteorShape.of(radius);
        BlockState[] before = new BlockState[shape.length];
        for (int i = 0; i < shape.length; i++) before[i] = level.getBlockState(at.offset(shape[i][0], shape[i][1], shape[i][2]));
        MeteorRecipes.build(recipe, level, at);
        placed = new BitSet(shape.length);
        for (int i = 0; i < shape.length; i++) {
            BlockState now = level.getBlockState(at.offset(shape[i][0], shape[i][1], shape[i][2]));
            if (now != before[i] && !now.isAir()) placed.set(i);
        }
        centre = at;
        total = placed.cardinality();
        target = new int[0];
        layer = -radius;
        phase = HARVESTING;
        level.playSound(null, at, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 4f, 0.5f);
        markDirty();
    }

    private void harvest(ServerLevel level, boolean on) {
        if (!pending.isEmpty() && getOffsetTimer() % FLUSH_INTERVAL == 0) flush();
        outputFull = pending.size() > 64;
        if (placed.isEmpty()) {
            targets = "";
            if (pending.isEmpty()) {
                phase = IDLE;
                cooldown = NEXT_DELAY;
                markDirty();
            }
            return;
        }
        if (!on || outputFull || !drain(getUpkeep())) return;
        beaming = true;

        int[][] shape = MeteorShape.of(radius);
        int beams = getBeams(), ticks = getTicksPerBlock();
        if (target.length != beams) {
            target = new int[beams];
            left = new int[beams];
            Arrays.fill(target, -1);
            for (int i = 0; i < beams; i++) {
                target[i] = pick(level, shape, i);
                left[i] = 1 + ticks * (i * 7 % beams + 1) / beams;
            }
        }
        char[] shown = new char[beams];
        for (int i = 0; i < beams; i++) {
            if (target[i] < 0 || !placed.get(target[i])) {
                target[i] = pick(level, shape, i);
                left[i] = ticks;
            }
            if (target[i] < 0) continue;
            left[i] = Math.min(left[i], ticks) - 1;
            BlockPos pos = at(shape[target[i]]);
            if (left[i] <= 0) {
                burn(level, pos, i, ticks);
                placed.clear(target[i]);
                target[i] = pick(level, shape, i);
                left[i] = ticks;
            } else if (ticks >= SLOW_BEAM) {
                int stage = 9 - left[i] * 10 / ticks;
                if (stage != 9 - (left[i] + 1) * 10 / ticks) level.destroyBlockProgress(crack(i), pos, stage);
            }
            shown[i] = (char) (target[i] + 1);
        }
        targets = new String(shown);
        markDirty();
    }

    /** The nearest free block to the emitter in the lowest layer that has one. */
    private int pick(ServerLevel level, int[][] shape, int beam) {
        BlockPos emitter = getEmitter(beam);
        while (true) {
            int best = -1, bestDistance = Integer.MAX_VALUE, height = 0;
            for (int i = placed.nextSetBit(0); i >= 0; i = placed.nextSetBit(i + 1)) {
                if (best >= 0 && shape[i][1] != height) break;
                if (taken(i)) continue;
                height = shape[i][1];
                int dx = shape[i][0] - emitter.getX(), dz = shape[i][2] - emitter.getZ();
                int distance = dx * dx + dz * dz;
                if (distance < bestDistance) {
                    best = i;
                    bestDistance = distance;
                }
            }
            if (best < 0) return -1;
            BlockState state = level.getBlockState(at(shape[best]));
            if (!state.isAir() && !state.hasBlockEntity()) {
                layer = height;
                return best;
            }
            placed.clear(best);
        }
    }

    private boolean taken(int index) {
        for (int other : target) if (other == index) return true;
        return false;
    }

    private void burn(ServerLevel level, BlockPos pos, int beam, int ticks) {
        if (ticks >= SLOW_BEAM) level.destroyBlockProgress(crack(beam), pos, -1);
        BlockState state = level.getBlockState(pos);
        if (state.isAir() || state.hasBlockEntity()) return;
        Block.getDrops(state, level, pos, null, null, TOOL).forEach(this::store);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        if (ticks >= VISIBLE_BREAK) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5,
                    pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.05);
        }
    }

    private BlockPos at(int[] offset) {
        return centre.offset(offset[0], offset[1], offset[2]);
    }

    /** Crack ids are negative, so they never match an entity's. */
    private int crack(int beam) {
        return Integer.MIN_VALUE + (getPos().hashCode() & 0xFFFFFF) * 64 + beam;
    }

    private void store(ItemStack drop) {
        for (ItemStack held : pending) {
            if (held.getCount() < held.getMaxStackSize() && ItemStack.isSameItemSameTags(held, drop)) {
                int moved = Math.min(drop.getCount(), held.getMaxStackSize() - held.getCount());
                held.grow(moved);
                drop.shrink(moved);
                if (drop.isEmpty()) return;
            }
        }
        if (!drop.isEmpty()) pending.add(drop);
    }

    private void flush() {
        pending.removeIf(stack -> {
            GTRecipe out = GTRecipeBuilder.ofRaw().outputItems(stack.copy()).buildRawRecipe();
            if (!RecipeHelper.handleRecipe(this, out, IO.OUT, out.outputs, Collections.emptyMap(), false, true).isSuccess()) {
                return false;
            }
            return RecipeHelper.handleRecipeIO(this, out, IO.OUT, Collections.emptyMap()).isSuccess();
        });
    }

    private static String decimal(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(Math.round(value * 100) / 100.0);
    }

    @Override
    public void addDisplayText(List<Component> text) {
        MultiblockDisplayText.builder(text, isFormed())
                .setWorkingStatus(recipeLogic.isWorkingEnabled(), phase != IDLE)
                .addEnergyUsageLine(energyContainer)
                .addEnergyTierLine(getTier());
        if (!isFormed()) return;
        String key = "gtextras.meteor.";
        if (getTier() < MIN_TIER) {
            text.add(Component.translatable(key + "tier", GTValues.VNF[MIN_TIER]).withStyle(ChatFormatting.RED));
        } else if (!recipeLogic.isWorkingEnabled()) {
            text.add(Component.translatable(key + "paused").withStyle(ChatFormatting.GRAY));
        } else if (!shielded) {
            text.add(Component.translatable(key + "no_power").withStyle(ChatFormatting.RED));
        } else if (phase == HARVESTING) {
            int done = total - placed.cardinality();
            text.add(Component.translatable(key + "harvesting", done * 100 / Math.max(1, total)).withStyle(ChatFormatting.GREEN));
            text.add(Component.translatable(key + "blocks", done, total).withStyle(ChatFormatting.GRAY));
        } else if (phase == BRAKING) {
            text.add(Component.translatable(key + "braking").withStyle(ChatFormatting.AQUA));
        } else if (falling > 0) {
            text.add(Component.translatable(key + "falling").withStyle(ChatFormatting.AQUA));
        } else if (missing != null) {
            text.add(missing.copy().withStyle(ChatFormatting.YELLOW));
        }
        if (outputFull) text.add(Component.translatable(key + "full").withStyle(ChatFormatting.RED));
        if (!waiting.isEmpty()) {
            text.add(Component.translatable(key + "queued", waiting.size()).withStyle(ChatFormatting.AQUA));
        }
        text.add(Component.translatable(key + "speed", getBeams(), decimal(getTicksPerBlock() / 20.0),
                decimal(getBeams() * 20.0 / getTicksPerBlock())).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (forDrop) return;
        ListTag items = new ListTag();
        pending.forEach(stack -> items.add(stack.save(new CompoundTag())));
        tag.put("meteorItems", items);
        ListTag queue = new ListTag();
        waiting.forEach(stack -> queue.add(stack.save(new CompoundTag())));
        tag.put("meteorQueue", queue);
        tag.putInt("meteorFalling", falling);
        if (phase != HARVESTING) return;
        tag.putLong("meteorCentre", centre.asLong());
        tag.putInt("meteorRadius", radius);
        tag.putInt("meteorTotal", total);
        tag.putLongArray("meteorBlocks", placed.toLongArray());
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        pending.clear();
        for (Tag item : tag.getList("meteorItems", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.of((CompoundTag) item);
            if (!stack.isEmpty()) pending.add(stack);
        }
        waiting.clear();
        for (Tag item : tag.getList("meteorQueue", Tag.TAG_COMPOUND)) {
            ItemStack stack = ItemStack.of((CompoundTag) item);
            if (!stack.isEmpty()) waiting.add(stack);
        }
        falling = tag.getInt("meteorFalling");
        if (!tag.contains("meteorCentre")) return;
        centre = BlockPos.of(tag.getLong("meteorCentre"));
        radius = tag.getInt("meteorRadius");
        placed = BitSet.valueOf(tag.getLongArray("meteorBlocks"));
        total = placed.cardinality();
        if (tag.contains("meteorTotal")) total = tag.getInt("meteorTotal");
        else placed.clear(0, tag.getInt("meteorCursor"));
        target = new int[0];
        phase = HARVESTING;
    }
}
