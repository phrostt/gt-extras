package com.gtextras.load;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Recipes by the items their first ingredient accepts. Plain ingredients match by item alone, so only those are
 * looked up; every other kind of ingredient is handed out for every item and has to be tested.
 */
public final class IngredientIndex {
    private final Map<Item, List<Recipe<?>>> plain = new HashMap<>();
    private final List<Recipe<?>> special = new ArrayList<>();

    public IngredientIndex(List<? extends Recipe<?>> recipes) {
        for (Recipe<?> recipe : recipes) {
            if (recipe.getIngredients().isEmpty()) continue;
            Ingredient first = recipe.getIngredients().get(0);
            ItemStack[] items = first.getClass() == Ingredient.class ? first.getItems() : new ItemStack[0];
            if (items.length == 0) {
                special.add(recipe);
                continue;
            }
            for (ItemStack stack : items) {
                List<Recipe<?>> list = plain.computeIfAbsent(stack.getItem(), k -> new ArrayList<>(2));
                if (list.isEmpty() || list.get(list.size() - 1) != recipe) list.add(recipe);
            }
        }
    }

    public List<Recipe<?>> plain(Item item) {
        return plain.getOrDefault(item, List.of());
    }

    public List<Recipe<?>> special() {
        return special;
    }
}
