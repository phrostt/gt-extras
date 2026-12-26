package com.gtextras.mixin.elementalcraft;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import sirttas.elementalcraft.renderer.ECRendererHelper;

/** Drawing covers and ghosts reset the world's own randomness every frame, which broke particles nearby. Fixed in ElementalCraft 6.1.3. */
@Mixin(value = ECRendererHelper.class, remap = false)
public class RenderRandomMixin {
    @Redirect(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/Level;f_46441_:Lnet/minecraft/util/RandomSource;", opcode = Opcodes.GETFIELD), require = 0)
    private static RandomSource gtextras$ownRandom(Level level) {
        return RandomSource.create();
    }
}
