package com.gtextras.mixin;

import com.gregtechceu.gtceu.integration.kjs.GregTechKubeJSPlugin;

import com.gtextras.gt.ore.OreRoutes;

import dev.latvian.mods.kubejs.recipe.RecipesEventJS;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Works out the ore recipes when scripts are done with recipes, and before GregTech sorts them for its machines. */
@Mixin(value = GregTechKubeJSPlugin.class, remap = false)
public abstract class OreRoutesMixin {

    @Inject(method = "injectRuntimeRecipes", at = @At(value = "INVOKE", remap = false,
            target = "Lcom/gregtechceu/gtceu/data/recipe/misc/RecyclingRecipes;init(Ljava/util/function/Consumer;)V"), remap = false)
    private void gtextras$oreRoutes(RecipesEventJS event, RecipeManager manager, Map<ResourceLocation, Recipe<?>> recipes, CallbackInfo ci) {
        OreRoutes.fill(recipes);
        com.gtextras.gt.basin.BasinSetup.fill(recipes);
    }
}
