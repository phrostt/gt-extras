package com.gtextras.gt.fx;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.ArrayList;
import java.util.List;

/** The small plants that grow in a machine, taken from what its recipe grows. */
final class PlantShape {

    /** A block drawn at a point, {@code wide} by {@code tall} blocks big. {@code leaves} picks the second block of a tree. */
    record Piece(double x, double y, double z, double wide, double tall, boolean leaves, boolean upper) {}

    /** What grows: a block, and for a tree also its leaves. */
    record Species(BlockState main, BlockState leaves) {

        private static final List<IntegerProperty> AGES = List.of(BlockStateProperties.AGE_1, BlockStateProperties.AGE_2,
                BlockStateProperties.AGE_3, BlockStateProperties.AGE_4, BlockStateProperties.AGE_5, BlockStateProperties.AGE_7);
        static final Species FERN = new Species(Blocks.FERN.defaultBlockState(), null);

        boolean tree() {
            return leaves != null;
        }

        boolean tall() {
            return main.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF);
        }

        BlockState state(Piece piece, float grown) {
            if (piece.leaves()) return leaves;
            BlockState state = main;
            if (tree()) return state;
            for (IntegerProperty age : AGES) {
                if (!state.hasProperty(age)) continue;
                int last = 0;
                for (int value : age.getPossibleValues()) last = Math.max(last, value);
                state = state.setValue(age, Mth.clamp(Math.round(grown * last), 0, last));
                break;
            }
            if (tall()) state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, piece.upper() ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER);
            return state;
        }
    }

    private PlantShape() {}

    static Species of(GTRecipe recipe) {
        if (recipe == null) return Species.FERN;
        List<Block> seeds = blocks(recipe.getInputContents(cap()));
        for (Block seed : seeds) {
            if (seed instanceof SaplingBlock || seed.defaultBlockState().is(BlockTags.SAPLINGS)) return tree(seed, blocks(recipe.getOutputContents(cap())));
        }
        for (Block seed : seeds) {
            BlockState state = seed.defaultBlockState();
            if (state.getRenderShape() == RenderShape.MODEL) return new Species(state, null);
        }
        return Species.FERN;
    }

    private static RecipeCapability<Ingredient> cap() {
        return ItemRecipeCapability.CAP;
    }

    private static Species tree(Block sapling, List<Block> products) {
        BlockState log = Blocks.OAK_LOG.defaultBlockState(), leaves = Blocks.OAK_LEAVES.defaultBlockState();
        for (Block product : products) {
            if (!product.defaultBlockState().is(BlockTags.LOGS)) continue;
            log = product.defaultBlockState();
            break;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(sapling);
        ResourceLocation guess = new ResourceLocation(id.getNamespace(),
                id.getPath().replace("_sapling", "").replace("_propagule", "") + "_leaves");
        if (BuiltInRegistries.BLOCK.containsKey(guess)) leaves = BuiltInRegistries.BLOCK.get(guess).defaultBlockState();
        return new Species(log, leaves.getRenderShape() == RenderShape.MODEL ? leaves : Blocks.OAK_LEAVES.defaultBlockState());
    }

    private static List<Block> blocks(List<Content> contents) {
        List<Block> found = new ArrayList<>();
        if (contents == null) return found;
        for (Content content : contents) {
            if (!(content.content instanceof Ingredient ingredient)) continue;
            ItemStack[] items = ingredient.getItems();
            if (items.length > 0 && items[0].getItem() instanceof BlockItem item) found.add(item.getBlock());
        }
        return found;
    }

    /** How far one plant is, given how far all of them are. Each starts a little later than the one before it. */
    static float own(float grown, int seed) {
        return Mth.clamp(grown * 1.3f - 0.3f * EffectDrawing.hash(seed), 0, 1);
    }

    /** The blocks of one plant, standing on the origin. {@code height} is how tall it gets. */
    static List<Piece> pieces(boolean tree, boolean tall, double height, float grown, int seed) {
        List<Piece> pieces = new ArrayList<>();
        double full = height * (0.85 + 0.25 * EffectDrawing.hash(seed + 5));
        if (!tree) {
            double size = full * (tall ? 0.5 : 1) * (0.3 + 0.7 * grown);
            pieces.add(new Piece(0, 0, 0, size, size, false, false));
            if (tall) pieces.add(new Piece(0, size, 0, size, size, false, true));
            return pieces;
        }
        double trunk = full * 0.72 * Math.min(1, 0.12 + grown), thick = full * 0.13 * (0.45 + 0.55 * grown);
        pieces.add(new Piece(0, 0, 0, thick, trunk, false, false));
        double crown = Mth.clamp((grown - 0.15) / 0.85, 0, 1);
        crown = crown * (2 - crown);
        if (crown <= 0.02) return pieces;
        double leaf = full * 0.32 * crown;
        pieces.add(new Piece(0, trunk - leaf * 0.35, 0, leaf, leaf, true, false));
        for (int i = 0; i < 4; i++) {
            double angle = i * Math.PI / 2 + EffectDrawing.hash(seed + i * 9) * 0.7, out = leaf * 0.62;
            double drop = leaf * (0.75 + 0.35 * EffectDrawing.hash(seed + i * 31)), size = leaf * (0.72 + 0.3 * EffectDrawing.hash(seed + i * 13));
            pieces.add(new Piece(Math.cos(angle) * out, trunk - drop, Math.sin(angle) * out, size, size, true, false));
        }
        return pieces;
    }

    /** The leaves of a climbing vine, as steps along its line: how far along, the angle around it, and their size. */
    static List<double[]> climb(EffectPart part, double length, float grown) {
        List<double[]> steps = new ArrayList<>();
        int strands = part.amount(2), count = Math.max(6, Math.min(40, (int) (length * 9)));
        double turns = part.turns != 0 ? part.turns : length * 0.45;
        for (int s = 0; s < strands; s++) {
            for (int i = 0; i < count; i++) {
                double k = (double) i / (count - 1), age = grown * 1.1 - k;
                if (age <= 0) break;
                double size = Math.min(1, age * 7) * (i % 3 == 1 ? 0.2 : 0.11) * (0.8 + 0.4 * EffectDrawing.hash(i * 7 + s * 53));
                steps.add(new double[] { k, Math.PI * 2 * (turns * k + (double) s / strands), size });
            }
        }
        return steps;
    }
}
