package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.machine.WorkableTieredMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same as {@link MultiblockRecipeModeMixin} for single block machines. */
@Mixin(value = WorkableTieredMachine.class, remap = false)
public abstract class RecipeModeMixin {

    @Shadow
    @Final
    public GTRecipeType[] recipeTypes;

    @Shadow
    public int activeRecipeType;

    @Inject(method = { "getRecipeType", "getActiveRecipeType" }, at = @At("HEAD"), require = 0)
    private void gtextras$existingMode(CallbackInfoReturnable<?> cir) {
        if (activeRecipeType >= recipeTypes.length) activeRecipeType = 0;
    }
}
