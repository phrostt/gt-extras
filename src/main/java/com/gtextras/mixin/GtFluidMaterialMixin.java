package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.ItemMaterialData;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gtextras.load.FluidTagNames;

import net.minecraft.world.level.material.Fluid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * GregTech fills its fluid to material table from the fluid tags. While recipes are generated there are no tags yet, the
 * table stays empty, and GregTech goes through every material again for every single lookup. The answer is the same
 * until the tags change, so it is worked out once.
 */
@Mixin(value = ChemicalHelper.class, remap = false)
public class GtFluidMaterialMixin {
    private static final String LOOKUP = "getMaterial(Lnet/minecraft/world/level/material/Fluid;)Lcom/gregtechceu/gtceu/api/data/chemical/material/Material;";

    @Inject(method = LOOKUP, at = @At("HEAD"), cancellable = true, require = 0)
    private static void gtextras$skipKnownEmpty(Fluid fluid, CallbackInfoReturnable<Material> cir) {
        if (ItemMaterialData.FLUID_MATERIAL.isEmpty() && FluidTagNames.knownEmpty()) cir.setReturnValue(GTMaterials.NULL);
    }

    @Inject(method = LOOKUP, at = @At("RETURN"), require = 0)
    private static void gtextras$rememberEmpty(Fluid fluid, CallbackInfoReturnable<Material> cir) {
        if (ItemMaterialData.FLUID_MATERIAL.isEmpty()) FluidTagNames.markEmpty();
    }
}
