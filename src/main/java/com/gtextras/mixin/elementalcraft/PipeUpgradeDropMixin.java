package com.gtextras.mixin.elementalcraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import sirttas.elementalcraft.block.pipe.upgrade.PipeUpgrade;

/** Pipe upgrades dropped nothing, their loot tables are in another folder than the one looked in. Fixed in ElementalCraft 6.1.1. */
@Mixin(value = PipeUpgrade.class, remap = false)
public class PipeUpgradeDropMixin {
    @ModifyArg(method = "dropAll", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;<init>(Ljava/lang/String;Ljava/lang/String;)V"), index = 1, require = 0)
    private String gtextras$lootFolder(String path) {
        return path.replace("elementalcraft/pipe_upgrade/", "elementalcraft/pipe_upgrades/");
    }
}
