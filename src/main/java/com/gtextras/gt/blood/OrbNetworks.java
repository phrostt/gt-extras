package com.gtextras.gt.blood;

import net.minecraft.world.item.ItemStack;
import wayoftime.bloodmagic.common.item.BloodOrb;
import wayoftime.bloodmagic.common.item.IBindable;
import wayoftime.bloodmagic.common.item.IBloodOrb;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

public final class OrbNetworks {
    private OrbNetworks() {
    }

    public static boolean isBoundOrb(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof IBloodOrb && stack.getItem() instanceof IBindable;
    }

    public static Binding binding(ItemStack stack) {
        if (!OrbNetworks.isBoundOrb(stack)) {
            return null;
        }
        Binding binding = ((IBindable)stack.getItem()).getBinding(stack);
        return binding == null || binding.getOwnerId() == null ? null : binding;
    }

    public static SoulNetwork network(ItemStack stack) {
        Binding binding = OrbNetworks.binding(stack);
        return binding == null ? null : NetworkHelper.getSoulNetwork((Binding)binding);
    }

    public static int capacity(ItemStack stack) {
        if (!OrbNetworks.isBoundOrb(stack)) {
            return 0;
        }
        BloodOrb orb = ((IBloodOrb)stack.getItem()).getOrb(stack);
        return orb == null ? 0 : orb.getCapacity();
    }

    public static int fill(ItemStack stack, int amount) {
        if (amount <= 0) {
            return 0;
        }
        SoulNetwork network = OrbNetworks.network(stack);
        int max = OrbNetworks.capacity(stack);
        if (network == null || max <= 0) {
            return 0;
        }
        int before = network.getCurrentEssence();
        if (before >= max) {
            return 0;
        }
        network.add(new SoulTicket(amount), max);
        return Math.max(0, network.getCurrentEssence() - before);
    }
}

