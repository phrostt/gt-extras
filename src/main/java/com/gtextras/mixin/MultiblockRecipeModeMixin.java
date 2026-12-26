package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.machine.multiblock.WorkableMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A machine saves which of its modes is selected as a number. When an update takes a mode away, a machine in an old world
 * can still point at it, and GregTech crashes the world as soon as it looks it up. It goes back to its first mode instead.
 */
@Mixin(value = WorkableMultiblockMachine.class, remap = false)
public abstract class MultiblockRecipeModeMixin {

    @Shadow
    @Final
    private GTRecipeType[] recipeTypes;

    @Shadow
    private int activeRecipeType;

    @Inject(method = { "getRecipeType", "getActiveRecipeType" }, at = @At("HEAD"), require = 0)
    private void gtextras$existingMode(CallbackInfoReturnable<?> cir) {
        if (activeRecipeType >= recipeTypes.length) activeRecipeType = 0;
    }
}
