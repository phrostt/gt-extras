package com.gtextras.gt.meteor;

import com.gtextras.gt.fx.EffectTypes;
import com.gtextras.gt.fx.Shaders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import org.joml.Matrix4f;

import java.util.Map;
import java.util.WeakHashMap;

/** Draws the tractor beam that slows a meteor down and the mining beams that take it apart. */
public final class MeteorBeam {

    private static final int SIDES = 24;
    private static final double VIEW = 192;
    private static final float[] TRACTOR = { 0.27f, 0.84f, 0.75f };
    private static final float[] GLOW = { 1.0f, 0.27f, 0.10f };
    private static final float[] CORE = { 1.0f, 0.85f, 0.62f };
    private static final ResourceLocation TEXTURE = new ResourceLocation("gtextras", "textures/misc/beam.png");
    private static final RenderType LIGHT = EffectTypes.light(TEXTURE);
    private static final Map<MeteorPlatformMachine, State> STATES = new WeakHashMap<>();

    private MeteorBeam() {}

    private static final class State {
        float height = Float.NaN;
        int phase = MeteorPlatformMachine.IDLE;
        float last = Float.NaN;
        Vec3[] ends = new Vec3[0];
    }

    /**
     * Shader mods draw everything in the shared buffers themselves, solid parts first, and ignore being told to flush.
     * With shaders on, the beams are handed over together with the block entities.
     */
    public static void onRender(RenderLevelStageEvent event) {
        boolean early = event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        if (!early && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        var platforms = MeteorField.in(mc.level);
        if (platforms.isEmpty()) return;
        boolean shaders = Shaders.inUse();
        if (shaders != early) return;
        Vec3 camera = event.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        RenderType glow = shaders ? LIGHT : RenderType.lightning();
        float time = mc.level.getGameTime() % 100000 + event.getPartialTick();
        for (MeteorPlatformMachine platform : platforms) {
            if (platform.isInValid() || !platform.isFormed() || !platform.isBeaming()) {
                STATES.remove(platform);
                continue;
            }
            BlockPos pad = platform.getPadTop();
            if (camera.distanceToSqr(Vec3.atCenterOf(pad)) > VIEW * VIEW) continue;
            State state = STATES.computeIfAbsent(platform, k -> new State());
            boolean mining = platform.getPhase() == MeteorPlatformMachine.HARVESTING;
            if (mining) aim(platform, state, time);
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(pad.getX() + 0.5 - camera.x, pad.getY() + 1 - camera.y, pad.getZ() + 0.5 - camera.z);
            Matrix4f m = pose.last().pose();
            if (mining) {
                mining(platform, state, m, new Sink(buffers.getBuffer(glow), shaders), time, false);
                buffers.endBatch(glow);
                mining(platform, state, m, new Sink(buffers.getBuffer(glow), shaders), time, true);
                buffers.endBatch(glow);
            } else {
                tractor(platform, pad, state, m, new Sink(buffers.getBuffer(glow), shaders), time);
                buffers.endBatch(glow);
            }
            pose.popPose();
        }
    }

    /** Where the vertices go. */
    private record Sink(VertexConsumer out, boolean shaders) {}

    private static float ease(State state, int phase, float goal, float rate) {
        if (state.phase != phase || Float.isNaN(state.height)) state.height = goal;
        state.phase = phase;
        state.height += (goal - state.height) * rate;
        return state.height;
    }

    private static void tractor(MeteorPlatformMachine platform, BlockPos pad, State state, Matrix4f m,
                                Sink out, float time) {
        float top = Math.max(1f, ease(state, MeteorPlatformMachine.BRAKING, platform.getHeldY() - pad.getY() - 1, 0.35f));
        float pulse = 0.85f + 0.15f * Mth.sin(time * 0.4f);
        cone(m, out, TRACTOR, 0, 1.4f, top, 1.4f, 0.22f * pulse, 0.12f * pulse);
        cone(m, out, TRACTOR, 0, 0.5f, top, 0.5f, 0.45f * pulse, 0.30f * pulse);
        for (float y = (time * 0.35f) % 3f; y < top; y += 3f) {
            cone(m, out, TRACTOR, y, 1.55f, Math.min(top, y + 0.25f), 1.55f, 0.5f, 0.5f);
        }
    }

    /** Moves the end of every beam towards the block it is burning. */
    private static void aim(MeteorPlatformMachine platform, State state, float time) {
        int beams = platform.getBeams();
        float step = Float.isNaN(state.last) || time < state.last ? 1 : time - state.last;
        state.last = time;
        if (state.ends.length != beams) state.ends = new Vec3[beams];
        double follow = 1 - Math.exp(-0.7 * step);
        for (int i = 0; i < beams; i++) {
            BlockPos target = platform.getTarget(i);
            if (target == null) {
                state.ends[i] = null;
                continue;
            }
            Vec3 goal = new Vec3(target.getX(), target.getY() - 0.5, target.getZ());
            state.ends[i] = state.ends[i] == null ? goal : state.ends[i].lerp(goal, follow);
        }
    }

    private static void mining(MeteorPlatformMachine platform, State state, Matrix4f m, Sink out, float time, boolean core) {
        for (int i = 0; i < state.ends.length; i++) {
            if (state.ends[i] == null) continue;
            BlockPos emitter = platform.getEmitter(i);
            Vec3 from = new Vec3(emitter.getX(), emitter.getY() - 1 + 0.81, emitter.getZ());
            Vec3 along = state.ends[i].subtract(from).normalize();
            Vec3 end = state.ends[i].subtract(along.scale(0.55));
            float x0 = (float) from.x, y0 = (float) from.y, z0 = (float) from.z;
            float x1 = (float) end.x, y1 = (float) end.y, z1 = (float) end.z;
            float pulse = 0.85f + 0.15f * Mth.sin(time * 1.3f + i * 2.4f);
            if (core) {
                beam(m, out, CORE, x0, y0, z0, x1, y1, z1, 0.035f, 0.95f);
                disc(m, out, CORE, x1, y1, z1, 0.28f, 0.95f);
            } else {
                beam(m, out, GLOW, x0, y0, z0, x1, y1, z1, 0.20f, 0.22f * pulse);
                beam(m, out, GLOW, x0, y0, z0, x1, y1, z1, 0.10f, 0.60f * pulse);
                disc(m, out, GLOW, x1, y1 + 0.02f, z1, 0.9f * pulse, 0.75f);
            }
        }
    }

    private static void beam(Matrix4f m, Sink out, float[] c, float x0, float y0, float z0,
                             float x1, float y1, float z1, float r, float a) {
        Vec3 along = new Vec3(x1 - x0, y1 - y0, z1 - z0).normalize();
        Vec3 side = along.cross(Math.abs(along.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize().scale(r);
        Vec3 up = along.cross(side);
        Vec3[] ring = { side, up, side.reverse(), up.reverse() };
        for (int i = 0; i < 4; i++) {
            Vec3 p = ring[i], q = ring[(i + 1) % 4];
            quad(m, out, c,
                    x0 + (float) p.x, y0 + (float) p.y, z0 + (float) p.z, a,
                    x0 + (float) q.x, y0 + (float) q.y, z0 + (float) q.z, a,
                    x1 + (float) q.x, y1 + (float) q.y, z1 + (float) q.z, a,
                    x1 + (float) p.x, y1 + (float) p.y, z1 + (float) p.z, a);
        }
    }

    private static void cone(Matrix4f m, Sink out, float[] c, float y1, float r1, float y2, float r2,
                             float a1, float a2) {
        for (int i = 0; i < SIDES; i++) {
            float t1 = Mth.TWO_PI * i / SIDES, t2 = Mth.TWO_PI * (i + 1) / SIDES;
            quad(m, out, c,
                    Mth.cos(t1) * r1, y1, Mth.sin(t1) * r1, a1,
                    Mth.cos(t2) * r1, y1, Mth.sin(t2) * r1, a1,
                    Mth.cos(t2) * r2, y2, Mth.sin(t2) * r2, a2,
                    Mth.cos(t1) * r2, y2, Mth.sin(t1) * r2, a2);
        }
    }

    private static void disc(Matrix4f m, Sink out, float[] c, float x, float y, float z, float r, float a) {
        for (int i = 0; i < 12; i++) {
            float t1 = Mth.TWO_PI * i / 12, t2 = Mth.TWO_PI * (i + 1) / 12;
            quad(m, out, c, x, y, z, a, x, y, z, a,
                    x + Mth.cos(t2) * r, y, z + Mth.sin(t2) * r, 0f,
                    x + Mth.cos(t1) * r, y, z + Mth.sin(t1) * r, 0f);
        }
    }

    private static void quad(Matrix4f m, Sink out, float[] c,
                             float x1, float y1, float z1, float a1, float x2, float y2, float z2, float a2,
                             float x3, float y3, float z3, float a3, float x4, float y4, float z4, float a4) {
        point(m, out, c, x1, y1, z1, a1);
        point(m, out, c, x2, y2, z2, a2);
        point(m, out, c, x3, y3, z3, a3);
        point(m, out, c, x4, y4, z4, a4);
        point(m, out, c, x4, y4, z4, a4);
        point(m, out, c, x3, y3, z3, a3);
        point(m, out, c, x2, y2, z2, a2);
        point(m, out, c, x1, y1, z1, a1);
    }

    private static void point(Matrix4f m, Sink sink, float[] c, float x, float y, float z, float a) {
        if (sink.shaders()) EffectTypes.corner(sink.out(), m, x, y, z, c[0] * a, c[1] * a, c[2] * a, 1);
        else sink.out().vertex(m, x, y, z).color(c[0], c[1], c[2], a).endVertex();
    }
}
