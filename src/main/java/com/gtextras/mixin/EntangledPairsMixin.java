package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import com.gtextras.gt.ae2.EntangledPairs;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fml.ModList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Entangled singularities out of a machine get the frequency that makes them a pair. */
@Mixin(value = NotifiableItemStackHandler.class, remap = false)
public abstract class EntangledPairsMixin {

    @Unique
    private static final boolean gtextras$ae2 = ModList.get().isLoaded("ae2");

    @Shadow(remap = false)
    public static List<Ingredient> handleRecipe(IO io, GTRecipe recipe, List<Ingredient> left, boolean simulate, IO handlerIO, CustomItemStackHandler storage) {
        throw new AssertionError();
    }

    @Inject(method = "handleRecipe", at = @At("HEAD"), cancellable = true, remap = false)
    private static void gtextras$pairUp(IO io, GTRecipe recipe, List<Ingredient> left, boolean simulate, IO handlerIO, CustomItemStackHandler storage,
                                        CallbackInfoReturnable<List<Ingredient>> cir) {
        if (!gtextras$ae2 || !EntangledPairs.concerns(io, handlerIO, left)) return;
        List<Ingredient> singularities = EntangledPairs.take(left);
        if (singularities.isEmpty()) return;
        EntangledPairs.store(singularities, storage, simulate);
        handleRecipe(io, recipe, left, simulate, handlerIO, storage);
        left.addAll(singularities);
        cir.setReturnValue(left.isEmpty() ? null : left);
    }
}
