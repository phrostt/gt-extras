package com.gtextras.gt.steam;

import com.gtextras.gt.ExtrasIds;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class SteamBlocks {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ExtrasIds.NAMESPACE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ExtrasIds.NAMESPACE);

    /** Ones in a row join into one long cylinder. */
    public static final RegistryObject<Block> HYDRAULIC = BLOCKS.register("hydraulic_casing",
            () -> new HydraulicCasingBlock(BlockBehaviour.Properties.of().strength(1, 10).sound(SoundType.METAL)));

    static {
        ExtrasIds.own(ITEMS.register("hydraulic_casing", () -> new BlockItem(HYDRAULIC.get(), new Item.Properties())));
    }

    private SteamBlocks() {}

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
