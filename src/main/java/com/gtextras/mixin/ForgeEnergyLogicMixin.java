package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;

import com.gtextras.gt.energy.ForgeEnergyCapability;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A recipe that waits because its dynamo is full keeps its progress. Starting over would make the energy a second time. */
@Mixin(value = RecipeLogic.class, remap = false)
public abstract class ForgeEnergyLogicMixin {

    @Shadow(remap = false)
    protected GTRecipe lastRecipe;

    @Inject(method = "regressRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtextras$keepProgress(CallbackInfo ci) {
        if (ForgeEnergyCapability.perTick(lastRecipe) > 0) ci.cancel();
    }
}
