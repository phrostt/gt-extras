package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.lookup.RecipeManagerHandler;
import com.gtextras.load.RecipesByType;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;
import java.util.Map;

/** For every machine type GregTech went through every recipe in the pack to find that machine's. */
@Mixin(value = RecipeManagerHandler.class, remap = false)
public class GtLookupFillMixin {
    @ModifyVariable(method = "addRecipesToLookup", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static Map<ResourceLocation, Recipe<?>> gtextras$ownRecipes(Map<ResourceLocation, Recipe<?>> recipes, Map<ResourceLocation, Recipe<?>> same, GTRecipeType type) {
        return RecipesByType.of(recipes, type);
    }

    @ModifyVariable(method = "addProxyRecipesToLookup", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private static Map<ResourceLocation, Recipe<?>> gtextras$proxiedRecipes(Map<ResourceLocation, Recipe<?>> recipes, Map<ResourceLocation, Recipe<?>> same, GTRecipeType type, RecipeType<?> proxied, List<?> found) {
        return RecipesByType.of(recipes, proxied);
    }
}
