package com.gtextras.gt.ae2;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.api.transfer.item.CustomItemStackHandler;

import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.core.definitions.AEItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Two entangled singularities belong together through a number that AE2 gives them when its own explosion makes them. Machines
 * don't, so theirs would link nothing. Here every pair a machine makes gets its own number and its own slot.
 */
public final class EntangledPairs {

    private EntangledPairs() {}

    /** Takes the singularities out of a recipe's outputs, or gives an empty list when there are none. */
    public static List<Ingredient> take(List<Ingredient> outputs) {
        List<Ingredient> taken = new ArrayList<>(0);
        for (Iterator<Ingredient> it = outputs.iterator(); it.hasNext();) {
            Ingredient output = it.next();
            if (!(output instanceof SizedIngredient)) continue;
            ItemStack[] items = output.getItems();
            if (items.length == 0 || !AEItems.QUANTUM_ENTANGLED_SINGULARITY.isSameAs(items[0]) || QuantumBridgeBlockEntity.isValidEntangledSingularity(items[0])) continue;
            taken.add(output);
            it.remove();
        }
        return taken;
    }

    /** Puts them in the empty slots two by two. What finds no room stays in the list. */
    public static void store(List<Ingredient> singularities, CustomItemStackHandler slots, boolean simulate) {
        Runnable changed = slots.getOnContentsChanged();
        slots.setOnContentsChanged(() -> {});
        boolean stored = false;
        int slot = 0;
        for (Iterator<Ingredient> it = singularities.iterator(); it.hasNext();) {
            SizedIngredient output = (SizedIngredient) it.next();
            int left = output.getAmount();
            for (; left > 0 && slot < slots.getSlots(); slot++) {
                if (!slots.getStackInSlot(slot).isEmpty()) continue;
                ItemStack pair = output.getItems()[0].copyWithCount(Math.min(2, left));
                if (!simulate) QuantumBridgeBlockEntity.assignFrequency(pair);
                int placed = pair.getCount() - slots.insertItem(slot, pair, simulate).getCount();
                left -= placed;
                stored |= placed > 0;
            }
            if (left <= 0) it.remove();
            else output.setAmount(left);
        }
        slots.setOnContentsChanged(changed);
        if (stored && !simulate) changed.run();
    }

    public static boolean concerns(IO io, IO handler, List<Ingredient> outputs) {
        return io == IO.OUT && handler == IO.OUT && !outputs.isEmpty();
    }
}
