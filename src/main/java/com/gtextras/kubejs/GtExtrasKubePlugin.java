package com.gtextras.kubejs;

import com.gtextras.gt.fx.MachineEffects;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import net.minecraftforge.fml.ModList;

public class GtExtrasKubePlugin
extends KubeJSPlugin {
    public void init() {
        RegistryInfo.ITEM.addType("blood_orb", BloodOrbItemBuilder.class, BloodOrbItemBuilder::new);
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        if (event.getType().isStartup() && ModList.get().isLoaded("gtceu")) {
            event.add("MachineEffects", MachineEffects.class);
        }
    }
}
