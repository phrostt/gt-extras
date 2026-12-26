package com.gtextras.gt.meteor;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gtextras.gt.ExtrasAbilities;
import com.gtextras.gt.GTExtrasGT;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.stream.IntStream;
import java.util.stream.Stream;

/** The Meteor Platform: a round pad on four legs, built around the whole Mark of the Falling Tower ritual. */
public final class MeteorMachines {

    private static final int TOOLTIPS = 5;
    private static final int CASINGS = 119;
    /** With the other limits below, at most 15 casings can be swapped for hatches and buses. */
    private static final int MAX_OUTPUT_BUSES = 10;

    public static MultiblockMachineDefinition PLATFORM;

    private MeteorMachines() {}

    public static void init() {
        PLATFORM = GTExtrasGT.REGISTRATE.multiblock("meteor_platform", MeteorPlatformMachine::new)
                .langValue("Meteor Platform")
                .rotationState(RotationState.NON_Y_AXIS)
                .allowExtendedFacing(false)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .noRecipeModifier()
                .appearanceBlock(GTBlocks.CASING_STAINLESS_CLEAN)
                .tooltips(IntStream.range(0, TOOLTIPS).mapToObj(i -> Component
                        .translatable("gtextras.meteor.platform.tooltip." + i).withStyle(ChatFormatting.GRAY))
                        .toArray(Component[]::new))
                .pattern(definition -> FactoryBlockPattern.start()
                        .aisle("        G        ", "        G        ", "                 ", "                 ",
                                "                 ", "                 ", "                 ", "                 ",
                                "                 ")
                        .aisle("                 ", "        G        ", "        R        ", "                 ",
                                "                 ", "                 ", "      CCCCC      ", "      CCCCC      ",
                                "        E        ")
                        .aisle("        G        ", "                 ", "        R        ", "        W        ",
                                "                 ", "                 ", "    CCSSSSSCC    ", "    CC     CC    ",
                                "     E     E     ")
                        .aisle("   CCD  G  DCC   ", "   CC       CC   ", "   C         C   ", "   C    W    C   ",
                                "   C    A    C   ", "   CF       FC   ", "   CSSSSSSSSSC   ", "   C         C   ",
                                "   E         E   ")
                        .aisle("   CD A G A DC   ", "   C         C   ", "                 ", "                 ",
                                "      WAAAW      ", "   FF       FF   ", "  CSSSSSSSSSSSC  ", "  C           C  ",
                                "                 ")
                        .aisle("   D   A A   D   ", "                 ", "                 ", "                 ",
                                "     RR   RR     ", "                 ", "  CSSSSSSSSSSSC  ", "  C           C  ",
                                "  E           E  ")
                        .aisle("    A   R   A    ", "                 ", "                 ", "                 ",
                                "    WR     RW    ", "                 ", " CSSSSSSSSSSSSSC ", " C             C ",
                                "                 ")
                        .aisle("     A     A     ", "                 ", "                 ", "                 ",
                                "    A       A    ", "                 ", " CSSSSSTTTSSSSSC ", " C             C ",
                                "                 ")
                        .aisle("G GGG R M R GGG G", "GG             GG", " RR           RR ", "  WW         WW  ",
                                "   AA       AA   ", "                 ", " CSSSSSTTTSSSSSC ", " C             C ",
                                " E             E ")
                        .aisle("     A     A     ", "                 ", "                 ", "                 ",
                                "    A       A    ", "                 ", " CSSSSSTTTSSSSSC ", " C             C ",
                                "                 ")
                        .aisle("    A   R   A    ", "                 ", "                 ", "                 ",
                                "    WR     RW    ", "                 ", " CSSSSSSSSSSSSSC ", " C             C ",
                                "                 ")
                        .aisle("   D   A A   D   ", "                 ", "                 ", "                 ",
                                "     RR   RR     ", "                 ", "  CSSSSSSSSSSSC  ", "  C           C  ",
                                "  E           E  ")
                        .aisle("   CD A G A DC   ", "   C         C   ", "                 ", "                 ",
                                "      WAAAW      ", "   FF       FF   ", "  CSSSSSSSSSSSC  ", "  C           C  ",
                                "                 ")
                        .aisle("   CCD  G  DCC   ", "   CC       CK   ", "   C         C   ", "   C    W    C   ",
                                "   C    A    C   ", "   CF       FC   ", "   CSSSSSSSSSC   ", "   C         C   ",
                                "   E         E   ")
                        .aisle("        G        ", "                 ", "        R        ", "        W        ",
                                "                 ", "                 ", "    CCSSSSSCC    ", "    CC     CC    ",
                                "     E     E     ")
                        .aisle("                 ", "        G        ", "        R        ", "                 ",
                                "                 ", "                 ", "      CCCCC      ", "      CCCCC      ",
                                "        E        ")
                        .aisle("        G        ", "        G        ", "                 ", "                 ",
                                "                 ", "                 ", "                 ", "                 ",
                                "                 ")
                        .where('K', Predicates.controller(Predicates.blocks(definition.getBlock())))
                        // No minimum for the casing: the terminal fills spare spots with the part that has the lowest one.
                        .where('C', Predicates.blocks(GTBlocks.CASING_STAINLESS_CLEAN.get())
                                .setMaxGlobalLimited(CASINGS)
                                .or(Predicates.abilities(PartAbility.MAINTENANCE).setExactLimit(1))
                                .or(hvFirst(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1)
                                        .setMaxGlobalLimited(2).setPreviewCount(1))
                                .or(Predicates.machines(GTMachines.ITEM_IMPORT_BUS[GTValues.ULV]).setExactLimit(1))
                                .or(Predicates.abilities(ExtrasAbilities.ORB_HOLDER).setExactLimit(1))
                                .or(hvFirst(PartAbility.EXPORT_ITEMS).setMinGlobalLimited(1)
                                        .setMaxGlobalLimited(MAX_OUTPUT_BUSES).setPreviewCount(1)))
                        .where('S', Predicates.blocks(GTBlocks.CASING_STEEL_SOLID.get()))
                        .where('T', Predicates.blocks(MeteorBlocks.TRACTOR.get()))
                        .where('E', Predicates.blocks(MeteorBlocks.EMITTER.get()))
                        .where('F', Predicates.frames(GTMaterials.StainlessSteel))
                        .where('M', stone("master"))
                        .where('A', stone("air"))
                        .where('R', stone("fire"))
                        .where('W', stone("water"))
                        .where('G', stone("earth"))
                        .where('D', stone("dusk"))
                        .where(' ', Predicates.any())
                        .build())
                .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_clean_stainless_steel"),
                        GTCEu.id("block/multiblock/large_miner"))
                .register();
    }

    /** Every tier is allowed; HV is listed first because the terminal and the JEI preview use the first block. */
    private static TraceabilityPredicate hvFirst(PartAbility ability) {
        return Predicates.blocks(Stream.concat(ability.getBlocks(GTValues.HV).stream(), ability.getAllBlocks().stream())
                .distinct().toArray(Block[]::new));
    }

    private static TraceabilityPredicate stone(String type) {
        return Predicates.blocks(ForgeRegistries.BLOCKS.getValue(new ResourceLocation("bloodmagic", type + "ritualstone")));
    }
}
