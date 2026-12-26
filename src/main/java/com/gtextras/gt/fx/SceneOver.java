package com.gtextras.gt.fx;

import static com.gtextras.gt.fx.Vecs.*;

/** Shapes that cover what is behind them only in part, like water, clouds and shadows. */
final class SceneOver {

    private final EffectPen pen;
    private final SceneState state;
    private final double T;

    SceneOver(EffectPen pen, SceneState state) {
        this.pen = pen;
        this.state = state;
        this.T = state.time();
    }

    void draw(SceneShape p, double l) {
        switch (p.kind) {
            case ANSWER -> answer(p, l);
            case COILS -> coils(p, l);
            case LIQUID -> liquid(p, l);
            case FALL -> fall(p, l);
            case GLOBE -> globe(p, l);
            case CLOUD -> cloud(p, l);
            case MIST -> mist(p, l * state.turn(p.part));
            case VOIDPIT -> voidpit(p, l);
            case HOLE -> pen.ball(v(.004, .002, .01), p.f, p.hole == 0 ? p.r : p.hole, l);
            default -> {}
        }
    }

    private void answer(SceneShape p, double l) {
        double x = p.m[0], y = p.m[1], tall = y * 2;
        double[] dark = { .012, .02, .03 }, c = br(p.c, .15), right = pen.mirrored ? sc(L, -1) : L, o = add(p.f, v(0, 0, .012));
        pen.quad(dark, dark, add(p.f, v(-x, -y, 0)), .96 * l, add(p.f, v(x, -y, 0)), .96 * l, add(p.f, v(x, y, 0)), .96 * l, add(p.f, v(-x, y, 0)), .96 * l);
        if (state.shown() <= .66) {
            int dots = floor(T / 14) % 5;
            for (int i = 0; i < Math.min(3, dots); i++) {
                double z = tall * .075;
                double[] q = add(o, sc(right, (i - 1) * tall * .3));
                pen.quad(c, c, add(q, v(-z, -z, 0)), l, add(q, v(z, -z, 0)), l, add(q, v(z, z, 0)), l, add(q, v(-z, z, 0)), l);
            }
            return;
        }
        double f = Math.min(1, (state.shown() - .66) * 14) * l, s = tall * .15;
        pen.glyph(c, add(o, sc(right, -s * 2.1)), right, U, s, '4', f);
        pen.glyph(c, add(o, sc(right, s * 2.1)), right, U, s, '2', f);
    }

    private void coils(SceneShape p, double l) {
        if (p.cells.isEmpty()) return;
        double[] c = br(black(p.heat), .3);
        for (int i = 0; i < Math.min(20, Math.ceil(p.cells.size() * .6)); i++) {
            double ck = T * .011 * (.8 + .4 * hash(i * 5)) + hash(i * 3) * 5;
            int lap = floor(ck), s = i * 37 + lap * 11;
            double k = ck - lap;
            SceneShape.Cell cell = p.cells.get((int) (hash(s) * p.cells.size()));
            int[] f = cell.open.get((int) (hash(s + 1) * cell.open.size()));
            if (f[0] == 1 && f[1] < 0) continue;
            double[] q = cell.p.clone();
            q[f[0]] += f[1] * (.55 + .3 * k);
            q[1] += k * 1.1;
            puff(q, .22 + .4 * k, c, Math.min(1, k * 5) * (1 - k) * .13 * l * state.spool());
        }
    }

    private void puff(double[] q, double r, double[] c, double a) {
        if (a < .004) return;
        pen.face(q);
        pen.puff(q, r, c, a);
    }

    private double surface(SceneShape p, double x, double z) {
        return .05 * Math.sin(x * 2.1 + T * .09 * p.s) + .04 * Math.sin(z * 2.7 - T * .07 * p.s) + .02 * Math.sin((x + z) * 5 + T * .16);
    }

    private void liquid(SceneShape p, double l) {
        double h = 2 * p.m[1] * l, y0 = p.f[1] - p.m[1], x = p.m[0], z = p.m[2], al = p.a * p.clear;
        if (h < .03) return;
        double[] c = p.c, deep = sc(c, .55);
        int steps = 28;
        double[][] edge = new double[steps][];
        for (int i = 0; i < steps; i++) {
            if (p.part.round) {
                edge[i] = new double[] { Math.cos(TAU * i / steps) * x, Math.sin(TAU * i / steps) * z };
                continue;
            }
            double t = (i % 7) / 7.0 * 2 - 1;
            edge[i] = i < 7 ? new double[] { t * x, -z } : i < 14 ? new double[] { x, t * z } : i < 21 ? new double[] { -t * x, z } : new double[] { -x, -t * z };
        }
        for (int i = 0; i < steps; i++) {
            double[] a = edge[i], b = edge[(i + 1) % steps];
            pen.quad(deep, c, v(p.f[0] + a[0], y0, p.f[2] + a[1]), al * .8, v(p.f[0] + b[0], y0, p.f[2] + b[1]), al * .8,
                    v(p.f[0] + b[0], y0 + h + surface(p, b[0], b[1]), p.f[2] + b[1]), al * .8, v(p.f[0] + a[0], y0 + h + surface(p, a[0], a[1]), p.f[2] + a[1]), al * .8);
            for (int j = 0; j < 4; j++) {
                double q0 = j / 4.0, q1 = (j + 1) / 4.0, light = .75 + .5 * (.5 + .5 * Math.sin(a[0] * q1 * 2.1 + T * .09 * p.s + a[1] * q1 * 2.3));
                double[] col = br(sc(c, Math.min(1.15, light)), Math.max(0, light - 1.05));
                pen.quad(col, col, top(p, y0 + h, a, q0), al * 1.25, top(p, y0 + h, b, q0), al * 1.25, top(p, y0 + h, b, q1), al * 1.25, top(p, y0 + h, a, q1), al * 1.25);
            }
        }
        double[] rim = br(c, .65);
        for (int i = 0; i < p.amount(0); i++) {
            double ck = T * .013 * p.s * (.7 + .7 * hash(i * 5)) + hash(i * 3);
            int lap = floor(ck), s = i * 71 + lap * 19;
            double k = ck - lap, far = Math.sqrt(hash(s)), g = hash(s + 1) * TAU;
            double bx = p.part.round ? Math.cos(g) * far * x * .85 : (hash(s) * 2 - 1) * x * .88, bz = p.part.round ? Math.sin(g) * far * z * .85 : (hash(s + 1) * 2 - 1) * z * .88;
            double r = p.w * (.4 + .9 * hash(s + 2)) * (.5 + .6 * k), high = y0 + h + surface(p, bx, bz);
            bx += .05 * Math.sin(T * .1 + i);
            double pop = Math.max(0, (k - .93) / .07);
            bubble(v(p.f[0] + bx, k < .93 ? ler(k / .93, y0 + .05, high) : high + r * .5, p.f[2] + bz), r * (1 + pop * .9), rim, .82 * (1 - pop) * l);
        }
    }

    private double[] top(SceneShape p, double y, double[] edge, double k) {
        double x = edge[0] * k, z = edge[1] * k;
        return v(p.f[0] + x, y + surface(p, x, z), p.f[2] + z);
    }

    private void bubble(double[] q, double r, double[] c, double a) {
        if (a < .02) return;
        pen.face(q);
        pen.bubble(q, r, c, a);
    }

    private void fall(SceneShape p, double l) {
        double dx = p.e[0] - p.f[0], dz = p.e[2] - p.f[2], h = p.r;
        for (int i = 0; i < p.amount(26); i++) {
            double ck = T * .045 * p.s * (.85 + .3 * hash(i * 5)) / Math.sqrt(Math.max(.4, h)) + hash(i * 3);
            int lap = floor(ck), s = i * 47 + lap * 13;
            double k = ck - lap, u = hash(s), length = .12 + .5 * k * Math.min(1, h / 3);
            double[] q = v(p.f[0] + dx * u + (hash(s + 1) - .5) * p.o, p.f[1] - h * k * k, p.f[2] + dz * u + (hash(s + 2) - .5) * p.o), c = p.d == null ? p.c : lp(p.c, p.d, k);
            pen.cone(c, br(c, .4), v(q[0], Math.min(p.f[1], q[1] + length), q[2]), q, p.w * .3, p.w, .25 * l, .85 * l, 4);
            if (k > .9 && i % 2 == 1) bubble(v(q[0], p.f[1] - h, q[2]), .16 * (k - .9) * 10 + .03, br(c, .5), .6 * (1 - (k - .9) * 10) * l);
        }
    }

    private void globe(SceneShape p, double l) {
        double[] q = add(p.f, v(0, .07 * Math.sin(T * .06), 0));
        double r = p.r * l;
        pen.face(q);
        for (int i = 0; i < 12; i++) {
            for (int k = 0; k < 20; k++) {
                double[] a = drop(i, k), n = add(q, sc(a, r * wobble(a)));
                double facing = dot(a, pen.cam[2]);
                if (facing < -.05) continue;
                double[] b = drop(i, k + 1), d = drop(i + 1, k + 1), e = drop(i + 1, k);
                double rim = 1 - facing, al = .35 + .4 * rim;
                double[] c = br(sc(p.c, .7 + .3 * facing), facing > .93 ? .7 : rim * .35);
                pen.quad(c, c, n, al, add(q, sc(b, r * wobble(b))), al, add(q, sc(d, r * wobble(d))), al, add(q, sc(e, r * wobble(e))), al);
            }
        }
    }

    private static double[] drop(int i, int k) {
        double x = Math.PI * i / 12, y = TAU * k / 20;
        return v(Math.sin(x) * Math.cos(y), Math.cos(x), Math.sin(x) * Math.sin(y));
    }

    private double wobble(double[] w) {
        return 1 + .05 * Math.sin(w[0] * 5 + T * .11) + .04 * Math.sin(w[1] * 6 - T * .09);
    }

    private void cloud(SceneShape p, double l) {
        for (int i = 0; i < p.amount(44); i++) {
            double ck = T * .006 * p.s * (.8 + .4 * hash(i * 5)) + hash(i * 3);
            int lap = floor(ck), s = i * 37 + lap * 11;
            double k = ck - lap, g = hash(s) * TAU + k * k * 5, r = ler(ease(k), p.r, .25);
            double[] q = add(p.f, v(Math.cos(g) * r, p.w * (1 - k) * (.4 + hash(s + 1)) + .4 * Math.sin(s), Math.sin(g) * r));
            puff(q, ler(k, .95, .25) * (.7 + .6 * hash(s + 3)), sc(p.c, .725 + .175 * hash(s + 2)), Math.min(1, k * 5) * Math.min(1, (1 - k) * 6) * .62 * l);
        }
    }

    private void voidpit(SceneShape p, double l) {
        double[] in = { .004, 0, .01 }, middle = add(p.f, v(0, -.01, 0));
        for (int i = 0; i < 40; i++) {
            pen.quad(v(.05, .01, .09), in, add(p.f, sc(around(TAU * i / 40), p.r)), l, add(p.f, sc(around(TAU * (i + 1) / 40), p.r)), l, middle, l, middle, l);
        }
    }

    private void mist(SceneShape p, double l) {
        for (int i = 0; i < p.amount(20); i++) {
            double ck = T * .01 * p.s * (.8 + .4 * hash(i * 5)) + hash(i * 3);
            int lap = floor(ck), s = i * 37 + lap * 11;
            double k = ck - lap, g = hash(s) * TAU;
            puff(add(p.f, v(Math.cos(g) * p.r * (.3 + k), p.w * k, Math.sin(g) * p.r * (.3 + k))), (.14 + .3 * k) * (p.st == 0 ? 1 : p.st), p.c,
                    Math.min(1, k * 6) * (1 - k) * .55 * l);
        }
    }
}
