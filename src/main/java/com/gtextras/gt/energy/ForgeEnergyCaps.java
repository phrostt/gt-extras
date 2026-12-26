package com.gtextras.gt.energy;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;

import com.gtextras.GTExtras;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.AttachCapabilitiesEvent;

/** Lets pipes and cables of other mods take energy out of a dynamo too. */
public final class ForgeEnergyCaps {

    private static final ResourceLocation ID = new ResourceLocation(GTExtras.MOD_ID, "fe_dynamo");

    private ForgeEnergyCaps() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, ForgeEnergyCaps::attach);
    }

    private static void attach(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof MetaMachineBlockEntity be) event.addCapability(ID, new Provider(be));
    }

    private static final class Provider implements ICapabilityProvider {

        private final MetaMachineBlockEntity be;
        private LazyOptional<IEnergyStorage> storage;

        private Provider(MetaMachineBlockEntity be) {
            this.be = be;
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
            if (cap != ForgeCapabilities.ENERGY || !(be.getMetaMachine() instanceof ForgeEnergyDynamoMachine dynamo)) return LazyOptional.empty();
            if (storage == null) storage = LazyOptional.of(dynamo::container);
            return storage.cast();
        }
    }
}
