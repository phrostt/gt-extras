package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import com.gtextras.gt.fx.EffectField;
import com.gtextras.gt.fx.EffectSwitch;

import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells the effect renderer which multiblocks are around, so it never has to search the world for them. */
@Mixin(value = MultiblockControllerMachine.class, remap = false)
public abstract class MachineEffectsMixin {

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void gtextras$switch(IMachineBlockEntity holder, CallbackInfo ci) {
        new EffectSwitch((MultiblockControllerMachine) (Object) this);
    }

    @Inject(method = "onLoad", at = @At("TAIL"), remap = false)
    private void gtextras$loaded(CallbackInfo ci) {
        MultiblockControllerMachine self = (MultiblockControllerMachine) (Object) this;
        Level level = self.getLevel();
        if (level != null && level.isClientSide) EffectField.add(level, self);
    }

    @Inject(method = "onUnload", at = @At("TAIL"), remap = false)
    private void gtextras$unloaded(CallbackInfo ci) {
        MultiblockControllerMachine self = (MultiblockControllerMachine) (Object) this;
        Level level = self.getLevel();
        if (level != null && level.isClientSide) EffectField.remove(level, self);
    }
}
