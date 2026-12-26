package com.gtextras.gt.steam;

import com.gtextras.gt.fx.EffectSwitch;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.common.machine.multiblock.steam.SteamParallelMultiblockMachine;

import com.gtextras.CoilConfig;

import net.minecraft.network.chat.Component;

/** Runs the recipes of an ordinary machine on steam, eight at a time. It uses as much steam as GregTech's Steam Grinder. */
public class SteamMultiMachine extends SteamParallelMultiblockMachine {

    public static final int PARALLELS = 8;
    /** The most EU/t a recipe may need, and the most the machine uses in all. */
    public static final int LIMIT = 32;
    private static final double SHARE = 0.8888;

    public SteamMultiMachine(IMachineBlockEntity holder) {
        super(holder, PARALLELS);
    }

    /** A machine whose hammer rings on its anvil does not need the humming of its recipes on top. */
    @Override
    public boolean shouldWorkingPlaySound() {
        return super.shouldWorkingPlaySound() && !(isRemote() && EffectSwitch.sounds(this));
    }

    /** How many times as fast as an LV machine each recipe runs. */
    public static double speed() {
        double speed = CoilConfig.get().steamMultiSpeed;
        return speed > 0 ? speed : 1;
    }

    public static ModifierFunction modify(MetaMachine machine, GTRecipe recipe) {
        if (!(machine instanceof SteamMultiMachine)) return RecipeModifier.nullWrongType(SteamMultiMachine.class, machine);
        long power = recipe.getInputEUt().getTotalEU();
        if (power > LIMIT) return ModifierFunction.cancel(Component.translatable("gtextras.steam.too_much", power));
        int count = ParallelLogic.getParallelAmount(machine, recipe, PARALLELS);
        return ModifierFunction.builder()
                .inputModifier(ContentModifier.multiplier(count))
                .outputModifier(ContentModifier.multiplier(count))
                .durationMultiplier(1 / speed())
                .eutMultiplier(power <= 0 ? 1 : Math.min(SHARE * count, LIMIT / (double) power))
                .parallels(count)
                .build();
    }
}
