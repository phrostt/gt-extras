package com.gtextras.mixin;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * MEGA Cells finds its bulk compression chains by comparing every compressing recipe with every decompressing one. The
 * recipes are looked up by item instead; its own checks, order and results are kept.
 */
@Pseudo
@Mixin(targets = "gripe._90.megacells.misc.CompressionService", remap = false)
public abstract class MegaCompressionMixin {
    @Unique
    private final Map<List<?>, Map<Item, List<CraftingRecipe>>> gtextras$byOutput = new IdentityHashMap<>();
    @Unique
    private final Map<List<?>, Map<Item, List<CraftingRecipe>>> gtextras$firstByInput = new IdentityHashMap<>();

    @Shadow
    private boolean overrideRecipe(CraftingRecipe recipe, RegistryAccess access) {
        throw new AssertionError();
    }

    @Inject(method = "loadRecipes", at = {@At("HEAD"), @At("RETURN")}, require = 0)
    private void gtextras$forget(RecipeManager manager, RegistryAccess access, CallbackInfo ci) {
        gtextras$byOutput.clear();
        gtextras$firstByInput.clear();
    }

    @Inject(method = "isIrreversible", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$lookUpCounterpart(CraftingRecipe recipe, List<CraftingRecipe> candidates, RegistryAccess access, CallbackInfoReturnable<Boolean> cir) {
        if (overrideRecipe(recipe, access)) {
            cir.setReturnValue(false);
            return;
        }
        Map<Item, List<CraftingRecipe>> byOutput = gtextras$byOutput.get(candidates);
        if (byOutput == null) {
            byOutput = new HashMap<>();
            for (CraftingRecipe candidate : candidates) {
                byOutput.computeIfAbsent(candidate.getResultItem(access).getItem(), k -> new ArrayList<>(2)).add(candidate);
            }
            gtextras$byOutput.put(candidates, byOutput);
        }
        Item output = recipe.getResultItem(access).getItem();
        for (ItemStack input : recipe.getIngredients().get(0).getItems()) {
            for (CraftingRecipe candidate : byOutput.getOrDefault(input.getItem(), List.of())) {
                for (ItemStack back : candidate.getIngredients().get(0).getItems()) {
                    if (back.is(output)) {
                        cir.setReturnValue(false);
                        return;
                    }
                }
            }
        }
        cir.setReturnValue(true);
    }

    @ModifyVariable(method = "getNextVariant", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private List<CraftingRecipe> gtextras$onlyFirstMatch(List<CraftingRecipe> recipes, Item item, List<CraftingRecipe> same, boolean compressed, RegistryAccess access) {
        Map<Item, List<CraftingRecipe>> first = gtextras$firstByInput.get(recipes);
        if (first == null) {
            first = new HashMap<>();
            for (CraftingRecipe recipe : recipes) {
                for (ItemStack input : recipe.getIngredients().get(0).getItems()) {
                    first.putIfAbsent(input.getItem(), List.of(recipe));
                }
            }
            gtextras$firstByInput.put(recipes, first);
        }
        return first.getOrDefault(item, List.of());
    }
}
