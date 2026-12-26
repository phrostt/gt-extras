package com.gtextras.gt.tool;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.ICoverable;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.item.tool.ToolHelper;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import com.gtextras.gt.trait.LinkSet;
import com.gtextras.gt.trait.Linkable;
import com.gtextras.gt.trait.TransferFx;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Links hatches to their targets with any GregTech screwdriver. */
public final class ScrewdriverLinks {

    private static final String TAG = "gtextras_link";

    private ScrewdriverLinks() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, ScrewdriverLinks::onBlock);
        MinecraftForge.EVENT_BUS.addListener(ScrewdriverLinks::onAir);
        MinecraftForge.EVENT_BUS.addListener(ScrewdriverLinks::onTick);
        if (FMLEnvironment.dist == Dist.CLIENT) MinecraftForge.EVENT_BUS.addListener(ScrewdriverLinks::onTooltip);
    }

    private static boolean isScrewdriver(ItemStack stack) {
        return !stack.isEmpty() && ToolHelper.is(stack, GTToolType.SCREWDRIVER);
    }

    private static MetaMachine machineAt(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof MetaMachineBlockEntity holder ? holder.getMetaMachine() : null;
    }

    private static Linkable hatchOf(MetaMachine machine) {
        if (machine == null) return null;
        for (var trait : machine.getTraits()) {
            if (trait instanceof Linkable linkable && linkable.linkable()) return linkable;
        }
        return null;
    }

    private static boolean hasCover(MetaMachine machine, BlockHitResult hit) {
        Direction side = ICoverable.determineGridSideHit(hit);
        return side != null && machine.getCoverContainer().getCoverAtSide(side) != null;
    }

    private static boolean isAltar(Level level, BlockPos pos) {
        return ModList.get().isLoaded("bloodmagic") && Altars.at(level, pos);
    }

    private static void say(Player player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }

    private static void done(PlayerInteractEvent event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static void onBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        if (player.isShiftKeyDown() || !isScrewdriver(stack)) return;
        Level level = event.getLevel();
        BlockPos clicked = event.getPos();
        MetaMachine machine = machineAt(level, clicked);
        if (machine != null && hasCover(machine, event.getHitVec())) return;

        Linkable hatch = hatchOf(machine);
        if (hatch != null) {
            done(event);
            if (level.isClientSide) return;
            stack.getOrCreateTag().putLong(TAG, clicked.asLong());
            say(player, "gtextras.tool.selected", hatch.links().size());
            show(level, clicked, hatch);
            return;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG)) {
            if (isAltar(level, clicked)) {
                done(event);
                if (!level.isClientSide) say(player, "gtextras.tool.select_first");
            }
            return;
        }
        BlockPos hatchPos = BlockPos.of(tag.getLong(TAG));
        if (!level.isLoaded(hatchPos)) return;
        Linkable selected = hatchOf(machineAt(level, hatchPos));
        if (selected == null) {
            if (level.isClientSide) return;
            tag.remove(TAG);
            say(player, "gtextras.tool.lost");
            return;
        }
        if (!selected.canLink(level, clicked)) {
            if (machine == null && !level.isClientSide) say(player, "gtextras.tool.invalid");
            return;
        }
        done(event);
        if (level.isClientSide) return;
        int range = selected.linkRange();
        if (clicked.distSqr(hatchPos) > (double) range * range) {
            say(player, "gtextras.tool.far", range);
            return;
        }
        int result = selected.links().toggle(clicked);
        selected.markLinksDirty();
        if (result > 0) {
            TransferFx.line(level, hatchPos, clicked, selected.linkColor(), 1.0f);
            TransferFx.orb(level, hatchPos, clicked, selected.linkColor());
            say(player, "gtextras.tool.linked", selected.links().size(), LinkSet.MAX);
        } else if (result == 0) {
            TransferFx.line(level, hatchPos, clicked, TransferFx.REMOVED, 1.0f);
            say(player, "gtextras.tool.unlinked", selected.links().size(), LinkSet.MAX);
        } else {
            say(player, "gtextras.tool.full", LinkSet.MAX);
        }
    }

    private static void onAir(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        CompoundTag tag = stack.getTag();
        if (!event.getEntity().isShiftKeyDown() || tag == null || !tag.contains(TAG)) return;
        done(event);
        if (event.getLevel().isClientSide) return;
        tag.remove(TAG);
        say(event.getEntity(), "gtextras.tool.deselected");
    }

    private static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER) return;
        Level level = event.player.level();
        if (level.getGameTime() % 10 != 0) return;
        ItemStack stack = event.player.getMainHandItem();
        if (stack.getTag() == null || !stack.getTag().contains(TAG)) stack = event.player.getOffhandItem();
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG)) return;
        BlockPos pos = BlockPos.of(tag.getLong(TAG));
        if (!level.isLoaded(pos)) return;
        Linkable hatch = hatchOf(machineAt(level, pos));
        if (hatch != null) show(level, pos, hatch);
    }

    private static void show(Level level, BlockPos hatchPos, Linkable hatch) {
        int[] color = hatch.linkColor();
        for (BlockPos target : hatch.links().list()) {
            TransferFx.line(level, hatchPos, target, color, 0.7f, 1.2);
        }
        TransferFx.line(level, hatchPos, hatchPos.above(), color, 1.2f, 3);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        CompoundTag tag = event.getItemStack().getTag();
        if (tag == null || !tag.contains(TAG)) return;
        BlockPos pos = BlockPos.of(tag.getLong(TAG));
        event.getToolTip().add(Component.translatable("gtextras.tool.tip_selected", pos.getX(), pos.getY(), pos.getZ())
                .withStyle(ChatFormatting.AQUA));
        event.getToolTip().add(Component.translatable("gtextras.tool.tip_clear").withStyle(ChatFormatting.GRAY));
    }

    private static final class Altars {

        private static boolean at(Level level, BlockPos pos) {
            return level.getBlockEntity(pos) instanceof wayoftime.bloodmagic.altar.IBloodAltar;
        }
    }
}
