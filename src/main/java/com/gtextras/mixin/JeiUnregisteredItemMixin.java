package com.gtextras.mixin;

import com.gtextras.UnregisteredItems;

import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** JEI crashes the game over an item that is not registered. This leaves its slot empty instead. */
@Pseudo
@Mixin(targets = "mezz.jei.library.plugins.vanilla.ingredients.ItemStackHelper", remap = false)
public class JeiUnregisteredItemMixin {
    @Inject(method = "isValidIngredient(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void gtextras$registeredOnly(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && UnregisteredItems.is(stack)) cir.setReturnValue(false);
    }
}
