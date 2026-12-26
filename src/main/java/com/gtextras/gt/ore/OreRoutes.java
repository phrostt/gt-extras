package com.gtextras.gt.ore;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.common.data.GTMaterialItems;
import com.gregtechceu.gtceu.common.data.GTRecipeCategories;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.gtextras.GTExtras;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Gives a machine recipes that take an ore through several other machines at once. They are worked out from the recipes of
 * those machines each time recipes load, so ores and byproducts never have to be listed.
 */
public final class OreRoutes {

    private record Route(int circuit, List<String> machines) {}

    private static final Map<ResourceLocation, OreRoutes> ALL = new LinkedHashMap<>();

    /** Items on their way from ore to dust, and the tags recipes know them by. */
    private static final Map<String, String> TAGS = new HashMap<>();

    private final ResourceLocation type;
    private final List<Route> routes = new ArrayList<>();
    private int duration = 100;
    private long eut = 32;

    private OreRoutes(ResourceLocation type) {
        this.type = type;
    }

    /** Starts the routes of a recipe type. Calling it again for the same type replaces them. */
    public static OreRoutes create(String type) {
        OreRoutes routes = new OreRoutes(id(type));
        ALL.put(routes.type, routes);
        return routes;
    }

    /** The machines an ore goes through, in order, when this programmed circuit is in the machine. The first one crushes it. */
    public OreRoutes route(int circuit, String... machines) {
        if (machines.length < 2) throw new IllegalArgumentException("A route needs at least two machines");
        routes.add(new Route(circuit, List.of(machines)));
        return this;
    }

    /** Ticks for one ore. */
    public OreRoutes duration(int ticks) {
        this.duration = Math.max(1, ticks);
        return this;
    }

    /** EU a tick for one ore. */
    public OreRoutes EUt(long eut) {
        this.eut = eut;
        return this;
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.tryParse(name.indexOf(':') < 0 ? "gtceu:" + name : name);
    }

    /** Called with every recipe there is, before machines look for theirs. */
    public static void fill(Map<ResourceLocation, Recipe<?>> recipes) {
        if (ALL.isEmpty()) return;
        TAGS.clear();
        for (TagPrefix form : List.of(TagPrefix.crushed, TagPrefix.crushedPurified, TagPrefix.crushedRefined, TagPrefix.dustImpure, TagPrefix.dustPure)) {
            for (Material material : GTCEuAPI.materialManager.getRegisteredMaterials()) {
                Supplier<? extends ItemLike> item = GTMaterialItems.MATERIAL_ITEMS.get(form, material);
                TagKey<Item> tag = ChemicalHelper.getTag(form, material);
                if (item != null && tag != null) TAGS.put(BuiltInRegistries.ITEM.getKey(item.get().asItem()).toString(), tag.location().toString());
            }
        }
        for (OreRoutes routes : ALL.values()) {
            try {
                routes.add(recipes);
            } catch (RuntimeException e) {
                GTExtras.LOGGER.error("[{}] could not work out the ore recipes of {}", GTExtras.MOD_ID, routes.type, e);
            }
        }
    }

    private void add(Map<ResourceLocation, Recipe<?>> recipes) {
        GTRecipeType plant = GTRegistries.RECIPE_TYPES.get(type);
        if (plant == null) {
            GTExtras.LOGGER.error("[{}] ore routes were set for {}, which is not a GregTech recipe type", GTExtras.MOD_ID, type);
            return;
        }
        Map<ResourceLocation, List<OreChains.Step>> byMachine = new HashMap<>();
        for (Route route : routes) for (String machine : route.machines()) byMachine.put(id(machine), new ArrayList<>());
        List<GTRecipe> crushing = new ArrayList<>();
        ResourceLocation crusher = id(routes.get(0).machines().get(0));
        for (Recipe<?> recipe : recipes.values()) {
            if (!(recipe instanceof GTRecipe gt)) continue;
            List<OreChains.Step> steps = byMachine.get(gt.recipeType.registryName);
            if (steps == null) continue;
            OreChains.Step step = read(gt);
            if (step == null) continue;
            steps.add(step);
            if (gt.recipeType.registryName.equals(crusher) && breaksOre(gt, step)) crushing.add(gt);
        }
        crushing.sort(java.util.Comparator.comparing(gt -> gt.getId().toString()));
        List<OreChains.Step> starts = crushing.stream().map(OreRoutes::read).toList();
        Map<String, Ingredient> ores = new HashMap<>();
        for (GTRecipe gt : crushing) ores.put(gt.getId().toString(), input(gt));
        Map<ResourceLocation, Map<String, List<OreChains.Step>>> index = new HashMap<>();
        byMachine.forEach((machine, steps) -> index.put(machine, OreChains.index(steps)));
        int added = 0;
        for (Route route : routes) {
            List<Map<String, List<OreChains.Step>>> later = route.machines().stream().skip(1).map(machine -> index.get(id(machine))).toList();
            for (OreChains.Result result : OreChains.follow(starts, later)) {
                GTRecipe recipe = recipe(plant, route, result, ores);
                recipes.put(recipe.getId(), recipe);
                added++;
            }
        }
        GTExtras.LOGGER.info("[{}] {}: {} recipes from {} ways to crush an ore", GTExtras.MOD_ID, type, added, starts.size());
    }

    private GTRecipe recipe(GTRecipeType plant, Route route, OreChains.Result result, Map<String, Ingredient> ores) {
        List<Ingredient> inputs = result.starts().stream().map(start -> ores.get(start.id())).toList();
        String name = result.starts().get(0).id();
        name = name.substring(Math.max(name.lastIndexOf('/'), name.lastIndexOf(':')) + 1).replaceFirst("^macerate_", "").replaceFirst("_to_crushed_ore$", "");
        GTRecipeBuilder builder = plant.recipeBuilder(new ResourceLocation(com.gtextras.gt.ExtrasIds.NAMESPACE, name + "_" + route.circuit()));
        builder.inputItems(SizedIngredient.create(inputs.size() == 1 ? inputs.get(0) : Ingredient.merge(inputs), 1));
        builder.circuitMeta(route.circuit());
        for (OreChains.Liquid liquid : result.liquids()) {
            FluidIngredient fluid = ((FluidIngredient) liquid.thing()).copy();
            fluid.setAmount((int) liquid.amount());
            builder.inputFluids(fluid);
        }
        List<Content> outputs = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (OreChains.Product product : result.products()) {
                if (product.certain() != (pass == 0)) continue;
                outputs.add(new Content(SizedIngredient.create((Ingredient) product.thing(), (int) product.amount()), product.chance(), product.most(), product.boost()));
            }
        }
        builder.output.put(ItemRecipeCapability.CAP, outputs);
        return builder.duration(duration).EUt(eut).buildRawRecipe();
    }

    /** Whether a recipe turns an ore, raw or in stone, into crushed ore. */
    private static boolean breaksOre(GTRecipe recipe, OreChains.Step step) {
        boolean ore = recipe.recipeCategory == GTRecipeCategories.ORE_CRUSHING ||
                step.wants().stream().anyMatch(key -> key.startsWith("forge:raw_materials/") || key.startsWith("forge:ores/"));
        return ore && step.products().stream().anyMatch(product -> product.certain() && product.keys().stream().anyMatch(key -> key.startsWith("forge:crushed_ores/")));
    }

    /** A recipe as a step, or nothing if it needs more than one kind of item. */
    private static OreChains.Step read(GTRecipe recipe) {
        Ingredient input = input(recipe);
        if (input == null) return null;
        long needs = 1;
        for (Content content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            if (content.chance != 0 && content.content instanceof SizedIngredient sized) needs = sized.getAmount();
        }
        List<OreChains.Liquid> liquids = new ArrayList<>();
        for (Content content : recipe.getInputContents(FluidRecipeCapability.CAP)) {
            if (content.content instanceof FluidIngredient fluid) liquids.add(new OreChains.Liquid(fluid, name(fluid), fluid.getAmount()));
        }
        List<OreChains.Product> products = new ArrayList<>();
        for (Content content : recipe.getOutputContents(ItemRecipeCapability.CAP)) {
            if (!(content.content instanceof Ingredient made)) return null;
            Ingredient inner = SizedIngredient.getInner(made);
            List<String> keys = keys(inner);
            if (keys.isEmpty()) return null;
            products.add(new OreChains.Product(inner, keys, made instanceof SizedIngredient sized ? sized.getAmount() : 1, content.chance, content.maxChance, content.tierChanceBoost));
        }
        return new OreChains.Step(recipe.getId().toString(), keys(input), needs, liquids, products);
    }

    /** The one item a recipe uses up. */
    private static Ingredient input(GTRecipe recipe) {
        Ingredient found = null;
        for (Content content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
            if (content.chance == 0) continue;
            if (found != null || !(content.content instanceof Ingredient ingredient)) return null;
            found = SizedIngredient.getInner(ingredient);
        }
        return found;
    }

    private static String name(FluidIngredient fluid) {
        JsonElement value = fluid.toJson();
        JsonElement inside = value.isJsonObject() && value.getAsJsonObject().has("value") ? value.getAsJsonObject().get("value") : value;
        List<String> names = new ArrayList<>();
        names(inside, "fluid", names);
        return names.isEmpty() ? inside.toString() : names.get(0);
    }

    /** The ids and tags an ingredient goes by. Tags are not filled in yet at this point, so those of the ores in between come from GregTech's materials. */
    private static List<String> keys(Ingredient ingredient) {
        List<String> keys = new ArrayList<>();
        try {
            names(ingredient.toJson(), "item", keys);
        } catch (RuntimeException e) {
            return List.of();
        }
        for (String key : List.copyOf(keys)) {
            String tag = TAGS.get(key);
            if (tag != null) keys.add(tag);
        }
        return keys;
    }

    private static void names(JsonElement json, String kind, List<String> names) {
        if (json instanceof JsonArray list) {
            for (JsonElement one : list) names(one, kind, names);
        } else if (json instanceof JsonObject one) {
            if (one.has("ingredient")) names(one.get("ingredient"), kind, names);
            else if (one.has(kind)) names.add(one.get(kind).getAsString());
            else if (one.has("tag")) names.add(one.get("tag").getAsString());
        }
    }
}
