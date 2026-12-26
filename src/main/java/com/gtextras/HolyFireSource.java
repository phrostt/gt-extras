package com.gtextras;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/** Magic damage of ElementalCraft's Kirin jewel. The id starts the way that keeps jewels from setting off each other. */
public final class HolyFireSource extends DamageSource {
    public HolyFireSource(Entity source) {
        super(source.damageSources().magic().typeHolder(), source);
    }

    @Override
    public String getMsgId() {
        return "elementalcraft.jewel.kirin";
    }
}
