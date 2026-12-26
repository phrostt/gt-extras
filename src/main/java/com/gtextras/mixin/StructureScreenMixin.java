package com.gtextras.mixin;

import com.gtextras.gt.build.StructureScreen;

import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import net.minecraft.network.chat.Component;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Every multiblock's screen says no more than "Invalid structure". This adds what is wrong, and a button that shows where. */
@Mixin(value = ComponentPanelWidget.class, remap = false)
public abstract class StructureScreenMixin {

    @Redirect(method = { "initWidget", "detectAndSendChanges" }, at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V"),
            remap = false)
    private void gtextras$tellWhy(Consumer<Object> source, Object text) {
        source.accept(text);
        @SuppressWarnings("unchecked")
        List<Component> lines = (List<Component>) text;
        StructureScreen.explain(((Widget) (Object) this).getGui(), lines);
    }

    @Redirect(method = "handleClientAction", at = @At(value = "INVOKE", target = "Ljava/util/function/BiConsumer;accept(Ljava/lang/Object;Ljava/lang/Object;)V"),
            remap = false)
    private void gtextras$showWhere(BiConsumer<Object, Object> handler, Object data, Object click) {
        if (!StructureScreen.click(((Widget) (Object) this).getGui(), String.valueOf(data))) handler.accept(data, click);
    }
}
