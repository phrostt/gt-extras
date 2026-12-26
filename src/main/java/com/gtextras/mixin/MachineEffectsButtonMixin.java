package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;

import com.gtextras.gt.energy.ForgeEnergyCapability;
import com.gtextras.gt.fx.EffectSwitch;

import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Puts the button that turns a machine's effects on and off on its screen, and the Forge Energy it makes. */
@Mixin(value = WorkableElectricMultiblockMachine.class, remap = false)
public abstract class MachineEffectsButtonMixin {

    @Inject(method = "attachConfigurators", at = @At("TAIL"), remap = false)
    private void gtextras$effectsButton(ConfiguratorPanel panel, CallbackInfo ci) {
        EffectSwitch.button((WorkableElectricMultiblockMachine) (Object) this, panel);
    }

    @Inject(method = "addDisplayText", at = @At("TAIL"), remap = false)
    private void gtextras$energyLine(List<Component> lines, CallbackInfo ci) {
        WorkableElectricMultiblockMachine self = (WorkableElectricMultiblockMachine) (Object) this;
        if (!self.isFormed() || !self.getRecipeLogic().isActive()) return;
        long made = ForgeEnergyCapability.perTick(self.getRecipeLogic().getLastRecipe());
        if (made > 0) lines.add(Component.translatable("gtextras.fe.making", String.format("%,d", made)));
    }
}
