package com.gtextras.mixin;

import com.gregtechceu.gtceu.integration.kjs.recipe.GTRecipeSchema;

import com.gtextras.gt.energy.ForgeEnergyCapability;

import org.spongepowered.asm.mixin.Mixin;

/** Lets KubeJS recipes make Forge Energy. */
@Mixin(value = GTRecipeSchema.GTRecipeJS.class, remap = false)
public abstract class ForgeEnergyRecipeJsMixin {

    /** Makes this much Forge Energy every tick, for as long as the recipe runs. */
    public GTRecipeSchema.GTRecipeJS outputFE(long perTick) {
        return gtextras$energy(perTick, true);
    }

    /** Makes this much Forge Energy once, when the recipe finishes. */
    public GTRecipeSchema.GTRecipeJS outputTotalFE(long amount) {
        return gtextras$energy(amount, false);
    }

    private GTRecipeSchema.GTRecipeJS gtextras$energy(long amount, boolean everyTick) {
        GTRecipeSchema.GTRecipeJS self = (GTRecipeSchema.GTRecipeJS) (Object) this;
        if (amount <= 0) throw new IllegalArgumentException("Forge Energy has to be more than 0, id: " + self.id);
        boolean before = self.perTick;
        self.perTick = everyTick;
        self.output(ForgeEnergyCapability.CAP, amount);
        self.perTick = before;
        return self;
    }
}
