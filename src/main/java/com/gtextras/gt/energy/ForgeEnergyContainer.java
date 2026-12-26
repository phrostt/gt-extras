package com.gtextras.gt.energy;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableRecipeHandlerTrait;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

import java.util.List;

/** The energy inside a dynamo. Recipes fill it, and it empties itself into whatever is next to it. */
public final class ForgeEnergyContainer extends NotifiableRecipeHandlerTrait<Long> implements IEnergyStorage {

    /** Ticks of full output that fit inside. */
    private static final int BUFFER = 200;
    private static final Direction[] SIDES = Direction.values();

    private final ForgeEnergyDynamoMachine dynamo;
    private final long rate;
    private long stored;
    private long sent;
    private int turn;
    private TickableSubscription ticking;

    ForgeEnergyContainer(ForgeEnergyDynamoMachine dynamo, int tier, int amperage) {
        super(dynamo);
        this.dynamo = dynamo;
        this.rate = rateFor(tier) * amperage;
    }

    /** One amp at the voltage of a tier turned into Forge Energy, at the ratio from GregTech's own config. */
    public static long rateFor(int tier) {
        return GTValues.V[tier] * Math.max(1, ConfigHolder.INSTANCE.compat.energy.euToFeRatio);
    }

    public static long capacityFor(int tier, int amperage) {
        return rateFor(tier) * amperage * BUFFER;
    }

    public long rate() {
        return rate;
    }

    long capacity() {
        return rate * BUFFER;
    }

    long stored() {
        return stored;
    }

    /** What left it during the last tick. */
    long sent() {
        return sent;
    }

    private void set(long value) {
        if (value == stored) return;
        stored = Math.max(0, Math.min(capacity(), value));
        notifyListeners();
        machine.markDirty();
    }

    @Override
    public void onMachineLoad() {
        super.onMachineLoad();
        if (!machine.isRemote()) ticking = machine.subscribeServerTick(ticking, this::tick);
    }

    @Override
    public void onMachineUnLoad() {
        super.onMachineUnLoad();
        if (ticking != null) {
            ticking.unsubscribe();
            ticking = null;
        }
    }

    private void tick() {
        sent = 0;
        if (stored <= 0 || !dynamo.isWorkingEnabled() || !(machine.getLevel() instanceof ServerLevel level)) return;
        long budget = Math.min(stored, rate), left = budget;
        turn = (turn + 1) % SIDES.length;
        for (int i = 0; i < SIDES.length && left > 0; i++) {
            Direction side = SIDES[(turn + i) % SIDES.length];
            BlockPos next = machine.getPos().relative(side);
            if (!level.isLoaded(next)) continue;
            BlockEntity neighbour = level.getBlockEntity(next);
            if (neighbour == null) continue;
            IEnergyStorage target = neighbour.getCapability(ForgeCapabilities.ENERGY, side.getOpposite()).resolve().orElse(null);
            if (target == null || !target.canReceive()) continue;
            left -= push(target, left);
        }
        sent = budget - left;
        set(stored - sent);
    }

    /** One call moves at most two billion, so the biggest dynamos need a few. */
    private static long push(IEnergyStorage target, long amount) {
        long moved = 0;
        while (moved < amount) {
            int offer = (int) Math.min(Integer.MAX_VALUE, amount - moved), taken = target.receiveEnergy(offer, false);
            if (taken <= 0) break;
            moved += taken;
            if (taken < offer) break;
        }
        return Math.min(moved, amount);
    }

    @Override
    public List<Long> handleRecipeInner(IO io, GTRecipe recipe, List<Long> left, boolean simulate) {
        if (io != IO.OUT) return left;
        long wanted = 0;
        for (Long amount : left) if (amount != null) wanted += amount;
        if (wanted <= 0) return null;
        long room = capacity() - stored;
        boolean everyTick = ForgeEnergyCapability.perTick(recipe) > 0;
        long taken = Math.min(wanted, everyTick ? Math.min(room, rate) : room);
        if (!simulate && taken > 0) set(stored + taken);
        if (taken >= wanted) return null;
        explain(recipe, everyTick && room >= rate ? Component.translatable("gtextras.fe.too_much", String.format("%,d", wanted), String.format("%,d", rate)) :
                Component.translatable("gtextras.fe.full"));
        return new java.util.ArrayList<>(List.of(wanted - taken));
    }

    private void explain(GTRecipe recipe, Component reason) {
        for (IMultiController controller : dynamo.getControllers()) {
            if (controller instanceof IRecipeLogicMachine worker) RecipeLogic.putFailureReason(worker.getRecipeLogic(), recipe, reason);
        }
    }

    @Override
    public List<Object> getContents() {
        return List.of(stored);
    }

    @Override
    public double getTotalContentAmount() {
        return stored;
    }

    @Override
    public RecipeCapability<Long> getCapability() {
        return ForgeEnergyCapability.CAP;
    }

    @Override
    public IO getHandlerIO() {
        return IO.OUT;
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (!forDrop) tag.putLong("gtextras_fe", stored);
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        stored = Math.max(0, Math.min(capacity(), tag.getLong("gtextras_fe")));
    }

    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        return 0;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        if (amount <= 0 || !dynamo.isWorkingEnabled()) return 0;
        int taken = (int) Math.min(Math.min(amount, rate), stored);
        if (!simulate && taken > 0 && !machine.isRemote()) set(stored - taken);
        return taken;
    }

    @Override
    public int getEnergyStored() {
        return (int) Math.min(Integer.MAX_VALUE, stored);
    }

    @Override
    public int getMaxEnergyStored() {
        return (int) Math.min(Integer.MAX_VALUE, capacity());
    }

    @Override
    public boolean canExtract() {
        return true;
    }

    @Override
    public boolean canReceive() {
        return false;
    }
}
