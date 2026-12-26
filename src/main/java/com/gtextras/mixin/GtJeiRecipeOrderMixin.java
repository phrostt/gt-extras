package com.gtextras.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(targets = "com.gregtechceu.gtceu.integration.jei.recipe.GTRecipeJEICategory", remap = false)
public class GtJeiRecipeOrderMixin {

    @ModifyArg(
            method = "registerRecipes",
            at = @At(
                    value = "INVOKE",
                    target = "Lmezz/jei/api/registration/IRecipeRegistration;addRecipes(Lmezz/jei/api/recipe/RecipeType;Ljava/util/List;)V"
            ),
            index = 1,
            remap = false,
            require = 0
    )
    private static List<?> gtextras$sortByEnergy(List<?> recipes) {
        return com.gtextras.JeiRecipeOrder.sort(recipes);
    }
}
