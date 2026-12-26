package com.gtextras;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeDecorator;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * EMI side: draws the required coil and the research data item as extra slots
 * in the strip CoilRecipeSizeMixin pads onto every GregTech recipe card. What
 * to draw is decided by {@link CoilInfo}, shared with the JEI integration.
 */
public class CoilDecorator implements EmiRecipeDecorator {

    @Override
    public void decorateRecipe(EmiRecipe recipe, WidgetHolder widgets) {
        CoilConfig config = CoilConfig.get();
        if (!config.enabled) {
            return;
        }

        ResourceLocation category = recipe.getCategory().getId();
        Object backing = EmiRecipeData.backingRecipeOf(recipe);
        CoilInfo.Result info = CoilInfo.resolve(config, category, backing);
        java.util.List<ExtraBadges.Badge> badges = ExtraBadges.of(config, backing);
        ExtraBadges.Badge circuit = ExtraBadges.circuitOf(config, backing);
        if (info == null && badges.isEmpty() && circuit == null && ExtraBadges.lineCount() == 0) {
            return;
        }
        boolean nativeCoil = info != null && info.hasCoil() && NativeLines.showsCoilText(backing);
        ExtraBadges.addCoilText(config.showText && !nativeCoil ? info : null, badges.isEmpty());
        java.util.List<ExtraBadges.TextLine> text = ExtraBadges.snapshotText();
        CoilInfo.Layout layout = CoilInfo.layout(config, category, backing, recipe.getDisplayWidth(), recipe.getDisplayHeight());

        for (int i = 0; i < badges.size(); i++) {
            ExtraBadges.Badge badge = badges.get(i);
            int cx = ExtraBadges.cellX(layout, i);
            int cy = ExtraBadges.cellY(layout, i);
            var slot = widgets.addSlot(EmiStack.of(badge.icon()), cx, cy).catalyst(true);
            for (Component line : badge.tooltip()) {
                slot.appendTooltip(line);
            }
            widgets.addDrawable(cx, cy, 18, 18, (g, mx, my, delta) -> ExtraBadges.drawAmount(g, badge, cx, cy));
        }
        if (!badges.isEmpty() || !text.isEmpty()) {
            widgets.addDrawable(layout.gridX(), layout.gridY() + ExtraBadges.TEXT_TOP, 170,
                    ExtraBadges.MAX_TEXT_LINES * ExtraBadges.LINE_H, (g, mx, my, delta) -> ExtraBadges.drawText(g, layout, text));
        }
        if (circuit != null) {
            var circuitSlot = widgets.addSlot(EmiStack.of(circuit.icon()), layout.circuitX(), layout.iconY())
                    .catalyst(true).drawBack(false);
            for (Component line : circuit.tooltip()) {
                circuitSlot.appendTooltip(line);
            }
        }
        if (info == null) {
            return;
        }

        if (info.hasResearch()) {
            ItemStack dataItem = info.research();
            var researchSlot = widgets.addSlot(EmiStack.of(dataItem), layout.dataX(), layout.iconY())
                    .catalyst(true).drawBack(false)
                    .appendTooltip(Component.translatable("gtextras.tooltip.research").withStyle(ChatFormatting.GOLD))
                    .appendTooltip(dataItem.getHoverName().copy().withStyle(ChatFormatting.GRAY));
            if (info.hasTarget()) {
                researchSlot.appendTooltip(Component.translatable("gtextras.tooltip.research_target")
                        .withStyle(ChatFormatting.GOLD));
                researchSlot.appendTooltip(info.target().getHoverName().copy().withStyle(ChatFormatting.GRAY));
            }
        }

        if (config.showText && !nativeCoil && info.hasCoil()) {
            widgets.addDrawable(layout.gridX(), layout.iconY(), 100, CoilInfo.SLOT_SIZE,
                    (g, mx, my, delta) -> ExtraBadges.drawCoil(g, layout, info));
        }

        if (info.hasCoil()) {
            CoilIndex.Coil coil = info.coil();
            java.util.List<dev.emi.emi.api.stack.EmiIngredient> options = new java.util.ArrayList<>();
            for (CoilIndex.Coil option : CoilIndex.allMatching(info.mode(), info.required())) {
                options.add(EmiStack.of(option.stack()));
            }
            if (options.isEmpty()) {
                options.add(EmiStack.of(coil.stack()));
            }
            widgets.addSlot(dev.emi.emi.api.stack.EmiIngredient.of(options), layout.iconX(), layout.iconY())
                    .catalyst(true).drawBack(false)
                    .appendTooltip(Component.translatable("gtextras.tooltip.requires", coil.name())
                            .withStyle(ChatFormatting.GOLD))
                    .appendTooltip(Component.translatable("gtextras.tooltip." + info.mode(), info.required())
                            .withStyle(ChatFormatting.GRAY));
        }
    }
}
