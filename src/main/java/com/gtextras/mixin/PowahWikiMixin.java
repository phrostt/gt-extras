package com.gtextras.mixin;

import com.gtextras.load.PowahWikiMaps;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Powah's in-game guide went through every crafting recipe twice for each of its items. One pass finds the same ones. */
@Pseudo
@Mixin(targets = "owmii.powah.lib.client.wiki.Wiki", remap = false)
public class PowahWikiMixin implements PowahWikiMaps {
    @Shadow
    @Final
    private Map<Object, Object> crafting;
    @Shadow
    @Final
    private Map<Object, Object> smelting;

    @Unique
    private static Map<Item, List<CraftingRecipe>> gtextras$byResult = Map.of();

    @Override
    public Map<Object, Object> gtextras$crafting() {
        return crafting;
    }

    @Override
    public Map<Object, Object> gtextras$smelting() {
        return smelting;
    }

    @Inject(method = "lambda$static$4", at = @At("HEAD"), require = 0)
    private static void gtextras$collect(RecipeManager manager, RegistryAccess access, String id, @Coerce Object wiki, CallbackInfo ci) {
        Map<Item, List<CraftingRecipe>> byResult = new HashMap<>();
        for (CraftingRecipe recipe : manager.getAllRecipesFor(RecipeType.CRAFTING)) {
            byResult.computeIfAbsent(recipe.getResultItem(access).getItem(), k -> new ArrayList<>(2)).add(recipe);
        }
        gtextras$byResult = byResult;
    }

    @Inject(method = "lambda$static$4", at = @At("RETURN"), require = 0)
    private static void gtextras$release(RecipeManager manager, RegistryAccess access, String id, @Coerce Object wiki, CallbackInfo ci) {
        gtextras$byResult = Map.of();
    }

    @Inject(method = "lambda$static$3", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gtextras$lookUp(RecipeManager manager, RegistryAccess access, @Coerce Object wiki, Item item, CallbackInfo ci) {
        List<CraftingRecipe> found = gtextras$byResult.getOrDefault(item, List.of());
        ((PowahWikiMaps) wiki).gtextras$crafting().put(item, new ArrayList<>(found));
        ((PowahWikiMaps) wiki).gtextras$smelting().put(item, new ArrayList<>(found));
        ci.cancel();
    }
}
