package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;

import com.gtextras.gt.build.TerminalBuild;

import net.minecraft.world.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The terminal fills a structure from its first layer on, so hatches end up far away from the controller. */
@Mixin(value = BlockPattern.class, remap = false)
public abstract class TerminalBuildMixin {

    @Inject(method = "autoBuild", at = @At("HEAD"), cancellable = true, remap = false)
    private void gtextras$hatchesNearController(Player player, MultiblockState state, CallbackInfo ci) {
        if (TerminalBuild.run((BlockPattern) (Object) this, player, state)) ci.cancel();
    }
}
