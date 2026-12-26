package com.gtextras.load;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TagsUpdatedEvent;

/** Remembers that GregTech's fluid to material table came out empty for the fluid tags known right now. */
public final class FluidTagNames {
    private static volatile long emptyFor = -1;

    private FluidTagNames() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> emptyFor = -1);
    }

    public static boolean knownEmpty() {
        return emptyFor >= 0 && emptyFor == count();
    }

    public static void markEmpty() {
        emptyFor = count();
    }

    private static long count() {
        return BuiltInRegistries.FLUID.getTagNames().count();
    }
}
