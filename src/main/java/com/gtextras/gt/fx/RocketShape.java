package com.gtextras.gt.fx;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The solid part of a rocket, made of rings of panels. Its base is the middle of the pad. */
final class RocketShape {

    private static final int SIDES = 24;
    private static final float[] HULL = rgb(0xF4F6FA), NOSE = rgb(0xFF6A50), DARK = rgb(0x4A505C), SOOT = rgb(0x23252D),
            RIM = rgb(0xB4BCCC), GLASS = rgb(0x58D0FF);

    private final VertexConsumer out;
    private final Matrix4f pose;
    private final Matrix3f normals;
    private final Vec3 side, up, front;
    private final int light;

    RocketShape(VertexConsumer out, Matrix4f pose, Matrix3f normals, EffectDrawing.Frame frame, float roll, int light) {
        this.out = out;
        this.pose = pose;
        this.normals = normals;
        this.up = frame.up();
        this.side = frame.left().scale(Math.cos(roll)).add(frame.front().scale(Math.sin(roll)));
        this.front = frame.front().scale(Math.cos(roll)).subtract(frame.left().scale(Math.sin(roll)));
        this.light = light;
    }

    static float[] rgb(int color) {
        return new float[] { (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f };
    }

    /** Middles of the engines in blocks from the middle of the rocket, with the size of their flames. */
    static double[][] engines(EffectPart.Look look, double radius) {
        if (!look.boosters()) return new double[][] { { 0, 0, radius * 0.62 } };
        double b = booster(radius);
        return new double[][] { { 0, 0, radius * 0.62 }, { b, 0, radius * 0.3 }, { -b, 0, radius * 0.3 } };
    }

    private static double booster(double radius) {
        return radius * 1.46;
    }

    void draw(Vec3 base, double r, double h, EffectPart.Look look) {
        float[] band = look.band(), deep = mix(band, SOOT, 0.55f);
        column(base, r * 0.3, 0.75, r * 0.58, 0.12, SOOT, SOOT);
        column(base, r * 0.62, 1.15, r * 0.3, 0.75, DARK, DARK);
        column(base, r * 0.98, 1.6, r * 0.8, 1.05, deep, deep);
        disc(base, r * 0.8, 1.05, SOOT);
        double body = h * 0.74;
        double[] at = { 1.6, 0.17 * h, 0.21 * h, 0.27 * h, 0.31 * h, 0.44 * h, 0.57 * h, 0.66 * h, 0.70 * h, body };
        float[][] paint = { deep, HULL, band, HULL, band, HULL, HULL, HULL, band, HULL };
        for (int i = 1; i < at.length; i++) {
            float[] c = paint[i];
            double bulge = c == band ? r * 1.035 : r;
            column(base, bulge, at[i], i == 1 ? r * 0.98 : bulge, at[i - 1], c, c);
            if (c == band) {
                washer(base, r, bulge, at[i], true, c);
                washer(base, r, bulge, at[i - 1], false, c);
            }
        }
        cone(base, r, body, h, RIM);
        for (int k = 0; k < 3; k++) porthole(base, r, 0.505 * h, Mth.HALF_PI + k * Mth.TWO_PI / 3, r * 0.34);
        if (look.boosters()) {
            for (int s = -1; s <= 1; s += 2) booster(base, base.add(side.scale(s * booster(r))), r, h, s, band, deep);
            fin(base, r, h * 0.2, r * 0.2, Mth.HALF_PI, band, deep);
            fin(base, r, h * 0.2, r * 0.2, -Mth.HALF_PI, band, deep);
        } else {
            for (int k = 0; k < 4; k++) fin(base, r, h * 0.27, r * 0.72, Mth.PI / 4 + k * Mth.HALF_PI, band, deep);
        }
    }

    private void booster(Vec3 rocket, Vec3 base, double r, double h, int s, float[] band, float[] deep) {
        double b = r * 0.36, top = h * 0.5;
        column(base, b * 0.45, 0.85, b * 0.85, 0.2, SOOT, SOOT);
        column(base, b, 1.5, b * 0.8, 0.85, deep, deep);
        disc(base, b * 0.8, 0.85, SOOT);
        column(base, b, h * 0.16, b, 1.5, HULL, HULL);
        column(base, b * 1.06, h * 0.2, b * 1.06, h * 0.16, band, band);
        column(base, b, h * 0.42, b, h * 0.2, HULL, HULL);
        cone(base, b, h * 0.42, top, RIM);
        for (double y : new double[] { h * 0.18, h * 0.36 }) {
            Vec3 a = rocket.add(side.scale(s * r * 0.9)).add(up.scale(y)), c = base.add(up.scale(y));
            strut(a, c, 0.16, band);
        }
    }

    private void column(Vec3 base, double high, double y2, double low, double y1, float[] c, float[] d) {
        double lean = (low - high) / Math.max(0.01, y2 - y1);
        int rows = Math.max(1, (int) Math.round((y2 - y1) / 2.2));
        for (int row = 0; row < rows; row++) {
            double a = Mth.lerp((double) row / rows, y1, y2), b = Mth.lerp((double) (row + 1) / rows, y1, y2);
            double ra = Mth.lerp((double) row / rows, low, high), rb = Mth.lerp((double) (row + 1) / rows, low, high);
            for (int i = 0; i < SIDES; i++) {
                float p = Mth.TWO_PI * i / SIDES, q = Mth.TWO_PI * (i + 1) / SIDES;
                float u = i % 4 / 4f, w = u + 0.25f;
                Vec3 np = around(p).add(up.scale(lean)).normalize(), nq = around(q).add(up.scale(lean)).normalize();
                point(base, p, ra, a, c, u, 1, np);
                point(base, q, ra, a, c, w, 1, nq);
                point(base, q, rb, b, d, w, 0, nq);
                point(base, p, rb, b, d, u, 0, np);
            }
        }
    }

    /** The rounded tip, in the red of the ship icons. */
    private void cone(Vec3 base, double r, double from, double to, float[] rim) {
        double collar = from + (to - from) * 0.1, last = r, y = collar;
        column(base, r * 0.98, collar, r, from, rim, rim);
        last = r * 0.98;
        int steps = 9;
        for (int i = 1; i <= steps; i++) {
            double k = (double) i / steps, next = r * 0.98 * Math.pow(1 - Math.pow(k, 1.75), 0.85), high = Mth.lerp(k, collar, to);
            column(base, Math.max(0.001, next), high, last, y, NOSE, NOSE);
            last = next;
            y = high;
        }
    }

    private void washer(Vec3 base, double in, double outer, double y, boolean top, float[] c) {
        Vec3 n = top ? up : up.scale(-1);
        for (int i = 0; i < SIDES; i++) {
            float p = Mth.TWO_PI * i / SIDES, q = Mth.TWO_PI * (i + 1) / SIDES;
            point(base, p, in, y, c, 0.3f, 0.3f, n);
            point(base, q, in, y, c, 0.6f, 0.3f, n);
            point(base, q, outer, y, c, 0.6f, 0.6f, n);
            point(base, p, outer, y, c, 0.3f, 0.6f, n);
        }
    }

    private void disc(Vec3 base, double r, double y, float[] c) {
        washer(base, 0, r, y, false, c);
    }

    private void porthole(Vec3 base, double r, double y, float angle, double size) {
        Vec3 out = around(angle), across = up.cross(out);
        Vec3 middle = base.add(up.scale(y)).add(out.scale(r * 0.985));
        round(middle, out, across, size * 1.3, 0.14, RIM, light);
        round(middle.add(out.scale(0.01)), out, across, size, 0.16, GLASS, LightTexture.FULL_BRIGHT);
        round(middle.add(out.scale(0.02)).add(up.scale(size * 0.32)).add(across.scale(size * 0.3)), out, across, size * 0.3, 0.165,
                rgb(0xDFF8FF), LightTexture.FULL_BRIGHT);
    }

    private void round(Vec3 at, Vec3 way, Vec3 across, double size, double deep, float[] c, int bright) {
        Vec3 lid = at.add(way.scale(deep));
        for (int i = 0; i < 12; i++) {
            Vec3 p = EffectShapes.around(across, up, Mth.TWO_PI * i / 12, size), q = EffectShapes.around(across, up, Mth.TWO_PI * (i + 1) / 12, size);
            quad(lid, lid.add(p), lid.add(q), lid, c, way, bright);
            quad(at.add(p), at.add(q), lid.add(q), lid.add(p), c, p.add(q).normalize(), bright);
        }
    }

    private void fin(Vec3 base, double r, double tall, double wide, float angle, float[] c, float[] edge) {
        Vec3 way = around(angle), flat = up.cross(way).normalize().scale(0.09);
        Vec3 a = base.add(way.scale(r * 0.9)).add(up.scale(1.2)), b = base.add(way.scale(r + wide)).add(up.scale(0.02));
        Vec3 d = base.add(way.scale(r + wide)).add(up.scale(tall * 0.42)), e = base.add(way.scale(r * 0.96)).add(up.scale(tall));
        Vec3 n = flat.normalize();
        quad(a.add(flat), b.add(flat), d.add(flat), e.add(flat), c, n, light);
        quad(a.subtract(flat), b.subtract(flat), d.subtract(flat), e.subtract(flat), c, n.scale(-1), light);
        quad(b.add(flat), b.subtract(flat), d.subtract(flat), d.add(flat), edge, way, light);
        quad(d.add(flat), d.subtract(flat), e.subtract(flat), e.add(flat), edge, way.add(up).normalize(), light);
        quad(a.add(flat), a.subtract(flat), b.subtract(flat), b.add(flat), edge, up.scale(-1), light);
    }

    private void strut(Vec3 a, Vec3 b, double thick, float[] c) {
        Vec3 u = up.scale(thick), w = front.scale(thick * 0.8);
        quad(a.add(u).add(w), b.add(u).add(w), b.add(u).subtract(w), a.add(u).subtract(w), c, up, light);
        quad(a.subtract(u).add(w), b.subtract(u).add(w), b.subtract(u).subtract(w), a.subtract(u).subtract(w), c, up.scale(-1), light);
        quad(a.add(u).add(w), b.add(u).add(w), b.subtract(u).add(w), a.subtract(u).add(w), c, front, light);
        quad(a.add(u).subtract(w), b.add(u).subtract(w), b.subtract(u).subtract(w), a.subtract(u).subtract(w), c, front.scale(-1), light);
    }

    private Vec3 around(float angle) {
        return side.scale(Mth.cos(angle)).add(front.scale(Mth.sin(angle)));
    }

    private void point(Vec3 base, float angle, double r, double y, float[] c, float u, float v, Vec3 n) {
        vertex(base.add(around(angle).scale(r)).add(up.scale(y)), c, u, v, n, light);
    }

    private void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, float[] color, Vec3 n, int bright) {
        vertex(a, color, 0.3f, 0.7f, n, bright);
        vertex(b, color, 0.7f, 0.7f, n, bright);
        vertex(c, color, 0.7f, 0.3f, n, bright);
        vertex(d, color, 0.3f, 0.3f, n, bright);
    }

    private void vertex(Vec3 p, float[] c, float u, float v, Vec3 n, int bright) {
        out.vertex(pose, (float) p.x, (float) p.y, (float) p.z).color(c[0], c[1], c[2], 1).uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(bright)
                .normal(normals, (float) n.x, (float) n.y, (float) n.z).endVertex();
    }

    private static float[] mix(float[] a, float[] b, float k) {
        return new float[] { Mth.lerp(k, a[0], b[0]), Mth.lerp(k, a[1], b[1]), Mth.lerp(k, a[2], b[2]) };
    }
}
