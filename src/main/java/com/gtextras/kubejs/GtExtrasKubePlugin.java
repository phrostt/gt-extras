package com.gtextras.kubejs;

import com.gtextras.kubejs.BloodOrbItemBuilder;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.RegistryInfo;

public class GtExtrasKubePlugin
extends KubeJSPlugin {
    public void init() {
        RegistryInfo.ITEM.addType("blood_orb", BloodOrbItemBuilder.class, BloodOrbItemBuilder::new);
    }
}

