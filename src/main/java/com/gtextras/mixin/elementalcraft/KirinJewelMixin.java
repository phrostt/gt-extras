package com.gtextras.mixin.elementalcraft;

import com.gtextras.HolyFireSource;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sirttas.elementalcraft.jewel.attack.KirinJewel;

/** The Kirin jewel hit with no damage source at all, which crashed. Fixed in ElementalCraft 6.1.1. */
@Mixin(value = KirinJewel.class, remap = false)
public class KirinJewelMixin {
    @Inject(method = "holyFire", at = @At("HEAD"), cancellable = true, require = 0)
    private static void gtextras$holyFire(Entity source, CallbackInfoReturnable<DamageSource> cir) {
        cir.setReturnValue(new HolyFireSource(source));
    }
}
