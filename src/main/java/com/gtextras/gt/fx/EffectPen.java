package com.gtextras.gt.fx;

import static com.gtextras.gt.fx.Vecs.*;

/** Builds shapes out of four-cornered faces, in the coordinates of the multiblock's pattern. */
abstract class EffectPen {

    private static final java.util.Map<Character, String> GLYPHS = java.util.Map.of('0', "111101101101111", '1', "010110010010111",
            '2', "111001111100111", '4', "101101111001001");

    /** Whether the machine is built the other way round, so letters have to be too. */
    boolean mirrored;

    /** Which way the player sees the shape from: right, up and towards the eye. */
    double[][] cam = { L, U, F };

    /** Where the player looks from. */
    double[] eye = F;

    /** The first two corners take the first colour, the other two the second. */
    abstract void quad(double[] c, double[] d, double[] p1, double a1, double[] p2, double a2, double[] p3, double a3, double[] p4, double a4);

    /** A solid face with a colour of its own at every corner. */
    abstract void patch(double[] p1, double[] c1, double[] p2, double[] c2, double[] p3, double[] c3, double[] p4, double[] c4);

    /** Turns {@link #cam} towards the eye for a shape around this point. */
    void face(double[] at) {}

    void cone(double[] c, double[] d, double[] from, double[] to, double r1, double r2, double a1, double a2, int sides) {
        double[] al = sub(to, from);
        if (dot(al, al) < 1e-6) return;
        al = norm(al);
        double[] s = norm(cross(al, Math.abs(al[1]) > .99 ? L : U)), u = cross(al, s), p = sd(s, u, 0, 1);
        for (int i = 0; i < sides; i++) {
            double[] q = sd(s, u, TAU * (i + 1) / sides, 1);
            quad(c, d, add(from, sc(p, r1)), a1, add(from, sc(q, r1)), a1, add(to, sc(q, r2)), a2, add(to, sc(p, r2)), a2);
            p = q;
        }
    }

    void line(double[] c, double[] a, double[] b, double r, double al) {
        cone(c, c, a, b, r, r, al, al, 4);
    }

    void spark(double[] c, double[] p, double r, double a) {
        cone(c, c, p, v(p[0], p[1] + r * 1.3, p[2]), r, 0, a, a, 4);
        cone(c, c, p, v(p[0], p[1] - r * 1.3, p[2]), r, 0, a, a, 4);
    }

    void ball(double[] c, double[] p, double r, double a) {
        int rows = r < .6 ? 5 : 10, columns = r < .6 ? 10 : 18;
        for (int i = 0; i < rows; i++) {
            for (int k = 0; k < columns; k++) {
                double a1 = Math.PI * i / rows, a2 = Math.PI * (i + 1) / rows, b1 = TAU * k / columns, b2 = TAU * (k + 1) / columns;
                quad(c, c, globe(p, r, a1, b1), a, globe(p, r, a1, b2), a, globe(p, r, a2, b2), a, globe(p, r, a2, b1), a);
            }
        }
    }

    private static double[] globe(double[] p, double r, double x, double y) {
        return v(p[0] + Math.sin(x) * Math.cos(y) * r, p[1] + Math.cos(x) * r, p[2] + Math.sin(x) * Math.sin(y) * r);
    }

    void hoop(double[] c, double[] p, double[] nm, double r, double w, double a) {
        if (r <= .01 || w <= 0) return;
        int segments = Math.max(16, Math.min(72, (int) (r * 14)));
        double[] s = norm(cross(nm, Math.abs(nm[1]) > .99 ? L : U)), u = cross(nm, s), d1 = sd(s, u, 0, 1);
        for (int i = 0; i < segments; i++) {
            double[] d2 = sd(s, u, TAU * (i + 1) / segments, 1);
            for (int k = 0; k < 4; k++) {
                double s1 = TAU * k / 4, s2 = TAU * (k + 1) / 4;
                quad(c, c, tube(p, nm, r, w, d1, s1), a, tube(p, nm, r, w, d1, s2), a, tube(p, nm, r, w, d2, s2), a, tube(p, nm, r, w, d2, s1), a);
            }
            d1 = d2;
        }
    }

    private static double[] tube(double[] p, double[] nm, double r, double w, double[] o, double g) {
        double k = r + Math.cos(g) * w, q = Math.sin(g) * w;
        return v(p[0] + o[0] * k + nm[0] * q, p[1] + o[1] * k + nm[1] * q, p[2] + o[2] * k + nm[2] * q);
    }

    /** A solid block with its own light and shade. {@code a}, {@code b} and {@code d} run from its middle to its faces. */
    void box(double[] c, double[] p, double[] a, double[] b, double[] d) {
        double[][] k = new double[8][];
        for (int i = 0; i < 8; i++) {
            k[i] = v(p[0] + ((i & 1) != 0 ? a[0] : -a[0]) + ((i & 2) != 0 ? b[0] : -b[0]) + ((i & 4) != 0 ? d[0] : -d[0]),
                    p[1] + ((i & 1) != 0 ? a[1] : -a[1]) + ((i & 2) != 0 ? b[1] : -b[1]) + ((i & 4) != 0 ? d[1] : -d[1]),
                    p[2] + ((i & 1) != 0 ? a[2] : -a[2]) + ((i & 2) != 0 ? b[2] : -b[2]) + ((i & 4) != 0 ? d[2] : -d[2]));
        }
        side(c, a, -1, k[0], k[2], k[6], k[4]);
        side(c, a, 1, k[1], k[3], k[7], k[5]);
        side(c, b, -1, k[0], k[1], k[5], k[4]);
        side(c, b, 1, k[2], k[3], k[7], k[6]);
        side(c, d, -1, k[0], k[1], k[3], k[2]);
        side(c, d, 1, k[4], k[5], k[7], k[6]);
    }

    private void side(double[] c, double[] way, int sign, double[] p1, double[] p2, double[] p3, double[] p4) {
        double[] m = norm(way);
        double y = m[1] * sign, x = Math.abs(m[0]);
        double[] s = sc(c, .72 + (y > 0 ? .28 * y : .26 * y) + (x > .5 ? -.1 * x : 0));
        quad(s, s, p1, 1, p2, 1, p3, 1, p4, 1);
    }

    /** A small tumbling lump. */
    void lump(double[] c, double[] p, double z, double s) {
        double[] a = around(s), b0 = around(s + Math.PI / 2);
        double q = s * 1.3;
        double[] b = add(sc(U, Math.cos(q)), sc(b0, Math.sin(q))), d = sub(sc(b0, Math.cos(q)), sc(U, Math.sin(q)));
        box(c, p, sc(a, z), sc(b, z * .8), sc(d, z * .9));
    }

    void column(double[] b, double r1, double y1, double r2, double y2, double[] c) {
        for (int i = 0; i < 20; i++) {
            double g = TAU * i / 20;
            double[] s = sc(c, .62 + .38 * Math.max(0, Math.sin(g + .9))), p = around(g), q = around(TAU * (i + 1) / 20);
            double[] low = add(b, v(0, y1, 0)), high = add(b, v(0, y2, 0));
            quad(s, s, add(low, sc(p, r1)), 1, add(low, sc(q, r1)), 1, add(high, sc(q, r2)), 1, add(high, sc(p, r2)), 1);
        }
    }

    void glyph(double[] c, double[] q, double[] x, double[] y, double s, char letter, double a) {
        String dots = GLYPHS.get(letter);
        if (dots == null) return;
        for (int i = 0; i < 15; i++) {
            if (dots.charAt(i) != '1') continue;
            double[] o = add(add(q, sc(x, (i % 3 - 1.5) * s)), sc(y, (2.5 - i / 3) * s)), dx = sc(x, s * .9), dy = sc(y, -s * .9);
            quad(c, c, o, a, add(o, dx), a, add(add(o, dx), dy), a, add(o, dy), a);
        }
    }

    /** A soft round cloud facing the player. */
    void puff(double[] q, double r, double[] c, double a) {
        for (int i = 0; i < 10; i++) {
            double[] p = sd(cam[0], cam[1], TAU * i / 10, r), n = sd(cam[0], cam[1], TAU * (i + 1) / 10, r);
            double[] half = add(q, sc(p, .55)), next = add(q, sc(n, .55));
            quad(c, c, q, a, q, a, next, a * .8, half, a * .8);
            quad(c, c, half, a * .8, next, a * .8, add(q, n), 0, add(q, p), 0);
        }
    }

    /** A bubble facing the player: a rim and a glint. */
    void bubble(double[] q, double r, double[] c, double a) {
        for (int i = 0; i < 8; i++) {
            double[] p = sd(cam[0], cam[1], TAU * i / 8, r), n = sd(cam[0], cam[1], TAU * (i + 1) / 8, r);
            quad(c, c, add(q, sc(p, .78)), a, add(q, sc(n, .78)), a, add(q, n), a, add(q, p), a);
        }
        double[] g = add(q, add(sc(cam[0], -.35 * r), sc(cam[1], .35 * r))), x = sc(cam[0], r * .16), y = sc(cam[1], r * .16);
        quad(c, c, sub(sub(g, x), y), a, sub(add(g, x), y), a, add(add(g, x), y), a, add(sub(g, x), y), a);
    }
}
