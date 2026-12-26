package com.gtextras.gt.fx;

import com.gtextras.CoilConfig;
import com.gregtechceu.gtceu.api.gui.fancy.ConfiguratorPanel;
import com.gregtechceu.gtceu.api.gui.fancy.IFancyConfiguratorButton;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.MachineTrait;

import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.network.chat.Component;

import java.util.List;

/** Remembers whether the effects of one multiblock are turned off, and gives its screen the button for it. */
public final class EffectSwitch extends MachineTrait {

    public static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(EffectSwitch.class);
    private static final ResourceTexture ICON = new ResourceTexture("gtextras:textures/gui/effects_toggle.png");

    @Persisted
    @DescSynced
    private boolean gtextrasEffectsOff;

    public EffectSwitch(MetaMachine machine) {
        super(machine);
        IMachineBlockEntity holder = machine.holder;
        if (holder.getRootStorage() != null) holder.getRootStorage().attach(getSyncStorage());
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    private static EffectSwitch of(MetaMachine machine) {
        for (MachineTrait trait : machine.getTraits()) if (trait instanceof EffectSwitch found) return found;
        return null;
    }

    /** Whether the effects of this machine are drawn, and so make their own sounds. Client side only. */
    public static boolean sounds(MultiblockControllerMachine machine) {
        return CoilConfig.get().machineEffects && !off(machine) && MachineEffects.strikes(machine.getDefinition().getId());
    }

    static boolean off(MultiblockControllerMachine machine) {
        EffectSwitch found = of(machine);
        return found != null && found.gtextrasEffectsOff;
    }

    private void set(boolean on) {
        if (machine.isRemote()) return;
        gtextrasEffectsOff = !on;
        machine.markDirty();
    }

    public static void button(MetaMachine machine, ConfiguratorPanel panel) {
        EffectSwitch found = of(machine);
        if (found == null || MachineEffects.get(machine.getDefinition().getId()) == null) return;
        panel.attachConfigurators(new IFancyConfiguratorButton.Toggle(ICON.getSubTexture(0, 0, 1, 0.5), ICON.getSubTexture(0, 0.5, 1, 0.5),
                () -> !found.gtextrasEffectsOff, (click, on) -> found.set(on))
                .setTooltipsSupplier(on -> List.of(Component.translatable(on ? "gtextras.effects.button_on" : "gtextras.effects.button_off"))));
    }
}
