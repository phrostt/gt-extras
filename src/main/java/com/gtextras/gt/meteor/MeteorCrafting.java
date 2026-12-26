package com.gtextras.gt.meteor;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtextras.GTExtras;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;

public final class MeteorCrafting {

    private static final TagKey<Fluid> BLOOD = FluidTags.create(new ResourceLocation("forge", "blood"));

    private MeteorCrafting() {}

    public static void add(Consumer<FinishedRecipe> out) {
        Item slate = ForgeRegistries.ITEMS.getValue(new ResourceLocation("bloodmagic", "demonslate"));
        boolean umbral = ForgeRegistries.ITEMS.containsKey(new ResourceLocation("gtceu", "umbral_steel_plate"));
        TagKey<Item> plate = ItemTags.create(new ResourceLocation("forge", umbral ? "plates/umbral_steel" : "plates/steel"));

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(id("tractor_beam_casing"))
                .inputItems(TagPrefix.frameGt, GTMaterials.StainlessSteel)
                .inputItems(GTItems.FIELD_GENERATOR_HV)
                .inputItems(CustomTags.HV_CIRCUITS, 2)
                .inputItems(plate, 6)
                .inputItems(slate, 2)
                .inputFluids(FluidIngredient.of(BLOOD, 4000))
                .outputItems(MeteorBlocks.TRACTOR.get().asItem(), 2)
                .duration(400).EUt(GTValues.VA[GTValues.HV])
                .save(out);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(id("mining_beam_emitter"))
                .inputItems(TagPrefix.frameGt, GTMaterials.StainlessSteel)
                .inputItems(GTItems.EMITTER_HV, 2)
                .inputItems(CustomTags.HV_CIRCUITS, 2)
                .inputItems(TagPrefix.lens, GTMaterials.Ruby, 2)
                .inputItems(TagPrefix.plate, GTMaterials.StainlessSteel, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(288))
                .outputItems(MeteorBlocks.EMITTER.get().asItem(), 2)
                .duration(400).EUt(GTValues.VA[GTValues.HV])
                .save(out);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(id("meteor_platform"))
                .inputItems(GTMachines.HULL[GTValues.HV])
                .inputItems(GTItems.SENSOR_HV, 2)
                .inputItems(MeteorBlocks.TRACTOR.get().asItem(), 2)
                .inputItems(MeteorBlocks.EMITTER.get().asItem(), 4)
                .inputItems(slate, 4)
                .inputFluids(FluidIngredient.of(BLOOD, 16000))
                .outputItems(MeteorMachines.PLATFORM)
                .duration(600).EUt(GTValues.VA[GTValues.HV])
                .save(out);
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(com.gtextras.gt.ExtrasIds.NAMESPACE, name);
    }
}
