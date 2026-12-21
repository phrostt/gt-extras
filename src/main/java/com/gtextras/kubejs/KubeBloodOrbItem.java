package com.gtextras.kubejs;

import com.gtextras.kubejs.BloodOrbItemBuilder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import wayoftime.bloodmagic.common.item.BloodOrb;
import wayoftime.bloodmagic.common.item.ItemBloodOrb;

public class KubeBloodOrbItem
extends ItemBloodOrb {
    private final BloodOrbItemBuilder builder;

    public KubeBloodOrbItem(BloodOrbItemBuilder builder, BloodOrb orb) {
        super(() -> orb);
        this.builder = builder;
    }

    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.addAll(this.builder.tooltip);
    }

    public boolean isFoil(ItemStack stack) {
        return this.builder.glow || super.isFoil(stack);
    }
}

