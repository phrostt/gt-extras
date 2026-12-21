package com.gtextras.gt.blood;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gtextras.gt.blood.BloodContainer;
import com.gtextras.gt.blood.OrbNetworks;
import com.gtextras.gt.trait.HatchConfig;
import com.lowdragmc.lowdraglib.misc.ItemStackTransfer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OrbBloodContainer
extends BloodContainer {
    private final ItemStackTransfer orbSlot = new ItemStackTransfer(1);

    public OrbBloodContainer(MetaMachine machine, int tier) {
        super(machine, IO.IN, tier, HatchConfig.storage("orb", tier), Math.max(1, HatchConfig.rate("orb", tier) * 10));
        this.orbSlot.setFilter(OrbNetworks::isBoundOrb);
        this.orbSlot.setOnContentsChanged(() -> ((MetaMachine)machine).markDirty());
    }

    public ItemStackTransfer orbSlot() {
        return this.orbSlot;
    }

    public ItemStack orb() {
        return this.orbSlot.getStackInSlot(0);
    }

    @Override
    protected void transferWithNeighbours() {
        super.transferWithNeighbours();
        Level level = this.machine.getLevel();
        if (level == null || level.isClientSide || this.stored <= 0) {
            return;
        }
        ItemStack orb = this.orb();
        if (!OrbNetworks.isBoundOrb(orb)) {
            return;
        }
        int filled = OrbNetworks.fill(orb, Math.min(this.stored, this.transferPerOperation));
        if (filled > 0) {
            this.setStored(this.stored - filled);
        }
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        tag.put("gtextras_orb", (Tag)this.orb().save(new CompoundTag()));
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        this.orbSlot.setStackInSlot(0, tag.contains("gtextras_orb") ? ItemStack.of((CompoundTag)tag.getCompound("gtextras_orb")) : ItemStack.EMPTY);
    }
}

