package com.gtextras.api;

import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.registry.registrate.MultiblockMachineBuilder;

import com.gtextras.gt.ExtrasAbilities;
import com.gtextras.gt.ExtrasCapabilities;
import com.gtextras.gt.LaserInput;
import com.gtextras.gt.bridge.BridgeAbilities;
import com.gtextras.gt.bridge.BridgeCapability;
import com.gtextras.gt.bridge.BridgeModifiers;
import com.gtextras.gt.energy.ForgeEnergyCapability;
import com.gtextras.gt.energy.ForgeEnergyContainer;
import com.gtextras.gt.basin.BasinGeneratorMachine;
import com.gtextras.gt.basin.BasinSetup;
import com.gtextras.gt.ore.OreRoutes;
import com.gtextras.gt.rotation.MinRpmCondition;
import com.gtextras.gt.rotation.OutputRpmCondition;

public final class GTX {

    public static final RecipeCapability<Integer> MANA = ExtrasCapabilities.MANA;
    public static final RecipeCapability<Integer> SOURCE = ExtrasCapabilities.SOURCE;
    public static final RecipeCapability<Integer> BLOOD = ExtrasCapabilities.BLOOD;

    public static final RecipeCapability<Integer> WILL_RAW = ExtrasCapabilities.WILL[0];
    public static final RecipeCapability<Integer> WILL_CORROSIVE = ExtrasCapabilities.WILL[1];
    public static final RecipeCapability<Integer> WILL_DESTRUCTIVE = ExtrasCapabilities.WILL[2];
    public static final RecipeCapability<Integer> WILL_VENGEFUL = ExtrasCapabilities.WILL[3];
    public static final RecipeCapability<Integer> WILL_STEADFAST = ExtrasCapabilities.WILL[4];

    public static final RecipeCapability<Long> FE = ForgeEnergyCapability.CAP;

    public static final RecipeCapability<String> BRIDGE = BridgeCapability.CAP;

    public static final PartAbility WILL_INPUT = ExtrasAbilities.WILL_INPUT;
    public static final PartAbility WILL_OUTPUT = ExtrasAbilities.WILL_OUTPUT;
    public static final PartAbility ORB_HOLDER = ExtrasAbilities.ORB_HOLDER;

    public static final PartAbility FE_OUTPUT = ExtrasAbilities.FE_OUTPUT;

    public static final PartAbility MANA_INPUT = ExtrasAbilities.MANA_INPUT;
    public static final PartAbility MANA_OUTPUT = ExtrasAbilities.MANA_OUTPUT;
    public static final PartAbility SOURCE_INPUT = ExtrasAbilities.SOURCE_INPUT;
    public static final PartAbility SOURCE_OUTPUT = ExtrasAbilities.SOURCE_OUTPUT;
    public static final PartAbility BLOOD_INPUT = ExtrasAbilities.BLOOD_INPUT;
    public static final PartAbility BLOOD_OUTPUT = ExtrasAbilities.BLOOD_OUTPUT;

    private GTX() {}

    /** The Forge Energy a tick that a 1A dynamo of this tier gives out: 128 for LV, 512 for MV and so on. */
    public static long maxFE(int tier) {
        return ForgeEnergyContainer.rateFor(tier);
    }

    public static PartAbility bridgeInput(String bridge) {
        return BridgeAbilities.input(bridge);
    }

    public static PartAbility bridgeOutput(String bridge) {
        return BridgeAbilities.output(bridge);
    }

    public static RecipeModifier bridgeYield(String bridge, String data, double maxBonus) {
        return BridgeModifiers.yield(bridge, data, maxBonus);
    }

    public static RecipeModifier bridgeSpeed(String bridge, String data, double maxBonus) {
        return BridgeModifiers.speed(bridge, data, maxBonus);
    }

    /**
     * Gives a recipe type recipes that take an ore through several machines at once. They are made from the recipes those
     * machines already have, every time recipes load.
     */
    public static OreRoutes oreRoutes(String recipeType) {
        return OreRoutes.create(recipeType);
    }

    /**
     * What a basin generator runs on: hot blocks, cold blocks and the linings that hold them. The name is the one of the
     * machine and of its recipe type, which shows the pairs in the recipe viewer.
     */
    public static BasinSetup basins(String recipeType) {
        return BasinSetup.create(recipeType);
    }

    /** Turns a multiblock into a generator that runs on the difference between two basins. */
    public static MultiblockMachineBuilder<?, ?> basinGenerator(MultiblockMachineBuilder<?, ?> builder, BasinSetup setup) {
        builder.machine(holder -> new BasinGeneratorMachine(holder, setup));
        builder.generator(true);
        builder.noRecipeModifier();
        builder.regressWhenWaiting(false);
        return builder;
    }

    /** Lets these multiblocks take laser target hatches wherever they take energy hatches, GregTech's own as well. */
    public static void laserInput(String... machines) {
        LaserInput.allow(machines);
    }

    public static RecipeCondition<?> minRpm(int rpm) {
        return new MinRpmCondition(rpm);
    }

    public static RecipeCondition<?> outputRpm(int rpm) {
        return new OutputRpmCondition(rpm);
    }

    public static RecipeCondition<?> damageItem(String item, int amount) {
        return new com.gtextras.gt.durability.DamageItemCondition(item, amount);
    }

    public static RecipeCondition<?> damageItemLabel(String item) {
        return new com.gtextras.gt.durability.DamageItemCondition(item, 1, true);
    }
}
