package com.gtextras.mixin;

import dev.latvian.mods.kubejs.recipe.filter.TypeFilter;

import net.minecraft.resources.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = TypeFilter.class, remap = false)
public interface KubeTypeFilterAccessor {
    @Accessor("type")
    ResourceLocation gtextras$type();
}
