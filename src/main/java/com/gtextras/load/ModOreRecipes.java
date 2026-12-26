package com.gtextras.load;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import com.gtextras.CoilConfig;
import com.gtextras.GTExtras;

import dev.latvian.mods.kubejs.item.ingredient.TagContext;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * GregTech makes the first ore processing step for its own ore blocks only. Other mods' ores of the same material show
 * up on its ore processing page, which lists tags, but no machine takes them. They get copies of GregTech's recipe here,
 * after the scripts ran and before the machines learn their recipes. Ores that already have a recipe are left alone.
 */
public final class ModOreRecipes {
    private ModOreRecipes() {
    }

    public static void add(Map<ResourceLocation, Recipe<?>> recipes) {
        if (!CoilConfig.get().modOreRecipes) return;
        try {
            Set<Item> ores = new LinkedHashSet<>();
            int made = copy(recipes, GTRecipeTypes.MACERATOR_RECIPES, "macerate", ores)
                    + copy(recipes, GTRecipeTypes.FORGE_HAMMER_RECIPES, "hammer", ores);
            GTExtras.LOGGER.info("[{}] added {} recipes for {} ores of other mods", GTExtras.MOD_ID, made, ores.size());
        } catch (RuntimeException e) {
            GTExtras.LOGGER.error("[{}] could not add recipes for ores of other mods", GTExtras.MOD_ID, e);
        }
    }

    private static int copy(Map<ResourceLocation, Recipe<?>> recipes, GTRecipeType type, String verb, Set<Item> ores) {
        CoilConfig config = CoilConfig.get();
        Set<Item> taken = inputsOf(recipes, type);
        int made = 0;
        for (Material material : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if (!material.hasProperty(PropertyKey.ORE)) continue;
            String name = material.getName();
            Set<Item> items = new LinkedHashSet<>(itemsIn(new ResourceLocation("forge", "ores/" + name)));
            config.oreTagMaterials.forEach((tag, target) -> {
                if (target.equals(name)) items.addAll(itemsIn(new ResourceLocation("forge", "ores/" + tag)));
            });
            for (Item item : items) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id.getNamespace().equals("gtceu") || taken.contains(item)) continue;
                GTRecipe own = ownRecipe(recipes, type, verb, rockOf(id) + name);
                if (own == null) own = ownRecipe(recipes, type, verb, name);
                if (own == null) continue;
                GTRecipe recipe = withOre(own, type, item, id, verb, config.oreYields.getOrDefault(id.toString(), 1));
                if (recipe == null) continue;
                recipes.put(recipe.getId(), recipe);
                taken.add(item);
                ores.add(item);
                made++;
            }
        }
        return made;
    }

    private static GTRecipe ownRecipe(Map<ResourceLocation, Recipe<?>> recipes, GTRecipeType type, String verb, String ore) {
        ResourceLocation id = new ResourceLocation("gtceu", type.registryName.getPath() + "/" + verb + "_" + ore + "_ore_to_crushed_ore");
        return recipes.get(id) instanceof GTRecipe recipe ? recipe : null;
    }

    private static GTRecipe withOre(GTRecipe own, GTRecipeType type, Item item, ResourceLocation id, String verb, int yield) {
        GTRecipeBuilder builder = new GTRecipeBuilder(own, type);
        List<Content> inputs = builder.input.get(ItemRecipeCapability.CAP);
        List<Content> outputs = builder.output.get(ItemRecipeCapability.CAP);
        if (inputs == null || inputs.size() != 1 || outputs == null || outputs.isEmpty()) return null;
        builder.input.put(ItemRecipeCapability.CAP, new ArrayList<>(List.of(
                withContent(inputs.get(0), SizedIngredient.create(new ItemStack(item))))));
        if (yield > 1) {
            Content crushed = outputs.get(0);
            Ingredient more = ItemRecipeCapability.CAP.copyWithModifier(ItemRecipeCapability.CAP.of(crushed.content),
                    ContentModifier.multiplier(yield));
            List<Content> changed = new ArrayList<>(outputs);
            changed.set(0, withContent(crushed, more));
            builder.output.put(ItemRecipeCapability.CAP, changed);
        }
        builder.id = new ResourceLocation(com.gtextras.gt.ExtrasIds.NAMESPACE, verb + "_" + id.getNamespace() + "_" + id.getPath());
        return builder.buildRawRecipe();
    }

    private static Content withContent(Content from, Object content) {
        return new Content(content, from.chance, from.maxChance, from.tierChanceBoost);
    }

    private static String rockOf(ResourceLocation ore) {
        List<String> words = Arrays.asList(ore.getPath().split("[_/]"));
        if (words.contains("deepslate") || words.contains("deep")) return "deepslate_";
        if (words.contains("nether") || words.contains("netherrack")) return "netherrack_";
        if (words.contains("end") || words.contains("endstone")) return "endstone_";
        return "";
    }

    /** Read from JSON, because asking an ingredient for its items this early would make it remember unloaded tags. */
    private static Set<Item> inputsOf(Map<ResourceLocation, Recipe<?>> recipes, GTRecipeType type) {
        Set<String> items = new HashSet<>();
        Set<String> tags = new HashSet<>();
        for (Recipe<?> recipe : recipes.values()) {
            if (recipe.getType() != type || !(recipe instanceof GTRecipe gt)) continue;
            for (Content content : gt.getInputContents(ItemRecipeCapability.CAP)) {
                try {
                    collect(ItemRecipeCapability.CAP.of(content.content).toJson(), items, tags);
                } catch (RuntimeException e) {
                    GTExtras.LOGGER.debug("[{}] skipped an input of {}", GTExtras.MOD_ID, gt.getId(), e);
                }
            }
        }
        Set<Item> found = new HashSet<>();
        items.forEach(id -> found.add(BuiltInRegistries.ITEM.get(new ResourceLocation(id))));
        tags.forEach(id -> found.addAll(itemsIn(new ResourceLocation(id))));
        return found;
    }

    private static void collect(JsonElement json, Set<String> items, Set<String> tags) {
        if (json.isJsonArray()) {
            json.getAsJsonArray().forEach(part -> collect(part, items, tags));
        } else if (json.isJsonObject()) {
            JsonObject object = json.getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                JsonElement value = entry.getValue();
                if (value.isJsonPrimitive() && entry.getKey().equals("item")) items.add(value.getAsString());
                else if (value.isJsonPrimitive() && entry.getKey().equals("tag")) tags.add(value.getAsString());
                else if (!value.isJsonPrimitive() && !entry.getKey().equals("nbt")) collect(value, items, tags);
            }
        }
    }

    private static Set<Item> itemsIn(ResourceLocation tag) {
        Set<Item> items = new LinkedHashSet<>();
        for (Holder<Item> holder : TagContext.INSTANCE.getValue().getTag(TagKey.create(Registries.ITEM, tag))) {
            items.add(holder.value());
        }
        return items;
    }
}
