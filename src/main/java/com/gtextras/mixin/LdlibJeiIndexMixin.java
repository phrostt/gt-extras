package com.gtextras.mixin;

import com.google.common.cache.LoadingCache;
import com.gtextras.load.JeiIndexing;
import com.lowdragmc.lowdraglib.jei.ModularUIRecipeCategory;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells apart recipe pages built for JEI's ingredient index from the ones a player opens, and never keeps the former. */
@Mixin(value = ModularUIRecipeCategory.class, remap = false)
public class LdlibJeiIndexMixin {
    private static final String SET_RECIPE = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Ljava/lang/Object;Lmezz/jei/api/recipe/IFocusGroup;)V";

    @Shadow
    @Final
    private LoadingCache<Object, ?> modularWrapperCache;

    @Inject(method = SET_RECIPE, at = @At("HEAD"), require = 0)
    private void gtextras$begin(IRecipeLayoutBuilder builder, Object recipe, IFocusGroup focuses, CallbackInfo ci) {
        JeiIndexing.begin(builder);
    }

    @Inject(method = SET_RECIPE, at = @At("RETURN"), require = 0)
    private void gtextras$end(IRecipeLayoutBuilder builder, Object recipe, IFocusGroup focuses, CallbackInfo ci) {
        if (JeiIndexing.active()) modularWrapperCache.invalidate(recipe);
        JeiIndexing.end();
    }
}
