package com.gtextras.mixin;

import com.gregtechceu.gtceu.integration.kjs.GregTechKubeJSPlugin;
import com.gtextras.load.ModOreRecipes;
import com.gtextras.load.RecipesByType;

import dev.latvian.mods.kubejs.recipe.RecipesEventJS;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** The recipe map only stays the same while GregTech fills its lookups, so grouped recipes are kept no longer than that. */
@Mixin(value = GregTechKubeJSPlugin.class, remap = false)
public class GtLookupScopeMixin {
    @Inject(method = "injectRuntimeRecipes", at = @At("HEAD"), require = 0)
    private void gtextras$open(CallbackInfo ci) {
        RecipesByType.open();
    }

    @Inject(method = "injectRuntimeRecipes", at = @At(value = "INVOKE", target = "Lcom/gregtechceu/gtceu/api/data/chemical/material/ItemMaterialData;resolveItemMaterialInfos(Ljava/util/function/Consumer;)V", shift = At.Shift.AFTER), require = 0)
    private void gtextras$modOres(RecipesEventJS event, RecipeManager manager, Map<ResourceLocation, Recipe<?>> recipes, CallbackInfo ci) {
        ModOreRecipes.add(recipes);
    }

    @Inject(method = "injectRuntimeRecipes", at = @At("RETURN"), require = 0)
    private void gtextras$close(CallbackInfo ci) {
        RecipesByType.close();
    }
}
