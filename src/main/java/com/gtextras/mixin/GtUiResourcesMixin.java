package com.gtextras.mixin;

import com.gregtechceu.gtceu.api.recipe.ui.GTRecipeTypeUI;
import com.gtextras.load.JeiIndexing;
import com.lowdragmc.lowdraglib.gui.editor.data.Resources;

import net.minecraft.nbt.CompoundTag;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** While JEI indexes, a machine's saved screen textures are read once instead of once per recipe. */
@Mixin(value = GTRecipeTypeUI.class, remap = false)
public class GtUiResourcesMixin {
    @Unique
    private CompoundTag gtextras$readFrom;
    @Unique
    private Resources gtextras$read;

    @Redirect(method = "lambda$createEditableUITemplate$0", at = @At(value = "INVOKE", target = "Lcom/lowdragmc/lowdraglib/gui/editor/data/Resources;fromNBT(Lnet/minecraft/nbt/CompoundTag;)Lcom/lowdragmc/lowdraglib/gui/editor/data/Resources;"), require = 0)
    private Resources gtextras$readOnce(CompoundTag tag) {
        if (!JeiIndexing.active()) return Resources.fromNBT(tag);
        if (gtextras$read == null || gtextras$readFrom != tag) {
            gtextras$read = Resources.fromNBT(tag);
            gtextras$readFrom = tag;
        }
        return gtextras$read;
    }
}
