package com.gtextras.mixin.elementalcraft;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import sirttas.elementalcraft.api.element.storage.ElementStorageHelper;
import sirttas.elementalcraft.api.element.storage.IElementStorage;
import sirttas.elementalcraft.api.element.transfer.ElementTransfererHelper;
import sirttas.elementalcraft.block.pipe.ConnectionType;
import sirttas.elementalcraft.block.pipe.ElementPipeBlockEntity;

/** A pipe stayed connected to a neighbour that had been replaced by something without elements. Fixed in ElementalCraft 6.2.0. */
@Mixin(value = ElementPipeBlockEntity.class, remap = false)
public abstract class PipeConnectionMixin {
    @Shadow
    private boolean canInsertInStorage(IElementStorage storage, Direction face) {
        throw new AssertionError();
    }

    @Shadow
    private boolean canExtractFromStorage(IElementStorage storage, Direction face) {
        throw new AssertionError();
    }

    @Redirect(method = "lambda$refresh$2", at = @At(value = "INVOKE", target = "Lsirttas/elementalcraft/block/pipe/ElementPipeBlockEntity;getConnection(Lnet/minecraft/core/Direction;)Lsirttas/elementalcraft/block/pipe/ConnectionType;"), require = 0)
    private ConnectionType gtextras$stillThere(ElementPipeBlockEntity pipe, Direction face, Direction sameFace, Direction opposite, BlockEntity neighbour) {
        ConnectionType connection = pipe.getConnection(face);
        if (connection == ConnectionType.NONE || !connection.isConnected()) return connection;
        var transferer = ElementTransfererHelper.get(neighbour, opposite).resolve();
        if (transferer.isPresent()) return transferer.get().canConnectTo(pipe.getBlockPos()) ? connection : ConnectionType.NONE;
        var storage = ElementStorageHelper.get(neighbour, opposite).resolve();
        return storage.isPresent() && (canInsertInStorage(storage.get(), opposite) || canExtractFromStorage(storage.get(), opposite)) ? connection : ConnectionType.NONE;
    }
}
