package com.gtextras.mixin;

import com.gregtechceu.gtceu.integration.xei.widgets.GTRecipeWidget;
import com.gtextras.load.JeiIndexing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Text lines and buttons hold no ingredients, so pages built for JEI's index go without them. */
@Mixin(value = GTRecipeWidget.class, remap = false)
public class GtIndexedPageMixin {
    @Inject(method = {"initializeRecipeTextWidget", "addButtons"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$ingredientsOnly(CallbackInfo ci) {
        if (JeiIndexing.active()) ci.cancel();
    }
}
