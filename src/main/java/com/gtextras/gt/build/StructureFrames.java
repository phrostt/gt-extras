package com.gtextras.gt.build;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;

import com.gtextras.GTExtras;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Marks the first thing that is wrong with a structure, and the next one once it is fixed. A button on the controller's screen turns
 * this on.
 */
public final class StructureFrames {

    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(GTExtras.MOD_ID, "structure"),
            () -> VERSION, VERSION::equals, VERSION::equals);
    /** How long the frames stay on, in seconds. */
    private static final int TIME = 90;
    private static final double REACH = 96;
    private static final Map<UUID, Watch> WATCHES = new HashMap<>();

    private static final class Watch {
        final ResourceKey<Level> dimension;
        final BlockPos pos;
        int left = TIME;
        BlockPos target;
        boolean spot;
        boolean covered;
        Marker marker;
        boolean told;

        Watch(ResourceKey<Level> dimension, BlockPos pos) {
            this.dimension = dimension;
            this.pos = pos;
        }
    }

    record Frame(BlockPos pos, boolean spot) {}

    record Frames(List<Frame> places) {

        void write(FriendlyByteBuf out) {
            out.writeCollection(places, (buf, frame) -> {
                buf.writeBlockPos(frame.pos);
                buf.writeBoolean(frame.spot);
            });
        }

        static Frames read(FriendlyByteBuf in) {
            return new Frames(in.readList(buf -> new Frame(buf.readBlockPos(), buf.readBoolean())));
        }
    }

    private StructureFrames() {}

    public static void init() {
        CHANNEL.registerMessage(0, Frames.class, Frames::write, Frames::read, (frames, context) -> {
            context.get().enqueueWork(() -> {
                if (FMLEnvironment.dist == Dist.CLIENT) FrameDrawing.show(frames.places());
            });
            context.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        MinecraftForge.EVENT_BUS.addListener(StructureFrames::onTick);
        MinecraftForge.EVENT_BUS.addListener(StructureFrames::onLeave);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.addListener(FrameDrawing::onWorld);
            MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, true, RenderGuiEvent.Pre.class, FrameDrawing::onScreen);
        }
    }

    private static IMultiController controllerAt(Level level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockEntity(pos) instanceof IMachineBlockEntity machine
                && machine.getMetaMachine() instanceof IMultiController controller ? controller : null;
    }

    static boolean shows(ServerPlayer player, IMultiController controller) {
        Watch watch = WATCHES.get(player.getUUID());
        return watch != null && watch.pos.equals(controller.self().getPos()) && watch.dimension.equals(controller.self().getLevel().dimension());
    }

    static void start(ServerPlayer player, IMultiController controller) {
        stop(player);
        Watch watch = new Watch(controller.self().getLevel().dimension(), controller.self().getPos().immutable());
        WATCHES.put(player.getUUID(), watch);
        refresh(player, watch);
    }

    private static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.side != LogicalSide.SERVER || event.phase != TickEvent.Phase.END || event.player.tickCount % 20 != 0) return;
        Watch watch = WATCHES.get(event.player.getUUID());
        if (watch == null || !(event.player instanceof ServerPlayer player)) return;
        if (player.containerMenu == player.inventoryMenu) watch.left--;
        if (watch.left <= 0) stop(player);
        else refresh(player, watch);
    }

    private static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        WATCHES.remove(event.getEntity().getUUID());
    }

    private static void refresh(ServerPlayer player, Watch watch) {
        IMultiController controller = player.level().dimension().equals(watch.dimension) ? controllerAt(player.level(), watch.pos) : null;
        if (controller == null || player.blockPosition().distSqr(watch.pos) > REACH * REACH) {
            stop(player);
            return;
        }
        if (controller.isFormed()) {
            stop(player);
            player.displayClientMessage(Component.translatable("gtextras.structure.done").withStyle(ChatFormatting.GREEN), true);
            return;
        }
        StructureCheck.Report report = StructureScreen.report(controller);
        StructureCheck.Problem first = first(player, watch, report);
        if (first == null) {
            point(player, watch, null);
            if (!report.lines().isEmpty()) say(player, report.lines().get(0));
            return;
        }
        point(player, watch, first);
        long wrong = report.places().stream().filter(problem -> !problem.spot()).count();
        say(player, wrong > 1 ? Component.translatable("gtextras.structure.several", wrong, first.line()) : first.line());
    }

    /** Stays with the place it already shows until that is fixed, then goes on to the nearest one. */
    private static StructureCheck.Problem first(ServerPlayer player, Watch watch, StructureCheck.Report report) {
        List<StructureCheck.Problem> places = new ArrayList<>(report.places());
        places.sort(Comparator.comparing(StructureCheck.Problem::spot).thenComparingDouble(problem -> problem.pos().distToCenterSqr(player.position())));
        if (places.isEmpty()) return null;
        for (StructureCheck.Problem place : places) if (place.pos().equals(watch.target) && place.spot() == places.get(0).spot()) return place;
        return places.get(0);
    }

    private static void point(ServerPlayer player, Watch watch, StructureCheck.Problem place) {
        boolean covered = place != null && !player.level().isEmptyBlock(place.pos());
        boolean same = place != null && place.pos().equals(watch.target) && place.spot() == watch.spot && covered == watch.covered && watch.marker != null;
        if (!same) {
            if (watch.marker != null) watch.marker.hide(player);
            watch.marker = null;
            watch.target = place == null ? null : place.pos();
            if (place != null) {
                watch.spot = place.spot();
                watch.covered = covered;
                watch.marker = new Marker(player.level(), place.pos(), covered, place.spot());
                watch.marker.show(player);
                BlockPos pos = place.pos();
                if (!watch.told) player.displayClientMessage(Component.translatable("gtextras.structure.at", place.line(), pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.RED), false);
                watch.told = true;
                GTExtras.LOGGER.info("[{}] showing {} what is wrong at {}", GTExtras.MOD_ID, player.getScoreboardName(), pos.toShortString());
            }
        }
        send(player, place == null ? List.of() : List.of(new Frame(place.pos(), place.spot())));
    }

    private static void say(ServerPlayer player, Component text) {
        player.displayClientMessage(text.copy().withStyle(ChatFormatting.RED), true);
    }

    static void stop(ServerPlayer player) {
        Watch watch = WATCHES.remove(player.getUUID());
        if (watch != null && watch.marker != null) watch.marker.hide(player);
        send(player, List.of());
    }

    private static void send(ServerPlayer player, List<Frame> places) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Frames(places));
    }
}
