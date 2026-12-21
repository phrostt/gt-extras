package com.gtextras.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

@Mixin(targets = "com.lowdragmc.lowdraglib.jei.ModularUIRecipeCategory$2", remap = false)
public abstract class LdlibSlotRendererMixin {

    private static Field gtextras$slotField;
    private static Method gtextras$textsMethod;

    @Inject(
            method = "getTooltip(Ljava/lang/Object;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private void gtextras$slotTexts(Object ingredient, TooltipFlag flag, CallbackInfoReturnable<List<Component>> cir) {
        try {
            Object self = this;
            if (gtextras$slotField == null) {
                gtextras$slotField = self.getClass().getDeclaredField("val$slot");
                gtextras$slotField.setAccessible(true);
            }
            Object slot = gtextras$slotField.get(self);
            if (slot == null) {
                return;
            }
            if (gtextras$textsMethod == null) {
                gtextras$textsMethod = Class.forName("com.lowdragmc.lowdraglib.gui.ingredient.IRecipeIngredientSlot",
                        true, self.getClass().getClassLoader()).getMethod("getFullTooltipTexts");
            }
            Object result = gtextras$textsMethod.invoke(slot);
            if (result instanceof List<?> list) {
                List<Component> out = new ArrayList<>();
                for (Object o : list) {
                    if (o instanceof Component c) {
                        out.add(c);
                    }
                }
                cir.setReturnValue(out);
            }
        } catch (Throwable ignored) {
        }
    }
}
