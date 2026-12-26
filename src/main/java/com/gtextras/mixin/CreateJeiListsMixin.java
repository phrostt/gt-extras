package com.gtextras.mixin;

import com.gtextras.CoilConfig;
import com.gtextras.load.IngredientIndex;
import com.simibubi.create.compat.jei.CreateJEI;
import com.simibubi.create.infrastructure.config.CRecipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Create compares every smelting recipe with every blasting one to fill its Bulk Blasting tab; here only the recipes
 * that take the same item are compared. The tab that repeats all normal crafting recipes for Mechanical Crafters can be left out.
 */
@Pseudo
@Mixin(targets = "com.simibubi.create.compat.jei.CreateJEI$CategoryBuilder", remap = false)
public class CreateJeiListsMixin {
    @Shadow
    @Final
    private List<Consumer<List<Recipe<?>>>> recipeListConsumers;
    @Shadow
    private Predicate<CRecipes> predicate;

    @Inject(method = "build", at = @At("HEAD"), require = 0)
    private void gtextras$leaveOutCopies(String name, @org.spongepowered.asm.mixin.injection.Coerce Object factory, CallbackInfoReturnable<Object> cir) {
        if (name.equals("automatic_shaped") && CoilConfig.get().hideCreateCraftingCopies) predicate = config -> false;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "addTypedRecipesExcluding", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$excludeByItem(Supplier<RecipeType<?>> type, Supplier<RecipeType<?>> excluded, CallbackInfoReturnable<Object> cir) {
        recipeListConsumers.add(recipes -> {
            IngredientIndex index = new IngredientIndex((List) CreateJEI.getTypedRecipes((RecipeType) excluded.get()));
            for (Object each : CreateJEI.getTypedRecipes((RecipeType) type.get())) {
                Recipe<?> recipe = (Recipe<?>) each;
                if (!gtextras$anyMatch(recipe, index, false)) recipes.add(recipe);
            }
        });
        cir.setReturnValue(this);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "removeRecipes", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$removeByItem(Supplier<RecipeType<?>> type, CallbackInfoReturnable<Object> cir) {
        recipeListConsumers.add(recipes -> {
            IngredientIndex index = new IngredientIndex((List) CreateJEI.getTypedRecipes((RecipeType) type.get()));
            recipes.removeIf(recipe -> gtextras$anyMatch(recipe, index, true));
        });
        cir.setReturnValue(this);
    }

    @Unique
    private static boolean gtextras$anyMatch(Recipe<?> recipe, IngredientIndex index, boolean sameOutput) {
        if (recipe.getIngredients().isEmpty()) return false;
        ItemStack[] items = recipe.getIngredients().get(0).getItems();
        if (items.length == 0) return false;
        for (Recipe<?> other : index.plain(items[0].getItem())) {
            if (CreateJEI.doInputsMatch(recipe, other) && (!sameOutput || CreateJEI.doOutputsMatch(recipe, other))) return true;
        }
        for (Recipe<?> other : index.special()) {
            if (CreateJEI.doInputsMatch(recipe, other) && (!sameOutput || CreateJEI.doOutputsMatch(recipe, other))) return true;
        }
        return false;
    }
}
