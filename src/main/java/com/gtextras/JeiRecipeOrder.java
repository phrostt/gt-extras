package com.gtextras;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class JeiRecipeOrder {

    private static final Logger LOGGER = LoggerFactory.getLogger("gtextras");

    private record Entry(Object recipe, long voltage, long total, int duration, String id) {}

    private static final Comparator<Entry> ORDER = Comparator.comparingLong(Entry::voltage)
            .thenComparingLong(Entry::total)
            .thenComparingInt(Entry::duration)
            .thenComparing(Entry::id);

    private JeiRecipeOrder() {}

    public static List<?> sort(List<?> recipes) {
        if (recipes == null || recipes.size() < 2) return recipes;
        try {
            List<Entry> entries = new ArrayList<>(recipes.size());
            for (Object recipe : recipes) {
                if (!(recipe instanceof GTRecipe gt)) return recipes;
                EnergyStack eu = RecipeHelper.getRealEUt(gt);
                entries.add(new Entry(gt, Math.abs(eu.voltage()), Math.abs(eu.getTotalEU()), gt.duration,
                        String.valueOf(gt.getId())));
            }
            entries.sort(ORDER);
            List<Object> sorted = new ArrayList<>(entries.size());
            for (Entry entry : entries) sorted.add(entry.recipe());
            return List.copyOf(sorted);
        } catch (RuntimeException e) {
            LOGGER.warn("GT Extras: could not sort a GregTech recipe list for JEI, keeping its original order", e);
            return recipes;
        }
    }
}
