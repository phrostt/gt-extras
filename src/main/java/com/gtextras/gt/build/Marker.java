package com.gtextras.gt.build;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * A bright, glowing block that only one player sees. It is one of the game's own display entities and is never added to the world,
 * so nothing is left behind and every shader pack shows it.
 */
final class Marker {

    private final Display.BlockDisplay shape;

    /** @param around a little larger than a block, to cover the one that is there */
    Marker(Level level, BlockPos pos, boolean around, boolean spot) {
        float size = around ? 1.06f : .94f, edge = (1 - size) / 2;
        CompoundTag look = new CompoundTag();
        look.put("block_state", NbtUtils.writeBlockState((spot ? Blocks.YELLOW_CONCRETE : Blocks.RED_CONCRETE).defaultBlockState()));
        CompoundTag form = new CompoundTag();
        form.put("translation", floats(edge, edge, edge));
        form.put("scale", floats(size, size, size));
        form.put("left_rotation", floats(0, 0, 0, 1));
        form.put("right_rotation", floats(0, 0, 0, 1));
        look.put("transformation", form);
        CompoundTag light = new CompoundTag();
        light.putInt("sky", 15);
        light.putInt("block", 15);
        look.put("brightness", light);
        look.putInt("glow_color_override", spot ? 0xFFC02A : 0xFF2018);
        look.putFloat("view_range", 4);
        look.putBoolean("Glowing", true);
        shape = new Display.BlockDisplay(EntityType.BLOCK_DISPLAY, level);
        shape.load(look);
        shape.setPos(pos.getX(), pos.getY(), pos.getZ());
        shape.setGlowingTag(true);
    }

    private static ListTag floats(float... values) {
        ListTag list = new ListTag();
        for (float value : values) list.add(FloatTag.valueOf(value));
        return list;
    }

    List<SynchedEntityData.DataValue<?>> look() {
        return shape.getEntityData().getNonDefaultValues();
    }

    void show(ServerPlayer player) {
        player.connection.send(shape.getAddEntityPacket());
        List<SynchedEntityData.DataValue<?>> look = look();
        if (look != null) player.connection.send(new ClientboundSetEntityDataPacket(shape.getId(), look));
    }

    void hide(ServerPlayer player) {
        player.connection.send(new ClientboundRemoveEntitiesPacket(shape.getId()));
    }
}
