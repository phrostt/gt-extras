package com.gtextras.gt.steam;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.predicates.SimplePredicate;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import com.gtextras.gt.GTExtrasGT;
import com.gtextras.gt.fx.MachineEffects;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Predicate;

/** Multiblocks of bronze and bricks that run the recipes of GregTech's own machines on steam. */
public final class SteamMachines {

    private SteamMachines() {}

    public static void init() {
        // shapes: start
        multi("large_bronze_blender", GTRecipeTypes.MIXER_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("   BBB ", "   BBB ", "   CCC ", "       ", "       ", "       ")
                .aisle("BBBBBBB", "B BB BB", "B C   C", "       ", "       ", "   CCC ")
                .aisle("BBBBBBB", "BBB F B", "B C P C", "B   P  ", "B   P  ", "CCCCXC ")
                .aisle("BBBBBBB", "B BB BB", "B C   C", "       ", "       ", "   CCC ")
                .aisle("   BBB ", "   BKB ", "   CCC ", "       ", "       ", "       ")
                .where('K', controller(definition))
                .where('C', casing(8, 2, 2))
                .where('B', block("minecraft:bricks"))
                .where('F', block("gtceu:bronze_frame"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        multi("large_bronze_hydraulic_press", GTRecipeTypes.COMPRESSOR_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("BBBBB    ", "F   F    ", "F   F    ", "F   F    ", "F   F    ", "B   B    ", "         ", "         ",
                        "         ")
                .aisle("BBBBB BBB", " CCC  BBB", "      BBB", " CCC  BBB", "      BBB", "CCCCC BBB", "  B   BBB", "      BBB",
                        "       C ")
                .aisle("BBBBBBBBB", " CCC  BBB", "      BHB", " CCC  BHB", "  P   BHB", "CCXCC BHB", " BPB  B B", "  PPPPP B",
                        "      CXC")
                .aisle("BBBBB BBB", " CCC  BBB", "         ", " CCC     ", "         ", "CCCCC    ", "  B      ", "         ",
                        "         ")
                .aisle("BCKCB    ", "F   F    ", "F   F    ", "F   F    ", "F   F    ", "B   B    ", "         ", "         ",
                        "         ")
                .where('K', controller(definition))
                .where('C', casing(22, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('F', block("gtceu:bronze_frame"))
                .where('H', cylinder(Direction.Axis.Y))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_stamp_mill", GTRecipeTypes.FORGE_HAMMER_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("  CCCCC  ", "         ", "         ", "         ", "         ", "         ", "         ", "         ",
                        "         ", "         ")
                .aisle("BBBBBBBBB", " B     B ", " B     B ", "  C   C  ", "  C I C  ", "   BBB   ", "    B    ", "         ",
                        "         ", "         ")
                .aisle("BBBBBBBBB", " B  A  B ", " B     B ", " BC   CB ", "  CIIIC  ", "  CCHCC  ", "   BHB   ", "   PHP   ",
                        "   PHP   ", "   CXC   ")
                .aisle("BBBBBBBBB", " B     B ", " B     B ", "  C   C  ", "  C I C  ", "   B B   ", "         ", "         ",
                        "         ", "         ")
                .aisle("  CCKCC  ", "         ", "         ", "         ", "         ", "         ", "         ", "         ",
                        "         ", "         ")
                .where('K', controller(definition))
                .where('C', casing(12, 0, 0))
                .where('A', any("minecraft:anvil", "minecraft:chipped_anvil", "minecraft:damaged_anvil"))
                .where('B', block("minecraft:bricks"))
                .where('H', cylinder(Direction.Axis.Y))
                .where('I', block("create:industrial_iron_block"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_crucible", GTRecipeTypes.ALLOY_SMELTER_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("   BBBBB   ", "           ", "           ", "           ", "           ", "           ", "           ")
                .aisle("BBBBBBBBBBB", " B       B ", "           ", "           ", "    III    ", "    III    ", "    CCC    ")
                .aisle("BBBBBBBBBBB", "BB   D   BB", "BB       BB", "     I     ", "   IIIII   ", "   IJJJI   ", "   C   C   ")
                .aisle("BBBBBBBBBBB", "BB  DXD  BB", "BB       BB", "BB  III  BB", " B IIIII B ", " XPIJJJIPX ", " C C   C C ")
                .aisle("BBBBBBBBBBB", "BB   D   BB", "BB       BB", "     I     ", "   IIIII   ", "   IJJJI   ", "   C   C   ")
                .aisle("BBBBBBBBBBB", " B       B ", "           ", "           ", "    III    ", "    IJI    ", "    C C    ")
                .aisle("   CCCCC   ", "           ", "           ", "           ", "     I     ", "    III    ", "           ")
                .aisle("   CCKCC   ", "           ", "           ", "           ", "           ", "           ", "           ")
                .where('K', controller(definition))
                .where('C', casing(7, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('D', block("gtceu:bronze_firebox_casing"))
                .where('I', block("create:industrial_iron_block"))
                .where('J', fluid(FluidTags.LAVA, Blocks.LAVA))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_separator", GTRecipeTypes.CENTRIFUGE_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("BBBBBB ", "       ", " ICCI  ", " ICCI  ", " ICCI  ", "       ")
                .aisle("BBBBBB ", "BICCIB ", " CCCC  ", " C  C  ", " CCCC  ", " ICCI  ")
                .aisle("BBBBBB ", "BICCIB ", "BC  CB ", "XC  CXY", "PC  C  ", "QICCI  ")
                .aisle("BBBBBB ", "BICCIB ", " CCCC  ", " C  C  ", " CCCC  ", " ICCI  ")
                .aisle("BCKCCB ", "       ", " ICCI  ", " ICCI  ", " ICCI  ", "       ")
                .where('K', controller(definition))
                .where('C', casing(38, 2, 4))
                .where('B', block("minecraft:bricks"))
                .where('I', block("create:industrial_iron_block"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('Q', any("minecraft:cauldron", "minecraft:water_cauldron"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where('Y', along("create:flywheel", Direction.Axis.X))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_sluice", GTRecipeTypes.ORE_WASHER_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("BBBBB", "BCCCB", "F   F", "F   F", "BBBBB", " CCC ", " III ", " UUU ", "     ")
                .aisle("BBBBB", "CWWWC", "     ", "     ", "BBBBB", "C   C", "I   I", "UUUUU", "  U  ")
                .aisle("BBBBB", "CWWWC", "  P  ", "  P  ", "BBXBB", "C   C", "I   I", "UUUUU", " UUU ")
                .aisle("BBBBB", "CWWWC", "     ", "     ", "BBBBB", "C   C", "I   I", "UUUUU", "  U  ")
                .aisle("BBBBB", "BCKCB", "F   F", "F   F", "BBBBB", " CCC ", " III ", " UUU ", "     ")
                .where('K', controller(definition))
                .where('C', casing(8, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('F', block("gtceu:bronze_frame"))
                .where('I', block("create:industrial_iron_block"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('U', shingles())
                .where('W', fluid(FluidTags.WATER, Blocks.WATER))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_alembic", GTRecipeTypes.EXTRACTOR_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle(" BBB     ", " BBB     ", " CCC     ", " UUU     ", "         ", "         ", "         ", "         ")
                .aisle("BBBBBBBBB", "BBBBB BBB", "C   C CCC", "U   U BBB", " UUU     ", "  U      ", "         ", "         ")
                .aisle("BBBBBBBBB", "BBBBB BBB", "C   C CCC", "U   U BPB", " UUU   P ", " UUU   P ", "  P    P ", "  XPPPPX ")
                .aisle("BBBBCCCBB", "BBBBB BBB", "C   C CCC", "U   U BBB", " UUU     ", "  U      ", "         ", "         ")
                .aisle(" BDBCKC  ", " BDB     ", " CCC     ", " UUU     ", "         ", "         ", "         ", "         ")
                .where('K', controller(definition))
                .where('C', casing(11, 0, 2))
                .where('B', block("minecraft:bricks"))
                .where('D', block("gtceu:bronze_firebox_casing"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('U', shingles())
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_drawing_bench", GTRecipeTypes.WIREMILL_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("BCCCCB", " B  C ", " C  C ", "    B ")
                .aisle("BBBBBB", "    CB", " Y LXP", "    B ")
                .aisle("BCCKCB", " B  C ", " C  C ", "    B ")
                .where('K', controller(definition))
                .where('C', casing(1, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('L', along("minecraft:chain", Direction.Axis.X))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where('Y', along("create:flywheel", Direction.Axis.Z))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_rolling_mill", GTRecipeTypes.BENDER_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle("BCCCCCB ", "B     B ", "B CCC B ", "B     B ", "        ")
                .aisle("BBBBBBB ", "BIIIIIBO", "B CCC B ", "BIIIIIBO", "BHHHH X ")
                .aisle("BCCKCCB ", "B     B ", "B CCC B ", "B     B ", "        ")
                .where('K', controller(definition))
                .where('C', casing(3, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('H', cylinder(Direction.Axis.X))
                .where('I', block("create:industrial_iron_block"))
                .where('O', along("create:large_cogwheel", Direction.Axis.X))
                .where('X', block("gtceu:bronze_gearbox"))
                .where(' ', Predicates.any()).build());

        withCreate("large_bronze_turning_mill", GTRecipeTypes.LATHE_RECIPES, definition -> FactoryBlockPattern.start()
                .aisle(" BBBBBBB", " BBCCCC ", " CC     ", "        ")
                .aisle(" BBBBBBB", " BB   BB", "YXCIIICP", " BB   B ")
                .aisle(" BCCKCCB", " BBCCCC ", " CC  F  ", "        ")
                .where('K', controller(definition))
                .where('C', casing(3, 0, 0))
                .where('B', block("minecraft:bricks"))
                .where('F', block("gtceu:bronze_frame"))
                .where('I', block("create:industrial_iron_block"))
                .where('P', block("gtceu:bronze_pipe_casing"))
                .where('X', block("gtceu:bronze_gearbox"))
                .where('Y', along("create:flywheel", Direction.Axis.X))
                .where(' ', Predicates.any()).build());
        // shapes: end
        MachineEffects.create("gtceu:large_bronze_hydraulic_press", 2, 0, 4)
                .piston(7, 5.5, 2, 7, 7.48, 2, 0.3, 0xC3CDD3).to(0x7F8A93).yaw(60);
        MachineEffects.create("gtceu:large_bronze_stamp_mill", 4, 0, 4)
                .piston(4, 3.5, 2, 4, 1.52, 2, 0.26, 0xC3CDD3).to(0x7F8A93).taper(0.44).width(0.6).mode("strike").speed(1.4).yaw(60)
                .sound("minecraft:block.anvil.land");
        MachineEffects.create("gtceu:large_bronze_rolling_mill", 3, 0, 2)
                .piston(4.5, 4, 1, 5.48, 4, 1, 0.3, 0xC3CDD3).to(0x7F8A93).yaw(60);
    }

    /** A machine built with blocks of Create, which is left out without that mod. */
    private static void withCreate(String id, GTRecipeType recipes, Function<MultiblockMachineDefinition, BlockPattern> pattern) {
        if (ModList.get().isLoaded("create")) multi(id, recipes, pattern);
    }

    private static void multi(String id, GTRecipeType recipes, Function<MultiblockMachineDefinition, BlockPattern> pattern) {
        GTExtrasGT.REGISTRATE.multiblock(id, id.equals("large_bronze_sluice") ? SluiceMachine::new : SteamMultiMachine::new)
                .rotationState(RotationState.NON_Y_AXIS)
                .allowExtendedFacing(false)
                .recipeType(recipes)
                .recipeModifier(SteamMultiMachine::modify, true)
                .appearanceBlock(GTBlocks.CASING_BRONZE_BRICKS)
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Component.translatable("gtceu." + id + ".tooltip.0"));
                    lines.add(Component.translatable("gtceu." + id + ".tooltip.1"));
                    lines.add(Component.translatable("gtceu.steam_multi.bronze"));
                    lines.add(Component.translatable("gtceu.steam_multi.parallel", number(SteamMultiMachine.speed())));
                })
                .pattern(pattern)
                .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_bronze_plated_bricks"),
                        GTCEu.id("block/machines/" + recipes.registryName.getPath()))
                .register();
    }

    private static String number(double value) {
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }

    private static TraceabilityPredicate controller(MultiblockMachineDefinition definition) {
        return Predicates.controller(Predicates.blocks(definition.getBlock()));
    }

    /** Bronze bricks, or the hatches and buses in their place. */
    private static TraceabilityPredicate casing(int least, int fluidsIn, int fluidsOut) {
        TraceabilityPredicate casing = Predicates.blocks(GTBlocks.CASING_BRONZE_BRICKS.get()).setMinGlobalLimited(least)
                .or(Predicates.abilities(PartAbility.STEAM).setExactLimit(1))
                .or(Predicates.abilities(PartAbility.STEAM_IMPORT_ITEMS).setMaxGlobalLimited(2).setPreviewCount(1))
                .or(Predicates.abilities(PartAbility.STEAM_EXPORT_ITEMS).setMaxGlobalLimited(2).setPreviewCount(1));
        if (fluidsIn > 0) casing = casing.or(Predicates.abilities(PartAbility.IMPORT_FLUIDS).setMaxGlobalLimited(fluidsIn).setPreviewCount(1));
        if (fluidsOut > 0) casing = casing.or(Predicates.abilities(PartAbility.EXPORT_FLUIDS).setMaxGlobalLimited(fluidsOut).setPreviewCount(1));
        return casing;
    }

    private static Block find(String id) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
    }

    private static TraceabilityPredicate block(String id) {
        return Predicates.blocks(find(id));
    }

    private static TraceabilityPredicate any(String... ids) {
        return Predicates.blocks(Arrays.stream(ids).map(SteamMachines::find).toArray(Block[]::new));
    }

    /** Copper shingles in every colour they turn, waxed or not. */
    private static TraceabilityPredicate shingles() {
        return any("create:copper_shingles", "create:exposed_copper_shingles", "create:weathered_copper_shingles", "create:oxidized_copper_shingles",
                "create:waxed_copper_shingles", "create:waxed_exposed_copper_shingles", "create:waxed_weathered_copper_shingles", "create:waxed_oxidized_copper_shingles");
    }

    /** Takes the block any way it is turned, and shows it along this axis in the preview. */
    private static TraceabilityPredicate along(String id, Direction.Axis axis) {
        Block block = find(id);
        return shown(state -> state.is(block), block.defaultBlockState().trySetValue(BlockStateProperties.AXIS, axis));
    }

    private static TraceabilityPredicate cylinder(Direction.Axis axis) {
        Block block = SteamBlocks.HYDRAULIC.get();
        return shown(state -> state.is(block), block.defaultBlockState().setValue(HydraulicCasingBlock.AXIS, axis).setValue(HydraulicCasingBlock.PART, HydraulicCasingBlock.Part.MIDDLE));
    }

    /** A full block of a liquid. */
    private static TraceabilityPredicate fluid(TagKey<Fluid> tag, Block block) {
        return shown(state -> state.getFluidState().is(tag) && state.getFluidState().isSource(), block.defaultBlockState());
    }

    private static TraceabilityPredicate shown(Predicate<BlockState> test, BlockState state) {
        return new TraceabilityPredicate(new SimplePredicate(world -> test.test(world.getBlockState()), () -> new BlockInfo[] { BlockInfo.fromBlockState(state) }));
    }
}
