package com.gtextras.gt.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.level.ExplosionEvent;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Every platform, per level: the server keeps explosions off the powered ones, the client draws their beams. */
public final class MeteorField {

    private static final Map<Level, Set<MeteorPlatformMachine>> ACTIVE = Collections.synchronizedMap(new WeakHashMap<>());

    private MeteorField() {}

    public static void add(Level level, MeteorPlatformMachine machine) {
        if (level == null) return;
        ACTIVE.computeIfAbsent(level, l -> Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>()))
                .add(machine);
    }

    public static void remove(Level level, MeteorPlatformMachine machine) {
        Set<MeteorPlatformMachine> set = level == null ? null : ACTIVE.get(level);
        if (set != null) set.remove(machine);
    }

    public static Set<MeteorPlatformMachine> in(Level level) {
        return ACTIVE.getOrDefault(level, Set.of());
    }

    public static void onExplosion(ExplosionEvent.Detonate event) {
        Set<MeteorPlatformMachine> platforms = in(event.getLevel());
        if (platforms.isEmpty()) return;
        for (MeteorPlatformMachine platform : platforms) {
            if (!platform.isShielded()) continue;
            event.getAffectedBlocks().removeIf((BlockPos pos) -> platform.isPartOfPlatform(pos));
        }
    }
}
