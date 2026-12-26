package com.gtextras.gt.stage;

import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

public final class StageRuntime {

    private StageRuntime() {
    }

    public static int multiplier(GTRecipe recipe) {
        int a = Math.max(1, recipe.parallels);
        int b = Math.max(1, recipe.batchParallels);
        return a * b;
    }

    public static GTRecipe payout(List<String> specs, int multiplier) {
        if (specs == null || specs.isEmpty()) {
            return null;
        }
        GTRecipeBuilder builder = GTRecipeBuilder.ofRaw();
        boolean any = false;
        for (String spec : specs) {
            if (StageData.isFluid(spec)) {
                FluidStack fluid = StageData.fluid(spec, multiplier);
                if (!fluid.isEmpty()) {
                    builder.outputFluids(fluid);
                    any = true;
                }
            } else {
                ItemStack stack = StageData.item(spec, multiplier);
                if (!stack.isEmpty()) {
                    builder.outputItems(stack);
                    any = true;
                }
            }
        }
        return any ? builder.buildRawRecipe() : null;
    }

    private static final int NAME_LIMIT = 26;

    public static List<String> lines(ListTag stages) {
        List<String> out = new ArrayList<>();
        boolean detail = false;
        for (int i = 0; i < stages.size(); i++) {
            CompoundTag stage = stages.getCompound(i);
            if (!StageData.specs(stage, "fail").isEmpty()
                    || (i < stages.size() - 1 && !StageData.specs(stage, "success").isEmpty())) {
                detail = true;
            }
        }
        for (int i = 0; i < stages.size(); i++) {
            CompoundTag stage = stages.getCompound(i);
            double chance = stage.getDouble("chance");
            boolean repeat = stage.getBoolean("repeat");
            String text = "Stage " + (i + 1) + ": " + number(chance) + "%%";
            if (chance < 100) {
                text += repeat ? ", retries on fail" : ", ends on fail";
            }
            out.add(text);
            if (detail) {
                addItems(out, "  Gives ", StageData.specs(stage, "success"));
                if (!repeat && chance < 100) {
                    addItems(out, "  Fail: ", StageData.specs(stage, "fail"));
                }
            }
        }
        return out;
    }

    public static double averageTries(ListTag stages) {
        double reach = 1.0;
        double tries = 0;
        for (int i = 0; i < stages.size(); i++) {
            CompoundTag stage = stages.getCompound(i);
            double p = stage.getDouble("chance") / 100.0;
            if (stage.getBoolean("repeat")) {
                if (p <= 0) {
                    return -1;
                }
                tries += reach / p;
            } else {
                tries += reach;
                reach *= p;
            }
        }
        return tries;
    }

    private static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((long) value) : String.valueOf(value);
    }

    private static void addItems(List<String> out, String prefix, List<String> specs) {
        for (String spec : specs) {
            out.add(prefix + name(spec));
        }
    }

    private static String name(String spec) {
        String text;
        if (StageData.isFluid(spec)) {
            FluidStack fluid = StageData.fluid(spec, 1);
            text = StageData.amount(spec) + " mB " + (fluid.isEmpty() ? StageData.id(spec) : fluid.getDisplayName().getString());
        } else {
            ItemStack stack = StageData.item(spec, 1);
            int count = StageData.amount(spec);
            text = (count > 1 ? count + "x " : "") + (stack.isEmpty() ? StageData.id(spec) : stack.getHoverName().getString());
        }
        text = text.length() > NAME_LIMIT ? text.substring(0, NAME_LIMIT - 2).trim() + ".." : text;
        return text.replace("%", "%%");
    }
}
