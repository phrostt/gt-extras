package com.gtextras.gt.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;

/** Writes the shapes. {@code light} is the format of {@link EffectTypes#light}, where both sides of every face make it bright enough for daylight. */
record EffectShapes(VertexConsumer out, Matrix4f pose, boolean light) {

    void beam(float[] c, Vec3 from, Vec3 to, double radius, float fromAlpha, float toAlpha) {
        cone(c, from, to, radius, radius, fromAlpha, toAlpha);
    }

    void cone(float[] c, Vec3 from, Vec3 to, double fromRadius, double toRadius, float fromAlpha, float toAlpha) {
        cone(c, c, from, to, fromRadius, toRadius, fromAlpha, toAlpha, 8);
    }

    void line(float[] c, Vec3 from, Vec3 to, double radius, float alpha) {
        cone(c, c, from, to, radius, radius, alpha, alpha, 4);
    }

    /** A pointed spark. */
    void spark(float[] c, Vec3 at, double radius, float alpha) {
        Vec3 high = at.add(0, radius * 1.3, 0), low = at.add(0, -radius * 1.3, 0);
        cone(c, c, at, high, radius, 0, alpha, alpha, 4);
        cone(c, c, at, low, radius, 0, alpha, alpha, 4);
    }

    void cone(float[] c, float[] d, Vec3 from, Vec3 to, double fromRadius, double toRadius, float fromAlpha, float toAlpha, int sides) {
        Vec3 along = to.subtract(from);
        if (along.lengthSqr() < 1.0E-6) return;
        along = along.normalize();
        Vec3 side = along.cross(Math.abs(along.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 up = along.cross(side);
        for (int i = 0; i < sides; i++) {
            Vec3 p = around(side, up, Mth.TWO_PI * i / sides, 1);
            Vec3 q = around(side, up, Mth.TWO_PI * (i + 1) / sides, 1);
            quad(c, d, from.add(p.scale(fromRadius)), fromAlpha, from.add(q.scale(fromRadius)), fromAlpha,
                    to.add(q.scale(toRadius)), toAlpha, to.add(p.scale(toRadius)), toAlpha);
        }
    }

    void ball(float[] c, Vec3 at, double radius, float alpha) {
        int rows = radius < 0.6 ? 5 : 10, columns = radius < 0.6 ? 10 : 18;
        for (int r = 0; r < rows; r++) {
            float a1 = Mth.PI * r / rows, a2 = Mth.PI * (r + 1) / rows;
            for (int k = 0; k < columns; k++) {
                float b1 = Mth.TWO_PI * k / columns, b2 = Mth.TWO_PI * (k + 1) / columns;
                quad(c, at.add(ballPoint(a1, b1, radius)), alpha, at.add(ballPoint(a1, b2, radius)), alpha,
                        at.add(ballPoint(a2, b2, radius)), alpha, at.add(ballPoint(a2, b1, radius)), alpha);
            }
        }
    }

    /** A ring around {@code normal}. {@code bright} travels around it as three brighter stretches. */
    void ring(float[] c, Vec3 at, Vec3 normal, double radius, double width, float alpha, float bright) {
        Vec3 side = normal.cross(Math.abs(normal.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 up = normal.cross(side);
        int segments = Math.max(24, Math.min(96, (int) (radius * 14)));
        int sides = width < 0.1 ? 4 : 6;
        for (int i = 0; i < segments; i++) {
            float t1 = Mth.TWO_PI * i / segments, t2 = Mth.TWO_PI * (i + 1) / segments;
            float a1 = alpha * stretch(t1 + bright), a2 = alpha * stretch(t2 + bright);
            Vec3 d1 = around(side, up, t1, 1), d2 = around(side, up, t2, 1);
            for (int k = 0; k < sides; k++) {
                float s1 = Mth.TWO_PI * k / sides, s2 = Mth.TWO_PI * (k + 1) / sides;
                quad(c, at.add(tube(d1, normal, radius, width, s1)), a1, at.add(tube(d1, normal, radius, width, s2)), a1,
                        at.add(tube(d2, normal, radius, width, s2)), a2, at.add(tube(d2, normal, radius, width, s1)), a2);
            }
        }
    }

    /** A plain even ring. */
    void hoop(float[] c, Vec3 at, Vec3 normal, double radius, double width, float alpha) {
        if (radius <= 0.01 || width <= 0) return;
        Vec3 side = normal.cross(Math.abs(normal.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
        Vec3 up = normal.cross(side);
        int segments = Math.max(16, Math.min(72, (int) (radius * 14)));
        for (int i = 0; i < segments; i++) {
            Vec3 d1 = around(side, up, Mth.TWO_PI * i / segments, 1), d2 = around(side, up, Mth.TWO_PI * (i + 1) / segments, 1);
            for (int k = 0; k < 4; k++) {
                float s1 = Mth.TWO_PI * k / 4, s2 = Mth.TWO_PI * (k + 1) / 4;
                quad(c, at.add(tube(d1, normal, radius, width, s1)), alpha, at.add(tube(d1, normal, radius, width, s2)), alpha,
                        at.add(tube(d2, normal, radius, width, s2)), alpha, at.add(tube(d2, normal, radius, width, s1)), alpha);
            }
        }
    }

    private static float stretch(float angle) {
        float wave = Mth.sin(angle * 1.5f);
        return 0.45f + 0.55f * wave * wave * wave * wave;
    }

    private static Vec3 tube(Vec3 outward, Vec3 normal, double radius, double width, float angle) {
        return outward.scale(radius + Mth.cos(angle) * width).add(normal.scale(Mth.sin(angle) * width));
    }

    static Vec3 around(Vec3 side, Vec3 up, float angle, double radius) {
        return side.scale(Mth.cos(angle) * radius).add(up.scale(Mth.sin(angle) * radius));
    }

    private static Vec3 ballPoint(float a, float b, double radius) {
        return new Vec3(Mth.sin(a) * Mth.cos(b) * radius, Mth.cos(a) * radius, Mth.sin(a) * Mth.sin(b) * radius);
    }

    void quad(float[] c, Vec3 p1, float a1, Vec3 p2, float a2, Vec3 p3, float a3, Vec3 p4, float a4) {
        quad(c, c, p1, a1, p2, a2, p3, a3, p4, a4);
    }

    /** The first two corners take the first colour, the other two the second. */
    private void quad(float[] c, float[] d, Vec3 p1, float a1, Vec3 p2, float a2, Vec3 p3, float a3, Vec3 p4, float a4) {
        point(c, p1, a1);
        point(c, p2, a2);
        point(d, p3, a3);
        point(d, p4, a4);
        if (!light) return;
        point(d, p4, a4);
        point(d, p3, a3);
        point(c, p2, a2);
        point(c, p1, a1);
    }

    private void point(float[] c, Vec3 p, float alpha) {
        float a = Mth.clamp(alpha, 0, 1);
        if (light) EffectTypes.corner(out, pose, (float) p.x, (float) p.y, (float) p.z, c[0] * a, c[1] * a, c[2] * a, 1);
        else out.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(c[0], c[1], c[2], a).endVertex();
    }
}
