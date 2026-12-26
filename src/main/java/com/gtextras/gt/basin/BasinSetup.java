package com.gtextras.gt.basin;

import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.gtextras.GTExtras;
import com.gtextras.gt.ExtrasIds;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** What a basin generator may hold: hot blocks, cold blocks and the linings under them, all given by a script. */
public final class BasinSetup {

    static final String HOT = "gtextras_hot", COLD = "gtextras_cold";
    private static final Map<ResourceLocation, BasinSetup> ALL = new LinkedHashMap<>();
    private static final String[] TIERS = { "ulv", "lv", "mv", "hv", "ev", "iv", "luv", "zpm", "uv", "uhv", "uev", "uiv", "uxv", "opv", "max" };

    /** A kind of block for one side, with the tier of lining it needs and its temperature. */
    public record Source(int tier, double degrees) {}

    private final ResourceLocation type;
    private final Map<ResourceLocation, Source> hot = new LinkedHashMap<>(), cold = new LinkedHashMap<>();
    private final Map<ResourceLocation, Integer> linings = new LinkedHashMap<>();
    private double doubling = 100;

    private BasinSetup(ResourceLocation type) {
        this.type = type;
    }

    /** Starts the setup of a machine and its recipe type, which share a name. */
    public static BasinSetup create(String type) {
        BasinSetup setup = new BasinSetup(ResourceLocation.tryParse(type.indexOf(':') < 0 ? ExtrasIds.NAMESPACE + ":" + type : type));
        ALL.put(setup.type, setup);
        return setup;
    }

    /** The block under a basin that holds sources up to this tier. */
    public BasinSetup lining(int tier, String block) {
        linings.put(new ResourceLocation(block), tier);
        return this;
    }

    public BasinSetup hot(int tier, double degrees, String... blocks) {
        for (String block : blocks) hot.put(new ResourceLocation(block), new Source(tier, degrees));
        return this;
    }

    public BasinSetup cold(int tier, double degrees, String... blocks) {
        for (String block : blocks) cold.put(new ResourceLocation(block), new Source(tier, degrees));
        return this;
    }

    /** How many degrees between hot and cold make twice the power. 0 degrees make 1 EU/t. */
    public BasinSetup doubleEvery(double degrees) {
        doubling = Math.max(1, degrees);
        return this;
    }

    public TraceabilityPredicate hotBlock() {
        return cell(HOT, hot);
    }

    public TraceabilityPredicate coldBlock() {
        return cell(COLD, cold);
    }

    public TraceabilityPredicate liningBlock() {
        return Predicates.blocks(blocks(linings.keySet()).toArray(Block[]::new));
    }

    /** Takes any block, so the machine stays whole while a basin is empty or wrong and can say what is missing. */
    private static TraceabilityPredicate cell(String key, Map<ResourceLocation, Source> sources) {
        return new TraceabilityPredicate(state -> {
            state.getMatchContext().getOrPut(key, new LongOpenHashSet()).add(state.getPos().asLong());
            return true;
        }, () -> blocks(sources.keySet()).stream().map(BlockInfo::fromBlock).toArray(BlockInfo[]::new));
    }

    Source source(boolean isHot, BlockState state) {
        if (state.getBlock() instanceof LiquidBlock && !state.getFluidState().isSource()) return null;
        return (isHot ? hot : cold).get(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    int liningTier(BlockState state) {
        return linings.getOrDefault(BuiltInRegistries.BLOCK.getKey(state.getBlock()), 0);
    }

    Block lining(int tier) {
        Block best = null;
        int lowest = Integer.MAX_VALUE;
        for (Map.Entry<ResourceLocation, Integer> entry : linings.entrySet()) {
            if (entry.getValue() < tier || entry.getValue() >= lowest) continue;
            best = BuiltInRegistries.BLOCK.get(entry.getKey());
            lowest = entry.getValue();
        }
        return best;
    }

    /** The first block of every tier on one side that works with a block of this tier on the other. */
    List<Block> partners(boolean isHot, int tier) {
        Map<Integer, Block> found = new java.util.TreeMap<>();
        (isHot ? hot : cold).forEach((id, source) -> {
            if (Math.abs(source.tier() - tier) <= 1 && BuiltInRegistries.BLOCK.containsKey(id)) found.putIfAbsent(source.tier(), BuiltInRegistries.BLOCK.get(id));
        });
        return List.copyOf(found.values());
    }

    long power(double hotDegrees, double coldDegrees) {
        return Math.max(0, Math.round(Math.pow(2, (hotDegrees - coldDegrees) / doubling)));
    }

    private static List<Block> blocks(Iterable<ResourceLocation> ids) {
        List<Block> found = new ArrayList<>();
        for (ResourceLocation id : ids) {
            if (BuiltInRegistries.BLOCK.containsKey(id)) found.add(BuiltInRegistries.BLOCK.get(id));
            else GTExtras.LOGGER.warn("[{}] there is no block {} for a basin", GTExtras.MOD_ID, id);
        }
        return found;
    }

    /** Called with every recipe there is. The machine never looks these up, they show in the recipe viewer what makes how much. */
    public static void fill(Map<ResourceLocation, Recipe<?>> recipes) {
        for (BasinSetup setup : ALL.values()) {
            GTRecipeType type = GTRegistries.RECIPE_TYPES.get(setup.type);
            if (type == null) {
                GTExtras.LOGGER.error("[{}] basins were set up for {}, which is not a GregTech recipe type", GTExtras.MOD_ID, setup.type);
                continue;
            }
            Map<Source, List<ResourceLocation>> hot = grouped(setup.hot), cold = grouped(setup.cold);
            hot.forEach((h, hotBlocks) -> cold.forEach((c, coldBlocks) -> {
                if (Math.abs(h.tier() - c.tier()) > 1) return;
                try {
                    GTRecipe recipe = setup.recipe(type, h, hotBlocks, c, coldBlocks);
                    recipes.put(recipe.getId(), recipe);
                } catch (RuntimeException e) {
                    GTExtras.LOGGER.error("[{}] could not show {} with {} for {}", GTExtras.MOD_ID, hotBlocks, coldBlocks, setup.type, e);
                }
            }));
        }
    }

    private static Map<Source, List<ResourceLocation>> grouped(Map<ResourceLocation, Source> sources) {
        Map<Source, List<ResourceLocation>> groups = new LinkedHashMap<>();
        sources.forEach((id, source) -> groups.computeIfAbsent(source, key -> new ArrayList<>()).add(id));
        return groups;
    }

    private GTRecipe recipe(GTRecipeType type, Source h, List<ResourceLocation> hotBlocks, Source c, List<ResourceLocation> coldBlocks) {
        GTRecipeBuilder builder = type.recipeBuilder(new ResourceLocation(this.type.getNamespace(),
                TIERS[h.tier()] + "_" + (int) h.degrees() + "_with_" + TIERS[c.tier()] + "_" + (int) Math.abs(c.degrees())));
        for (Ingredient nine : List.of(items(blocks(hotBlocks)), items(blocks(coldBlocks)), items(List.of(lining(h.tier()))), items(List.of(lining(c.tier()))))) {
            builder.notConsumable(SizedIngredient.create(nine, 9));
        }
        return builder.duration(20).EUt(-power(h.degrees(), c.degrees())).buildRawRecipe();
    }

    private static Ingredient items(List<Block> blocks) {
        return Ingredient.of(blocks.stream().map(block -> block instanceof LiquidBlock liquid ? liquid.getFluid().getBucket() : block.asItem())
                .filter(item -> item != Items.AIR).map(ItemStack::new));
    }
}
