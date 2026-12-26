package com.gtextras.gt.trait;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.HashMap;
import java.util.Map;

public final class HatchConfig {

    public static final int MIN_TIER = GTValues.LV;
    public static final int MAX_TIER = GTValues.UV;
    private static final String[] RESOURCES = { "mana", "source", "blood", "will", "orb" };

    private static final Map<String, ForgeConfigSpec.IntValue> STORAGE = new HashMap<>();
    private static final Map<String, ForgeConfigSpec.IntValue> RATE = new HashMap<>();
    private static final Map<String, ForgeConfigSpec.IntValue> COST = new HashMap<>();
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue PARTICLES;
    private static final ForgeConfigSpec.BooleanValue REMOVE_PURIFIED_ORES;
    private static final int BEAM_MIN = GTValues.HV, BEAM_MAX = GTValues.UHV;
    private static final int[] DEFAULT_BEAM_TICKS = { 80, 60, 40, 30, 20, 15, 10 };
    private static final Map<Integer, ForgeConfigSpec.IntValue> BEAM_TICKS = new HashMap<>();

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Per tier hatch sizes. storage is the internal buffer. rate is the most the hatch moves per tick (an older world config file keeps old values, delete it to pick up new defaults) with neighbouring pools, jars and tanks.");
        PARTICLES = builder.comment("Spawn Ars Nouveau style orbs when a mana or source hatch moves resources to or from a neighbouring block.")
                .define("transferParticles", true);
        for (String resource : RESOURCES) {
            builder.push(resource);
            for (int tier = MIN_TIER; tier <= MAX_TIER; tier++) {
                builder.push(GTValues.VN[tier].toLowerCase());
                STORAGE.put(key(resource, tier), builder.defineInRange("storage", defaultStorage(resource, tier), 1,
                        Integer.MAX_VALUE));
                RATE.put(key(resource, tier), builder.defineInRange("rate", defaultRate(resource, tier), 1,
                        Integer.MAX_VALUE / 20));
                COST.put(key(resource, tier), builder.comment("EU drawn each time the hatch moves something on its own. 0 means free. Paid from the energy hatches of the multiblock the hatch is part of. With no formed multiblock or no energy there, nothing moves.")
                        .defineInRange("euPerOperation", 0, 0, Integer.MAX_VALUE));
                builder.pop();
            }
            builder.pop();
        }
        builder.comment("Ticks one beam of the Meteor Platform needs for one block, per energy tier. 20 ticks are a second. Tiers above UHV use the UHV value.")
                .push("meteorBeamTicks");
        for (int tier = BEAM_MIN; tier <= BEAM_MAX; tier++) {
            BEAM_TICKS.put(tier, builder.defineInRange(GTValues.VN[tier].toLowerCase(), defaultBeamTicks(tier), 1, 72000));
        }
        builder.pop();
        REMOVE_PURIFIED_ORES = builder.comment("Leave out ElementalCraft's purified ores and their recipes. They add an item for every ore in the pack and seconds of loading. Takes effect on the next world load or /reload.")
                .define("removePurifiedOres", true);
        SPEC = builder.build();
    }

    private HatchConfig() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC, "gtextras-hatches.toml");
    }

    public static boolean removePurifiedOres() {
        return SPEC.isLoaded() ? REMOVE_PURIFIED_ORES.get() : REMOVE_PURIFIED_ORES.getDefault();
    }

    private static String key(String resource, int tier) {
        return resource + ":" + tier;
    }

    private static int defaultStorage(String resource, int tier) {
        int shift = Math.max(0, tier - 1);
        return switch (resource) {
            case "mana" -> 100_000 << shift;
            case "source" -> 10_000 << shift;
            default -> 20_000 << shift;
        };
    }

    private static int defaultRate(String resource, int tier) {
        int storage = defaultStorage(resource, tier);
        if (resource.equals("orb")) {
            int[] perTick = { 0, 10, 50, 100, 200, 500, 1000, 2000, 5000 };
            return perTick[Math.max(1, Math.min(8, tier))];
        }
        return switch (resource) {
            case "mana" -> Math.max(1, storage / 1000);
            case "source" -> Math.max(1, storage / 250);
            default -> Math.max(1, storage / 100);
        };
    }

    private static int defaultBeamTicks(int tier) {
        return DEFAULT_BEAM_TICKS[tier - BEAM_MIN];
    }

    public static int beamTicks(int tier) {
        int known = Math.max(BEAM_MIN, Math.min(BEAM_MAX, tier));
        try {
            return BEAM_TICKS.get(known).get();
        } catch (RuntimeException e) {
            return defaultBeamTicks(known);
        }
    }

    public static boolean particles() {
        try {
            return PARTICLES.get();
        } catch (RuntimeException e) {
            return true;
        }
    }

    public static int storage(String resource, int tier) {
        try {
            return STORAGE.get(key(resource, tier)).get();
        } catch (RuntimeException e) {
            return defaultStorage(resource, tier);
        }
    }

    public static int cost(String resource, int tier) {
        try {
            return COST.get(key(resource, tier)).get();
        } catch (RuntimeException e) {
            return 0;
        }
    }

    public static int rate(String resource, int tier) {
        try {
            return RATE.get(key(resource, tier)).get();
        } catch (RuntimeException e) {
            return defaultRate(resource, tier);
        }
    }
}
