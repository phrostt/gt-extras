package com.gtextras.gt.fx;

import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;

import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

/** The multiblock controllers the client has loaded. */
public final class EffectField {

    private static final Map<Level, Set<MultiblockControllerMachine>> LOADED =
            Collections.synchronizedMap(new WeakHashMap<>());

    private EffectField() {}

    public static void add(Level level, MultiblockControllerMachine machine) {
        LOADED.computeIfAbsent(level, l -> Collections.newSetFromMap(new ConcurrentHashMap<>())).add(machine);
    }

    public static void remove(Level level, MultiblockControllerMachine machine) {
        Set<MultiblockControllerMachine> set = LOADED.get(level);
        if (set != null) set.remove(machine);
    }

    public static void clear(Level level) {
        LOADED.remove(level);
    }

    public static Set<MultiblockControllerMachine> in(Level level) {
        return LOADED.getOrDefault(level, Set.of());
    }
}
