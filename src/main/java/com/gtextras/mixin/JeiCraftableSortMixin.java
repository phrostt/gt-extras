package com.gtextras.mixin;

import com.gtextras.JeiCraftableSort;

import net.minecraft.world.inventory.AbstractContainerMenu;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Sorting craftable recipes first builds all of them, which freezes the game for a minute on all crafting recipes. */
@Pseudo
@Mixin(targets = "mezz.jei.gui.recipes.layouts.LazyRecipeLayoutList", remap = false)
public class JeiCraftableSortMixin {
    @Inject(method = "isMatchingCraftable(Lnet/minecraft/world/inventory/AbstractContainerMenu;)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$shortListsOnly(AbstractContainerMenu container, CallbackInfoReturnable<Boolean> cir) {
        if (JeiCraftableSort.tooLong(this)) cir.setReturnValue(false);
    }
}
