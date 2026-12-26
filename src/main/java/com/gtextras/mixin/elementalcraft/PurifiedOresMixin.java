package com.gtextras.mixin.elementalcraft;

import com.gtextras.GTExtras;
import com.gtextras.gt.trait.HatchConfig;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

/** Leaves out ElementalCraft's purified ores: one item per ore of the pack, recipes for each, and seconds of loading. */
@Pseudo
@Mixin(targets = "sirttas.elementalcraft.pureore.PureOreManager", remap = false)
public class PurifiedOresMixin {
    @Shadow
    @Final
    private Map<?, ?> pureOres;

    @Inject(method = "reload", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$none(CallbackInfo ci) {
        if (!HatchConfig.removePurifiedOres()) return;
        pureOres.clear();
        GTExtras.LOGGER.info("ElementalCraft's purified ores are turned off (removePurifiedOres in gtextras-hatches.toml)");
        ci.cancel();
    }
}
