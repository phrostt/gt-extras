package com.gtextras.mixin;

import com.gtextras.CoilConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Leaves out JEI's Grindstone tab, which tries every enchantment level on every item each time a world loads. */
@Pseudo
@Mixin(targets = "mezz.jei.library.plugins.vanilla.grindstone.GrindstoneRecipeMaker", remap = false)
public class JeiGrindstoneMixin {
    @Inject(method = "getGrindstoneRecipes(Lmezz/jei/api/runtime/IIngredientManager;Lmezz/jei/common/platform/IPlatformRecipeHelper;)Ljava/util/List;", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gtextras$none(CallbackInfoReturnable<List<?>> cir) {
        if (CoilConfig.get().hideGrindstoneTab) cir.setReturnValue(List.of());
    }
}
