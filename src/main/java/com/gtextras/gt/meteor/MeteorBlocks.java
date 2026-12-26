package com.gtextras.gt.meteor;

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

public final class MeteorBlocks {

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ExtrasIds.NAMESPACE);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ExtrasIds.NAMESPACE);

    public static final RegistryObject<Block> TRACTOR = BLOCKS.register("tractor_beam_casing",
            () -> new Block(metal().lightLevel(state -> 5)));
    public static final RegistryObject<Block> EMITTER = BLOCKS.register("mining_beam_emitter",
            () -> new MiningBeamEmitterBlock(metal().lightLevel(state -> 9).noOcclusion()));

    static {
        ExtrasIds.own(ITEMS.register("tractor_beam_casing", () -> new BlockItem(TRACTOR.get(), new Item.Properties())));
        ExtrasIds.own(ITEMS.register("mining_beam_emitter", () -> new BlockItem(EMITTER.get(), new Item.Properties())));
    }

    private MeteorBlocks() {}

    private static BlockBehaviour.Properties metal() {
        return BlockBehaviour.Properties.of().strength(5f, 10f).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
