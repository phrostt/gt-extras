package com.gtextras.kubejs;

import com.gtextras.GTExtras;
import com.gtextras.kubejs.KubeBloodOrbItem;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import wayoftime.bloodmagic.common.item.BloodOrb;

public class BloodOrbItemBuilder
extends ItemBuilder {
    public transient int orbTier = 6;
    public transient int orbCapacity = 30000000;
    public transient int orbFillRate = 100;

    public BloodOrbItemBuilder(ResourceLocation id) {
        super(id);
        this.unstackable();
    }

    public BloodOrbItemBuilder tier(int tier) {
        if (tier < 1) {
            throw new IllegalArgumentException("blood_orb tier must be 1 or higher, got " + tier);
        }
        this.orbTier = tier;
        return this;
    }

    public BloodOrbItemBuilder capacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("blood_orb capacity must be above 0, got " + capacity);
        }
        this.orbCapacity = capacity;
        return this;
    }

    public BloodOrbItemBuilder fillRate(int fillRate) {
        if (fillRate < 1) {
            throw new IllegalArgumentException("blood_orb fillRate must be above 0, got " + fillRate);
        }
        this.orbFillRate = fillRate;
        return this;
    }

    public Item createObject() {
        BloodOrb orb = new BloodOrb(this.id, this.orbTier, this.orbCapacity, this.orbFillRate);
        GTExtras.LOGGER.info("[{}] blood_orb {} tier {} capacity {} fillRate {}", new Object[]{"gtextras", this.id, this.orbTier, this.orbCapacity, this.orbFillRate});
        return new KubeBloodOrbItem(this, orb);
    }
}

