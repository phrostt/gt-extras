package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;

import com.google.common.base.Suppliers;
import com.gtextras.gt.LaserInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Supplier;

@Mixin(value = MultiblockMachineDefinition.class, remap = false)
public abstract class LaserInputMixin {

    @ModifyVariable(method = "setPatternFactory", at = @At("HEAD"), argsOnly = true, remap = false)
    private Supplier<BlockPattern> gtextras$takeLasers(Supplier<BlockPattern> pattern) {
        if (pattern == null) return null;
        MachineDefinition machine = (MachineDefinition) (Object) this;
        return Suppliers.memoize(() -> LaserInput.open(machine.getId(), pattern.get()));
    }
}
