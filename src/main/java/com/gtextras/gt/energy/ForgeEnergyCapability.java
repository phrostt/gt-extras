package com.gtextras.gt.energy;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeCapabilityHolder;
import com.gregtechceu.gtceu.api.capability.recipe.IRecipeHandler;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.content.ContentModifier;
import com.gregtechceu.gtceu.api.recipe.content.SerializerLong;

import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.network.chat.Component;

import org.apache.commons.lang3.mutable.MutableInt;

import java.util.List;

/** Forge Energy that a recipe makes, either every tick or all at once when it finishes. */
public final class ForgeEnergyCapability extends RecipeCapability<Long> {

    public static final ForgeEnergyCapability CAP = new ForgeEnergyCapability();

    private ForgeEnergyCapability() {
        super("fe", 0xFFE0432A, false, 28, SerializerLong.INSTANCE);
    }

    @Override
    public Long copyInner(Long content) {
        return content;
    }

    @Override
    public Long copyWithModifier(Long content, ContentModifier modifier) {
        return modifier.apply(content.longValue());
    }

    /** All of this energy in a list of contents. */
    public static long sum(List<Content> contents) {
        long total = 0;
        if (contents != null) for (Content content : contents) if (content.getContent() instanceof Number amount) total += amount.longValue();
        return total;
    }

    /** What a recipe makes every tick. */
    public static long perTick(GTRecipe recipe) {
        return recipe == null ? 0 : sum(recipe.tickOutputs.get(CAP));
    }

    @Override
    public int limitMaxParallelByOutput(IRecipeCapabilityHolder holder, GTRecipe recipe, int multiplier, boolean tick) {
        long each = sum((tick ? recipe.tickOutputs : recipe.outputs).get(this));
        if (each <= 0 || !holder.hasCapabilityProxies()) return multiplier;
        long room = 0;
        for (IRecipeHandler<?> handler : holder.getCapabilitiesFlat(IO.OUT, this)) {
            if (handler instanceof ForgeEnergyContainer container) room += tick ? container.rate() : container.capacity() - container.stored();
        }
        return (int) Math.max(1, Math.min(multiplier, room / each));
    }

    @Override
    public void addXEIInfo(WidgetGroup group, int xOffset, GTRecipe recipe, List<Content> contents, boolean perTick, boolean isInput, MutableInt yOffset) {
        long amount = sum(contents);
        if (isInput || amount <= 0) return;
        String text = Component.translatable(perTick ? "gtextras.recipe.fe_tick" : "gtextras.recipe.fe_total", String.format("%,d", amount)).getString();
        group.addWidget(new LabelWidget(3 - xOffset, yOffset.addAndGet(10), text));
        if (perTick) group.addWidget(new LabelWidget(3 - xOffset, yOffset.addAndGet(10), tierFor(amount)));
    }

    /** The lowest dynamo of each size that keeps up with this much energy a tick, biggest voltage first. */
    private static String tierFor(long amount) {
        StringBuilder out = new StringBuilder();
        int last = Integer.MAX_VALUE;
        for (int amps : new int[] { 1, 4, 16 }) {
            for (int tier = GTValues.LV; tier < GTValues.VN.length; tier++) {
                if ((long) ForgeEnergyContainer.rateFor(tier) * amps < amount) continue;
                if (tier < last) out.append(out.length() == 0 ? "" : " / ").append(GTValues.VNF[tier]).append("\u00a7r ").append(amps).append('A');
                last = tier;
                break;
            }
        }
        return out.length() == 0 ? GTValues.VNF[GTValues.MAX] : out.toString();
    }
}
