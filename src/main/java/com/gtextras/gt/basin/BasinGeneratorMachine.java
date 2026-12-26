package com.gtextras.gt.basin;

import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.gtextras.gt.energy.ForgeEnergyCapability;
import com.gtextras.gt.energy.ForgeEnergyContainer;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/** A generator that runs on the difference between a hot and a cold basin of blocks. */
public class BasinGeneratorMachine extends WorkableElectricMultiblockMachine {

    /** Ticks between two looks into the basins. */
    private static final int CYCLE = 20;

    private final BasinSetup setup;
    private long[] hotCells = {}, coldCells = {};

    public BasinGeneratorMachine(IMachineBlockEntity holder, BasinSetup setup) {
        super(holder);
        this.setup = setup;
    }

    @Override
    protected RecipeLogic createRecipeLogic(Object... args) {
        return new BasinLogic(this);
    }

    @Override
    public void onStructureFormed() {
        hotCells = cells(BasinSetup.HOT);
        coldCells = cells(BasinSetup.COLD);
        super.onStructureFormed();
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        hotCells = coldCells = new long[0];
    }

    private long[] cells(String key) {
        LongOpenHashSet found = getMultiblockState().getMatchContext().get(key);
        return found == null ? new long[0] : found.toLongArray();
    }

    /** The basins can change at any time without the structure breaking, so it keeps looking. */
    @Override
    public boolean keepSubscribing() {
        return true;
    }

    private BasinReading read() {
        return BasinReading.of(getLevel(), setup, hotCells, coldCells);
    }

    private static long feRatio() {
        return Math.max(1, ConfigHolder.INSTANCE.compat.energy.euToFeRatio);
    }

    private long euLimit() {
        long most = 0;
        for (IRecipeHandler<?> handler : getCapabilitiesFlat(IO.OUT, EURecipeCapability.CAP)) {
            if (handler instanceof IEnergyContainer container) most += container.getOutputVoltage() * container.getOutputAmperage();
        }
        return most;
    }

    private long feLimit() {
        long most = 0;
        for (IRecipeHandler<?> handler : getCapabilitiesFlat(IO.OUT, ForgeEnergyCapability.CAP)) {
            if (handler instanceof ForgeEnergyContainer container) most += container.rate();
        }
        return most;
    }

    /** One second of what the basins make right now, or nothing if they make none. */
    GTRecipe nextRecipe() {
        if (!isFormed() || getLevel() == null) return null;
        long power = read().power;
        if (power <= 0) return null;
        long eu = Math.min(power, euLimit());
        if (eu > 0) return GTRecipeBuilder.ofRaw().duration(CYCLE).EUt(-eu).buildRawRecipe();
        long fe = Math.min(power * feRatio(), feLimit());
        if (fe <= 0) return null;
        return GTRecipeBuilder.ofRaw().duration(CYCLE).perTick(true).output(ForgeEnergyCapability.CAP, fe).perTick(false).buildRawRecipe();
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed() || getLevel() == null || getLevel().isClientSide) return;
        BasinReading now = read();
        now.describe(text);
        if (now.power <= 0) return;
        long eu = euLimit();
        boolean fe = eu <= 0;
        long made = fe ? now.power * feRatio() : now.power, most = fe ? feLimit() : eu;
        String unit = fe ? "FE/t" : "EU/t";
        text.add(Component.translatable("gtextras.basin.makes", String.format("%,d", made), unit).withStyle(ChatFormatting.GREEN));
        if (made > most) text.add(Component.translatable("gtextras.basin.capped", String.format("%,d", most), unit).withStyle(ChatFormatting.YELLOW));
    }
}
