package com.gtextras.gt.build;

import com.gtextras.GTExtras;
import com.gtextras.gt.fx.EffectTypes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Glowing frames that can be seen through walls. They are laid over the finished picture as flat lines, because shader packs decide
 * for themselves what they show of the world.
 */
final class FrameDrawing {

    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new BufferBuilder(1 << 16));
    /** Thickness and strength of the glow, from the outside in. */
    private static final float[][] GLOW = { { 11f, .07f }, { 7f, .12f }, { 4f, .25f } };
    private static final float[] RED = { 1f, .10f, .06f }, RED_CORE = { 1f, .38f, .32f }, GOLD = { 1f, .68f, .10f }, GOLD_CORE = { 1f, .88f, .50f };
    private static final int[][] EDGES = { { 0, 1 }, { 2, 3 }, { 4, 5 }, { 6, 7 }, { 0, 2 }, { 1, 3 }, { 4, 6 }, { 5, 7 }, { 0, 4 }, { 1, 5 }, { 2, 6 }, { 3, 7 } };
    private static final int[][] SIDES = { { 0, 1, 3, 2 }, { 4, 5, 7, 6 }, { 0, 1, 5, 4 }, { 2, 3, 7, 6 }, { 0, 2, 6, 4 }, { 1, 3, 7, 5 } };
    private static final float NEAR = .06f;
    private static final long FADE = 220, QUIET = 3000;
    private static final Map<BlockPos, Shown> FRAMES = new LinkedHashMap<>();
    private static final Matrix4f VIEW = new Matrix4f();
    private static Vec3 camera = Vec3.ZERO;
    private static float zoom = 1;
    private static Level level;
    private static long heard;

    private static final class Shown {
        final long since;
        boolean spot;
        long until = Long.MAX_VALUE;

        Shown(long since) {
            this.since = since;
        }
    }

    private FrameDrawing() {}

    static void show(List<StructureFrames.Frame> places) {
        long now = Util.getMillis();
        if (level != Minecraft.getInstance().level) FRAMES.clear();
        level = Minecraft.getInstance().level;
        if (FRAMES.isEmpty() && !places.isEmpty()) GTExtras.LOGGER.info("[{}] framing {}", GTExtras.MOD_ID, places.get(0).pos().toShortString());
        heard = now;
        Map<BlockPos, Boolean> wanted = new HashMap<>();
        for (StructureFrames.Frame frame : places) wanted.merge(frame.pos(), frame.spot(), Boolean::logicalAnd);
        FRAMES.forEach((pos, shown) -> {
            if (wanted.containsKey(pos)) shown.until = Long.MAX_VALUE;
            else if (shown.until == Long.MAX_VALUE) shown.until = now + FADE;
        });
        wanted.forEach((pos, spot) -> FRAMES.computeIfAbsent(pos, k -> new Shown(now)).spot = spot);
    }

    /** Remembers where the world is on the screen. */
    static void onWorld(RenderLevelStageEvent event) {
        if (FRAMES.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES
                && event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        camera = event.getCamera().getPosition();
        zoom = event.getProjectionMatrix().m11();
        VIEW.set(event.getProjectionMatrix()).mul(event.getPoseStack().last().pose());
    }

    static void onScreen(RenderGuiEvent.Pre event) {
        if (FRAMES.isEmpty()) return;
        long now = Util.getMillis();
        if (level != Minecraft.getInstance().level || now - heard > QUIET) {
            FRAMES.clear();
            return;
        }
        float width = event.getWindow().getGuiScaledWidth(), height = event.getWindow().getGuiScaledHeight();
        float pixel = (float) (1 / event.getWindow().getGuiScale());
        event.getGuiGraphics().flush();
        Matrix4f pose = event.getGuiGraphics().pose().last().pose();
        VertexConsumer out = BUFFERS.getBuffer(EffectTypes.FLAT);
        float beat = .82f + .18f * (float) Math.sin(now / 190.0);
        for (Iterator<Map.Entry<BlockPos, Shown>> each = FRAMES.entrySet().iterator(); each.hasNext();) {
            Map.Entry<BlockPos, Shown> entry = each.next();
            Shown frame = entry.getValue();
            if (now > frame.until) {
                each.remove();
                continue;
            }
            float shown = Math.min(1, (now - frame.since) / (float) FADE);
            if (frame.until != Long.MAX_VALUE) shown = Math.min(shown, (frame.until - now) / (float) FADE);
            frame(out, pose, entry.getKey(), frame.spot, Math.max(0, shown), beat, width, height, pixel);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        BUFFERS.endBatch(EffectTypes.FLAT);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
    }

    private static void frame(VertexConsumer out, Matrix4f pose, BlockPos pos, boolean spot, float shown, float beat, float width, float height, float pixel) {
        Vector4f[] corners = new Vector4f[8];
        boolean ahead = false, whole = true;
        for (int i = 0; i < 8; i++) {
            corners[i] = VIEW.transform(new Vector4f((float) (pos.getX() + (i & 1) - camera.x), (float) (pos.getY() + (i >> 1 & 1) - camera.y),
                    (float) (pos.getZ() + (i >> 2) - camera.z), 1));
            ahead |= corners[i].w > NEAR;
            whole &= corners[i].w > NEAR;
        }
        if (!ahead) return;
        float[] halo = spot ? GOLD : RED, core = spot ? GOLD_CORE : RED_CORE;
        if (whole) {
            for (int[] side : SIDES) {
                for (int c : side) corner(out, pose, x(corners[c], width), y(corners[c], height), halo, .11f * shown * beat);
            }
        }
        for (int[] edge : EDGES) {
            Vector4f a = corners[edge[0]], b = corners[edge[1]];
            if (a.w <= NEAR && b.w <= NEAR) continue;
            if (a.w <= NEAR) a = cut(b, a);
            else if (b.w <= NEAR) b = cut(a, b);
            float ax = x(a, width), ay = y(a, height), bx = x(b, width), by = y(b, height);
            float aw = thick(a.w, height, pixel), bw = thick(b.w, height, pixel);
            for (float[] glow : GLOW) line(out, pose, ax, ay, bx, by, aw * glow[0], bw * glow[0], halo, glow[1] * shown * beat);
            line(out, pose, ax, ay, bx, by, aw, bw, core, .95f * shown);
        }
    }

    /** Where a line from a point in front of the camera to one behind it leaves the picture. */
    private static Vector4f cut(Vector4f ahead, Vector4f behind) {
        float k = (ahead.w - NEAR * 1.01f) / (ahead.w - behind.w);
        return new Vector4f(ahead).lerp(behind, k);
    }

    private static float x(Vector4f p, float width) {
        return (p.x / p.w * .5f + .5f) * width;
    }

    private static float y(Vector4f p, float height) {
        return (.5f - p.y / p.w * .5f) * height;
    }

    /** Half as thick as a line of the same size in the world would be, but never too thin to see. */
    private static float thick(float w, float height, float pixel) {
        return Math.max(1.5f * pixel, Math.min(7 * pixel, height * .5f * zoom * .02f / w));
    }

    private static void line(VertexConsumer out, Matrix4f pose, float ax, float ay, float bx, float by, float aw, float bw, float[] c, float a) {
        float dx = bx - ax, dy = by - ay, l = (float) Math.sqrt(dx * dx + dy * dy);
        if (l < 1e-3f) return;
        dx /= l;
        dy /= l;
        ax -= dx * aw * .5f;
        ay -= dy * aw * .5f;
        bx += dx * bw * .5f;
        by += dy * bw * .5f;
        corner(out, pose, ax - dy * aw, ay + dx * aw, c, a);
        corner(out, pose, bx - dy * bw, by + dx * bw, c, a);
        corner(out, pose, bx + dy * bw, by - dx * bw, c, a);
        corner(out, pose, ax + dy * aw, ay - dx * aw, c, a);
    }

    private static void corner(VertexConsumer out, Matrix4f pose, float x, float y, float[] c, float a) {
        out.vertex(pose, x, y, 0).color(c[0], c[1], c[2], a).endVertex();
    }
}
