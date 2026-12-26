package com.gtextras.mixin.elementalcraft;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import sirttas.elementalcraft.block.AbstractECContainerBlock;
import sirttas.elementalcraft.block.instrument.io.mill.AbstractMillBlock;
import sirttas.elementalcraft.block.instrument.io.mill.woodsaw.AbstractMillWoodSawBlockEntity;
import sirttas.elementalcraft.container.ECContainerHelper;

/** Right clicking a wood saw crashed, because every mill was taken for a grindstone. Fixed in ElementalCraft 6.1.0. */
@Mixin(value = AbstractMillBlock.class, remap = false)
public class WoodSawUseMixin {
    @Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true, require = 0)
    private void gtextras$useWoodSaw(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (!(level.getBlockEntity(pos) instanceof AbstractMillWoodSawBlockEntity saw)) return;
        if (hand != InteractionHand.MAIN_HAND) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        AbstractECContainerBlock self = (AbstractECContainerBlock) (Object) this;
        var inventory = ECContainerHelper.getItemHandlerAt(level, pos, null);
        cir.setReturnValue(saw.getInventory().getItem(1).isEmpty()
                ? self.onSlotActivated(inventory, player, player.getItemInHand(hand), 0)
                : self.onSlotActivated(inventory, player, ItemStack.EMPTY, 1));
    }
}
