package com.gtextras.mixin.elementalcraft;

import net.minecraftforge.registries.RegistryObject;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import sirttas.elementalcraft.block.entity.ECBlockEntityTypes;
import sirttas.elementalcraft.block.shrine.spring.SpringShrineBlockEntity;

/** The Spring Shrine was registered as a Spawning Shrine and never ran. Fixed in ElementalCraft 6.1.1. */
@Mixin(value = SpringShrineBlockEntity.class, remap = false)
public class SpringShrineTypeMixin {
    @Redirect(method = "<init>", at = @At(value = "FIELD", target = "Lsirttas/elementalcraft/block/entity/ECBlockEntityTypes;SPAWNING_SHRINE:Lnet/minecraftforge/registries/RegistryObject;", opcode = Opcodes.GETSTATIC), require = 0)
    private static RegistryObject<?> gtextras$ownType() {
        return ECBlockEntityTypes.SPRING_SHRINE;
    }
}
