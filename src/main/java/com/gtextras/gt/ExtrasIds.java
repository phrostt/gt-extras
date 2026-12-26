package com.gtextras.gt;

import com.gregtechceu.gtceu.GTCEu;

import com.gtextras.GTExtras;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** Everything the mod registers lives in GregTech's namespace. Worlds saved with the old one are moved over as they load. */
public final class ExtrasIds {

    public static final String NAMESPACE = GTCEu.MOD_ID;
    private static final String LINK_TOOL = "link_tool";
    private static final ResourceLocation SCREWDRIVER = GTCEu.id("iron_screwdriver");

    /** The first names of the steam multiblocks. */
    private static final Map<String, String> RENAMED = Map.of(
            "bronze_blender", "large_bronze_blender",
            "bronze_hydraulic_press", "large_bronze_hydraulic_press",
            "steam_presser", "large_bronze_stamp_mill",
            "steam_fuser", "large_bronze_crucible",
            "steam_separator", "large_bronze_separator",
            "steam_washer", "large_bronze_sluice",
            "steam_extractor", "large_bronze_alembic",
            "steam_wiremill", "large_bronze_drawing_bench",
            "steam_bender", "large_bronze_rolling_mill",
            "steam_lathe", "large_bronze_turning_mill");

    private static final Set<Supplier<? extends Item>> OWN = new LinkedHashSet<>();

    private ExtrasIds() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(ExtrasIds::onMissing);
    }

    public static RegistryObject<Item> own(RegistryObject<Item> item) {
        OWN.add(item);
        return item;
    }

    public static List<Item> items() {
        List<Item> items = new ArrayList<>();
        if (GTExtrasGT.REGISTRATE != null) {
            GTExtrasGT.REGISTRATE.getAll(Registries.ITEM).forEach(entry -> items.add(entry.get()));
        }
        OWN.forEach(item -> items.add(item.get()));
        return items;
    }

    private static void onMissing(MissingMappingsEvent event) {
        move(event, Registries.BLOCK, ForgeRegistries.BLOCKS);
        move(event, Registries.ITEM, ForgeRegistries.ITEMS);
        move(event, Registries.BLOCK_ENTITY_TYPE, ForgeRegistries.BLOCK_ENTITY_TYPES);
    }

    private static <T> void move(MissingMappingsEvent event, ResourceKey<? extends Registry<T>> key, IForgeRegistry<T> registry) {
        int moved = 0;
        for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(key, GTExtras.MOD_ID)) {
            String path = mapping.getKey().getPath();
            ResourceLocation now = path.equals(LINK_TOOL) ? SCREWDRIVER : GTCEu.id(path);
            if (!registry.containsKey(now)) {
                GTExtras.LOGGER.warn("[{}] {} is gone, there is no {}", GTExtras.MOD_ID, mapping.getKey(), now);
                continue;
            }
            mapping.remap(registry.getValue(now));
            moved++;
        }
        for (MissingMappingsEvent.Mapping<T> mapping : event.getMappings(key, NAMESPACE)) {
            String name = RENAMED.get(mapping.getKey().getPath());
            if (name == null || !registry.containsKey(GTCEu.id(name))) continue;
            mapping.remap(registry.getValue(GTCEu.id(name)));
            moved++;
        }
        if (moved > 0) GTExtras.LOGGER.info("[{}] moved {} ids of {} to {}", GTExtras.MOD_ID, moved, key.location(), NAMESPACE);
    }
}
