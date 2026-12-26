package com.gtextras.mixin;

import com.gtextras.load.LoadTimes;

import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipesEventJS;
import dev.latvian.mods.kubejs.recipe.filter.AndFilter;
import dev.latvian.mods.kubejs.recipe.filter.RecipeFilter;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * A script that asks for the recipes of one type made KubeJS walk through every recipe of the pack. With the recipes
 * grouped by type once, only that type's are walked, in the same order.
 */
@Mixin(value = RecipesEventJS.class, remap = false)
public class KubeRecipeTypeIndexMixin {
    @Shadow
    @Final
    public Map<ResourceLocation, RecipeJS> originalRecipes;

    @Unique
    private Map<ResourceLocation, List<RecipeJS>> gtextras$byType;
    @Unique
    private int gtextras$indexed;

    @Inject(method = "recipeStream", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$streamOfType(RecipeFilter filter, CallbackInfoReturnable<Stream<RecipeJS>> cir) {
        ResourceLocation type = gtextras$typeOf(filter);
        if (type == null) return;
        if (gtextras$byType == null || gtextras$indexed != originalRecipes.size()) {
            Map<ResourceLocation, List<RecipeJS>> index = new HashMap<>();
            for (RecipeJS recipe : originalRecipes.values()) {
                if (recipe != null) index.computeIfAbsent(recipe.kjs$getType(), k -> new ArrayList<>()).add(recipe);
            }
            gtextras$byType = index;
            gtextras$indexed = originalRecipes.size();
        }
        cir.setReturnValue(gtextras$byType.getOrDefault(type, List.of()).stream()
                .filter(recipe -> !recipe.removed && filter.test(recipe)));
    }

    @Unique
    private static ResourceLocation gtextras$typeOf(RecipeFilter filter) {
        if (filter instanceof KubeTypeFilterAccessor byType) return byType.gtextras$type();
        if (filter instanceof AndFilter and) {
            for (Object part : and.list) {
                if (part instanceof KubeTypeFilterAccessor byType) return byType.gtextras$type();
            }
        }
        return null;
    }

    @Inject(method = "post", at = @At("RETURN"), require = 0)
    private void gtextras$logScriptTimes(CallbackInfo ci) {
        gtextras$byType = null;
        LoadTimes.log();
    }
}
