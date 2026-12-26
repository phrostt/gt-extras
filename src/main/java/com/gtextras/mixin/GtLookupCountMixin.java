package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.recipe.lookup.StagingRecipeDB;

import it.unimi.dsi.fastutil.ints.IntBinaryOperator;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Counting an ingredient searched the table three times; adding one to its count takes a single search. */
@Mixin(value = StagingRecipeDB.class, remap = false)
public class GtLookupCountMixin {
    @Redirect(method = {"lambda$inputFrequencies$1", "lambda$inputFrequencies$2"}, at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/objects/Object2IntOpenHashMap;mergeInt(Ljava/lang/Object;ILit/unimi/dsi/fastutil/ints/IntBinaryOperator;)I"), require = 0)
    private static int gtextras$countOnce(Object2IntOpenHashMap<Object> counts, Object ingredient, int one, IntBinaryOperator sum) {
        return counts.addTo(ingredient, one) + one;
    }
}
