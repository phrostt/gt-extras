package com.gtextras.load;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** All recipes grouped by type, in their original order, while GregTech fills its lookups. */
public final class RecipesByType {
    private static Map<ResourceLocation, Recipe<?>> all;
    private static Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> byType;
    private static int size;
    private static boolean open;

    private RecipesByType() {
    }

    public static void open() {
        close();
        open = true;
    }

    public static void close() {
        open = false;
        all = null;
        byType = null;
    }

    public static Map<ResourceLocation, Recipe<?>> of(Map<ResourceLocation, Recipe<?>> recipes, RecipeType<?> type) {
        if (!open) return recipes;
        if (all != recipes || size != recipes.size()) {
            Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> grouped = new HashMap<>();
            recipes.forEach((id, recipe) -> grouped.computeIfAbsent(recipe.getType(), k -> new LinkedHashMap<>()).put(id, recipe));
            all = recipes;
            byType = grouped;
            size = recipes.size();
        }
        return byType.getOrDefault(type, Map.of());
    }
}
