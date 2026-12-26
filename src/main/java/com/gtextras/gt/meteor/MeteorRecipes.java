package com.gtextras.gt.meteor;

import com.gtextras.GTExtras;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.common.meteor.MeteorLayer;
import wayoftime.bloodmagic.impl.BloodMagicAPI;
import wayoftime.bloodmagic.recipe.RecipeMeteor;

import java.lang.reflect.Field;
import java.util.List;
import java.util.TreeMap;

/** Builds a Blood Magic meteor at a chosen spot, without the explosion its own code sets off first. */
final class MeteorRecipes {

    private static Field layers;

    private MeteorRecipes() {}

    static RecipeMeteor find(Level level, ItemStack catalyst) {
        return catalyst.isEmpty() ? null : BloodMagicAPI.INSTANCE.getRecipeRegistrar().getMeteor(level, catalyst);
    }

    static int radius(RecipeMeteor recipe) {
        int radius = 0;
        for (MeteorLayer layer : layersOf(recipe)) radius = Math.max(radius, layer.layerRadius);
        return radius;
    }

    static void build(RecipeMeteor recipe, Level level, BlockPos centre) {
        TreeMap<Integer, MeteorLayer> sorted = new TreeMap<>();
        for (MeteorLayer layer : layersOf(recipe)) sorted.put(layer.layerRadius, layer);
        int previous = -1;
        for (MeteorLayer layer : sorted.values()) {
            layer.buildLayer(level, centre, previous);
            previous = layer.layerRadius;
        }
    }

    @SuppressWarnings("unchecked")
    private static List<MeteorLayer> layersOf(RecipeMeteor recipe) {
        try {
            if (layers == null) {
                Field field = RecipeMeteor.class.getDeclaredField("layerList");
                field.setAccessible(true);
                layers = field;
            }
            return (List<MeteorLayer>) layers.get(recipe);
        } catch (ReflectiveOperationException e) {
            GTExtras.LOGGER.error("[{}] could not read meteor layers", GTExtras.MOD_ID, e);
            return List.of();
        }
    }
}
