package com.gtextras.gt.fx;

import static com.gtextras.gt.fx.Vecs.*;

/** Shapes that look like real things: they hide what is behind them and have a light and a dark side. */
final class SceneSolid {

    /** How far into its round a striking piston lands. */
    static final double STRIKE = .12;

    private static final double[] YELLOW = { 1, .77, .18 }, BROWN = { .17, .12, .09 }, WING = { .86, .93, 1 };

    private final EffectPen pen;
    private final SceneState state;
    private final double T;

    SceneSolid(EffectPen pen, SceneState state) {
        this.pen = pen;
        this.state = state;
        this.T = state.time();
    }

    void draw(SceneShape p, double l) {
        switch (p.kind) {
            case LOGS -> logs(p);
            case BUILD -> build(p);
            case ROTOR -> rotor(p);
            case BRAIN -> brain(p);
            case LAUNCH -> launch(p);
            case CAPSULE -> capsule(p);
            case BEES -> bees(p);
            case DRONE -> drone(p);
            case HAMMER -> hammer(p);
            case SLAB -> slab(p);
            case PISTON -> piston(p);
            case DEBRIS -> {
                if (p.part.stones == null) for (int i = 0; i < p.amount(14); i++) rubble(p, i);
            }
            case FLOCS -> flocs(p);
            case DRUM -> drum(p);
            case WAFERS -> wafers(p);
            case DISK -> hole(p, l);
            default -> {}
        }
    }

    private static final int HOLE_ROWS = 40, HOLE_COLUMNS = 72;
    private static final double[] VOID = { .004, .002, .006 }, RIM = { .7, .85, 1 }, HEART = { 1, .995, .97 };

    /** The hole itself, a smooth ball around its blocks. It is not there for a player who comes close, so the controller and hatches can be used. */
    private void hole(SceneShape p, double l) {
        if (p.st == 0) return;
        boolean out = p.mode("out");
        double[] middle = v(p.f[0], p.f[1] + p.o, p.f[2]);
        if (len(sub(pen.eye, middle)) < p.st + SceneGlow.NEAR) return;
        if (!out) dense(p, l);
        double r = p.st * (.9 + .1 * l);
        for (int i = 0; i < HOLE_ROWS; i++) {
            for (int k = 0; k < HOLE_COLUMNS; k++) {
                double[] m = way(i + .5, k + .5);
                if (dot(m, view(middle, m, r)) < -.12) continue;
                double[] a = way(i, k), b = way(i, k + 1), c = way(i + 1, k + 1), d = way(i + 1, k);
                if (!out) {
                    pen.quad(VOID, VOID, add(middle, sc(a, r)), 1, add(middle, sc(b, r)), 1, add(middle, sc(c, r)), 1, add(middle, sc(d, r)), 1);
                    continue;
                }
                double[] top = way(i, k + .5), low = way(i + 1, k + .5);
                pen.quad(shine(top, view(middle, top, r)), shine(low, view(middle, low, r)), add(middle, sc(a, r)), 1, add(middle, sc(b, r)), 1, add(middle, sc(c, r)), 1, add(middle, sc(d, r)), 1);
            }
        }
    }

    private static final int DENSE_BANDS = 16;

    /** The dense part of a black hole's disk: it hides the blocks it runs around and gets thin towards its edge, with the same streaks as the light further out. */
    private void dense(SceneShape p, double l) {
        double half = p.part.denseHalf, full = p.part.denseTo;
        if (half <= 0) return;
        pen.face(p.f);
        int steps = SceneGlow.DISK_STEPS;
        double from = p.st * .85, to = full + (p.w - full) * .62;
        double[][][] colors = new double[steps][DENSE_BANDS + 1][], high = new double[steps][DENSE_BANDS + 1][], low = new double[steps][DENSE_BANDS + 1][];
        for (int i = 0; i < steps; i++) {
            double g = TAU * i / steps;
            double[] way = around(g);
            for (int j = 0; j <= DENSE_BANDS; j++) {
                double r = ler((double) j / DENSE_BANDS, from, to), k = cl((r - p.r) / (p.w - p.r), 0, 1);
                double tall = r <= full ? half : half * Math.sqrt(Math.max(0, 1 - Math.pow((r - full) / (to - full), 1.3)));
                double band = k * SceneGlow.DISK_BANDS;
                int b = Math.min(SceneGlow.DISK_BANDS - 1, (int) band);
                double light = ler(band - b, SceneGlow.diskLight(pen, T, p, g, b, false), SceneGlow.diskLight(pen, T, p, g, b + 1, false));
                double shine = Math.min(1, light * .62) * (r < p.r ? .3 : 1);
                colors[i][j] = sc(SceneGlow.diskColor(p, Math.min(1, k * .95 + .1)), l * (.14 + .86 * shine) * (1 - .3 * (double) j / DENSE_BANDS));
                high[i][j] = add(add(p.f, sc(way, r)), v(0, tall, 0));
                low[i][j] = add(add(p.f, sc(way, r)), v(0, -tall, 0));
            }
        }
        for (int i = 0; i < steps; i++) {
            int n = (i + 1) % steps;
            for (int j = 0; j < DENSE_BANDS; j++) {
                pen.patch(high[i][j], colors[i][j], high[n][j], colors[n][j], high[n][j + 1], colors[n][j + 1], high[i][j + 1], colors[i][j + 1]);
                pen.patch(low[i][j], colors[i][j], low[n][j], colors[n][j], low[n][j + 1], colors[n][j + 1], low[i][j + 1], colors[i][j + 1]);
            }
        }
    }

    private double[] view(double[] middle, double[] w, double r) {
        return norm(sub(pen.eye, add(middle, sc(w, r))));
    }

    private double[] shine(double[] w, double[] view) {
        double grain = .07 * Math.sin(w[0] * 6 + T * .03) * Math.sin(w[1] * 7 - T * .023) * Math.sin(w[2] * 6 + T * .027);
        return lp(RIM, HEART, cl(Math.pow(cl(dot(w, view), 0, 1), .55) + grain, 0, 1));
    }

    private static double[] way(double row, double column) {
        double x = Math.PI * row / HOLE_ROWS, y = TAU * column / HOLE_COLUMNS;
        return v(Math.sin(x) * Math.cos(y), Math.cos(x), Math.sin(x) * Math.sin(y));
    }

    /** How wide a capsule is at this height, both from 0 to 1. */
    static double capsule(double k) {
        return k < .12 ? .92 + .08 * Math.sin(k / .12 * Math.PI / 2) : k < .75 ? ler((k - .12) / .63, 1, .52) : ler((k - .75) / .25, .52, .26);
    }

    /** Where a piece of rubble is now, and its angle. */
    static double[] fall(SceneShape p, int i, double time) {
        double ck = time * .02 * p.s * (.85 + .3 * hash(i * 5)) + hash(i * 3);
        int s = i * 61 + floor(ck) * 23;
        double k = ck - Math.floor(ck);
        return new double[] { p.f[0] + (hash(s) * 2 - 1) * p.m[0], p.f[1] - p.m[1] * k * k, p.f[2] + (hash(s + 2) * 2 - 1) * p.m[2], time * .1 + s % 97, s, k };
    }

    private void rubble(SceneShape p, int i) {
        double[] q = fall(p, i, T);
        int s = (int) q[4];
        pen.lump(hash(s + 4) > .75 && p.d != null ? p.d : sc(p.c, .75 + .4 * hash(s + 5)), q, p.w * (.55 + .9 * hash(s + 3)), q[3]);
    }

    private void logs(SceneShape p) {
        double length = p.e[0] - p.f[0], r = p.r, c = state.shown(), k = ease((c - .12) / .7), up = c < .06 ? c / .06 : c > .95 ? (1 - c) / .05 : 1;
        double[][] rows = { { -1, 0 }, { 0, 0 }, { 1, 0 }, { -.5, .87 }, { .5, .87 }, { 0, 1.74 } };
        for (int j = 0; j < rows.length; j++) {
            for (int s = 0; s < 2; s++) {
                double x0 = p.f[0] + length * (s * .5 + .015), x1 = x0 + length * .47, burnt = ease(k * 1.5 - hash(j * 3 + s) * .5), R = r * .97 * up;
                double hot = Math.max(0, Math.sin(Math.PI * burnt)) * .55 * (.7 + .3 * Math.sin(T * .13 + j * 2 + s));
                double[] bark = lp(lp(sc(p.c, .85 + .3 * hash(j * 5 + s)), v(.07, .065, .07), burnt), v(1, .35, .08), hot), end = lp(v(.78, .6, .38), v(.12, .1, .1), burnt);
                double y = p.f[1] + rows[j][1] * r * 2, z = p.f[2] + rows[j][0] * r * 2;
                for (int i = 0; i < 8; i++) {
                    double a = TAU * i / 8, b = TAU * (i + 1) / 8;
                    double[] shade = sc(bark, .6 + .4 * Math.max(0, Math.sin(a + .4)));
                    pen.quad(shade, shade, bark(x0, y, z, a, R), 1, bark(x0, y, z, b, R), 1, bark(x1, y, z, b, R), 1, bark(x1, y, z, a, R), 1);
                    for (double x : new double[] { x0, x1 }) pen.quad(end, end, bark(x, y, z, a, R), 1, bark(x, y, z, b, R), 1, v(x, y, z), 1, v(x, y, z), 1);
                }
            }
        }
    }

    private static double[] bark(double x, double y, double z, double g, double r) {
        return v(x, y + Math.sin(g) * r, z + Math.cos(g) * r);
    }

    private void build(SceneShape p) {
        double c = state.shown(), k = c > .94 ? 5.3 : c / .94 * 5.3, z = p.r * (c > .97 ? 1 - ease((c - .97) / .03) : 1), g = T * .012 * p.s;
        if (k <= 0) return;
        double[] a = around(g), b = around(g + Math.PI / 2);
        piece(p.f, a, b, z, v(.42, .45, .52), .08, .5 * ease(k), .08, .5 * ease(k), 0, 0);
        if (k > 1) {
            double h = .26 * ease(k - 1);
            piece(p.f, a, b, z, v(.26, .29, .36), .16 + h, .36, h, .36, 0, 0);
        }
        if (k > 2) {
            double h = .3 * ease(k - 2);
            for (int i = 0; i < 4; i++) piece(p.f, a, b, z, v(.82, .6, .22), .16 + h, .07, h, .07, (i & 1) == 0 ? -.42 : .42, i < 2 ? -.42 : .42);
        }
        if (k > 3) {
            double h = .12 * ease(k - 3);
            piece(p.f, a, b, z, v(.25, .8, .95), .72 + h * .5, .25 * ease(k - 3), h, .25 * ease(k - 3), 0, 0);
        }
        if (k > 4) piece(p.f, a, b, z, v(.62, .66, .74), 1.35 - .4 * ease(k - 4), .46, .06, .46, 0, 0);
    }

    private void piece(double[] q, double[] a, double[] b, double z, double[] c, double y, double w, double h, double d, double o, double o2) {
        pen.box(c, add(add(q, v(0, y * z, 0)), add(sc(a, o * z), sc(b, o2 * z))), sc(a, w * z), v(0, h * z, 0), sc(b, d * z));
    }

    private void rotor(SceneShape p) {
        double g0 = T * .14 * p.s, h = p.w;
        int blades = p.amount(4);
        pen.box(sc(p.c, .75), p.f, sc(around(g0), .09), v(0, h * .5, 0), sc(around(g0 + Math.PI / 2), .09));
        for (int i = 0; i < blades; i++) {
            double[] w = around(g0 + TAU * i / blades), s = around(g0 + TAU * i / blades + Math.PI / 2), t = norm(add(U, sc(s, .7)));
            pen.box(p.c, add(p.f, sc(w, p.r * .52)), sc(w, p.r * .48), sc(t, h * .5), sc(cross(w, t), .035));
        }
    }

    private static final int BRAIN_ROWS = 22, BRAIN_COLUMNS = 36;

    private void brain(SceneShape p) {
        double beat = 1 + .025 * Math.sin(T * .12 * p.s);
        double[] q = add(p.f, v(0, .06 * Math.sin(T * .05), 0));
        double[][][] at = new double[BRAIN_ROWS + 1][BRAIN_COLUMNS + 1][], way = new double[BRAIN_ROWS + 1][BRAIN_COLUMNS + 1][];
        double[][] fold = new double[BRAIN_ROWS + 1][BRAIN_COLUMNS + 1];
        for (int i = 0; i <= BRAIN_ROWS; i++) {
            for (int j = 0; j <= BRAIN_COLUMNS; j++) {
                double t = Math.PI * i / BRAIN_ROWS, f = TAU * j / BRAIN_COLUMNS;
                double[] w = v(Math.sin(t) * Math.cos(f), Math.cos(t), Math.sin(t) * Math.sin(f));
                double x = Math.abs(w[0]), split = Math.exp(-w[0] * w[0] / .012);
                double g = Math.sin(9 * w[2] + 3.2 * Math.sin(6 * w[1] + 4 * x)) * Math.sin(8 * w[1] + 2.6 * Math.sin(5 * w[2] + 7 * x));
                double d = 1 + .055 * g - .2 * split * Math.max(0, w[1] + .35), y = w[1] < 0 ? w[1] * .72 : w[1];
                at[i][j] = add(q, sc(v(w[0] * .84 * d, y * .8 * d, w[2] * 1.04 * d), p.r * beat));
                fold[i][j] = g - 1.2 * split;
                way[i][j] = w;
            }
        }
        for (int i = 0; i < BRAIN_ROWS; i++) {
            for (int j = 0; j < BRAIN_COLUMNS; j++) {
                double shade = .62 + .26 * way[i][j][1] + .12 * way[i][j][0];
                pen.quad(sc(p.c, Math.max(.25, shade + .24 * fold[i][j])), sc(p.c, Math.max(.25, shade + .24 * fold[i + 1][j + 1])), at[i][j], 1, at[i][j + 1], 1,
                        at[i + 1][j + 1], 1, at[i + 1][j], 1);
            }
        }
        double[] stem = sc(p.c, .72);
        pen.box(stem, add(q, v(0, -p.r * .72, -p.r * .12)), v(p.r * .14, 0, 0), v(0, p.r * .32, 0), v(0, 0, p.r * .14));
        pen.lump(stem, add(q, v(0, -p.r * .52, -p.r * .62)), p.r * .3, .4);
    }

    private void launch(SceneShape p) {
        double c = pm(T / (p.sp == 0 ? 80 : p.sp), 1);
        if (c >= .62) return;
        double[] al = sub(p.e, p.f), w = norm(al), u = across(w), s = cross(w, u);
        double k = c < .5 ? 0 : Math.pow((c - .5) / .12, 1.7), z = p.r * .17 * Math.min(1, c * 8);
        double[] q = add(p.f, sc(al, k));
        pen.box(v(.3, .32, .38), q, sc(u, z), sc(s, z), sc(w, z * 2.4));
        pen.box(v(.85, .6, .3), add(q, sc(w, z * 2.7)), sc(u, z * .6), sc(s, z * .6), sc(w, z * .5));
    }

    private static final double[] CAPSULE = { 0, .05, .12, .28, .44, .6, .75, .86, 1 };

    private void capsule(SceneShape p) {
        double c = state.shown(), open = c < .3 ? 0 : c < .86 ? ease((c - .3) / .25) : 1 - ease((c - .86) / .1);
        double up = c > .97 ? 1 - ease((c - .97) / .03) : ease(Math.min(1, c / .04));
        if (up < .05) return;
        for (int h = 0; h < 2; h++) {
            int side = h == 1 ? -1 : 1;
            for (int i = 0; i < 14; i++) {
                double g0 = (h == 1 ? Math.PI / 2 : -Math.PI / 2) + Math.PI * i / 14, g1 = g0 + Math.PI / 14;
                double shade = .7 + .3 * Math.max(0, Math.sin(g0 + Math.PI / 28 + .8));
                for (int j = 0; j < CAPSULE.length - 1; j++) {
                    double[] col = CAPSULE[j] < .12 ? v(.2, .17, .16) : j == 4 ? sc(v(.75, .3, .16), shade) : sc(p.c, shade * (i % 5 == 0 ? .8 : 1));
                    pen.quad(col, col, shell(p, side, open, up, g0, CAPSULE[j]), 1, shell(p, side, open, up, g1, CAPSULE[j]), 1,
                            shell(p, side, open, up, g1, CAPSULE[j + 1]), 1, shell(p, side, open, up, g0, CAPSULE[j + 1]), 1);
                }
            }
        }
    }

    private static double[] shell(SceneShape p, int side, double open, double up, double g, double k) {
        double r = capsule(k) * p.r * up, x = Math.cos(g) * r, y = k * p.w * up, lean = open * .5;
        return add(p.f, v(side * open * p.r * .95 + x * Math.cos(lean) + side * y * Math.sin(lean), y * Math.cos(lean), Math.sin(g) * r));
    }

    private double[] bee(SceneShape p, int i, double t) {
        double h = hash(i * 7 + 1), h3 = hash(i * 13 + 3), g = t * (.6 + .5 * h) * (i % 2 == 1 ? 1 : -1) + hash(i * 11 + 2) * TAU;
        double wave = Math.sin(t * 1.7 + h3 * 9), r = p.tp < 0 ? .55 + .4 * wave : ler(.5 + .5 * wave, p.tp, 1);
        return v(p.f[0] + Math.cos(g) * p.m[0] * r + .12 * Math.sin(t * 9), p.f[1] + Math.sin(t * (1.1 + h3) + h * 9) * p.m[1] * .85 + .06 * Math.sin(t * 13),
                p.f[2] + Math.sin(g) * p.m[2] * r);
    }

    private void bees(SceneShape p) {
        for (int i = 0; i < p.amount(10); i++) {
            double t = T * .03 * p.s, z = p.w * (.85 + .3 * hash(i * 7 + 1));
            double[] q = bee(p, i, t), w = norm(sub(bee(p, i, t + .05), q));
            w = norm(v(w[0], w[1] * .4, w[2]));
            double[] s = norm(cross(U, w)), u = cross(w, s);
            stripe(YELLOW, q, w, s, u, z, .95, .9);
            stripe(BROWN, q, w, s, u, z, .42, 1);
            stripe(YELLOW, q, w, s, u, z, 0, 1.05);
            stripe(BROWN, q, w, s, u, z, -.42, 1);
            stripe(YELLOW, q, w, s, u, z, -.85, .8);
            pen.box(BROWN, add(q, add(sc(w, 1.4 * z), sc(u, z * .05))), sc(s, z * .4), sc(u, z * .4), sc(w, z * .22));
            double flap = Math.sin(T * 2.6 + i) * .9;
            for (int k = -1; k <= 1; k += 2) {
                double[] root = add(q, sc(u, z * .6)), out = norm(add(sc(s, k * Math.cos(flap)), sc(u, .35 + Math.sin(flap) * .8)));
                double[] tip = add(root, sc(out, z * 1.7)), wide = sc(w, z * .55);
                pen.quad(WING, WING, add(root, wide), 1, sub(root, wide), 1, sub(tip, wide), 1, add(tip, wide), 1);
            }
        }
    }

    private void stripe(double[] c, double[] q, double[] w, double[] s, double[] u, double z, double at, double size) {
        pen.box(c, add(q, sc(w, at * z)), sc(s, z * .62 * size), sc(u, z * .58 * size), sc(w, z * .23));
    }

    private void drone(SceneShape p) {
        double c = pm(T, 520), h = 0, out = 0, spin = 1, tilt = 0, away = 14;
        boolean load = false;
        if (c < 60) {
            spin = c / 60;
        } else if (c < 130) {
            h = ease((c - 60) / 70) * p.w;
        } else if (c < 200) {
            h = p.w + (c - 130) * .02;
            out = Math.pow((c - 130) / 70, 2) * away;
            tilt = .35 * Math.min(1, (c - 130) / 15);
        } else if (c < 300) {
            return;
        } else if (c < 380) {
            out = Math.pow((380 - c) / 80, 2) * away;
            h = p.w + (380 - c) * .018;
            tilt = -.3 * Math.min(1, (380 - c) / 20);
            load = true;
        } else if (c < 460) {
            h = ease((460 - c) / 80) * p.w;
            load = true;
        } else {
            spin = Math.max(0, 1 - (c - 460) / 50);
            load = c < 500;
        }
        double r = p.r;
        double[] w = around(Math.toRadians(p.part.yaw)), s = norm(cross(U, w));
        double[] q = add(add(p.f, sc(w, out)), v(0, h + r * .42 + (h > 0 ? .015 * Math.sin(T * .3) : 0), 0)), u = norm(add(U, sc(w, Math.sin(tilt)))), f = cross(s, u);
        if (dot(f, w) < 0) f = sc(f, -1);
        double[] body = { .16, .18, .22 }, arm = { .36, .39, .45 };
        pen.box(body, q, sc(s, r * .34), sc(u, r * .15), sc(f, r * .46));
        pen.box(p.c, add(q, sc(u, r * .17)), sc(s, r * .2), sc(u, r * .04), sc(f, r * .3));
        pen.box(v(.1, .75, .95), add(q, sc(f, r * .47)), sc(s, r * .12), sc(u, r * .06), sc(f, r * .03));
        for (int i = 0; i < 4; i++) {
            double[] d = norm(add(sc(s, i < 2 ? 1 : -1), sc(f, i % 2 == 0 ? 1 : -1))), e = add(q, sc(d, r * .95)), n = cross(d, u);
            pen.box(arm, add(q, sc(d, r * .5)), sc(d, r * .5), sc(u, r * .045), sc(n, r * .055));
            pen.box(body, add(e, sc(u, r * .07)), sc(s, r * .09), sc(u, r * .12), sc(f, r * .09));
            double g = spin == 1 ? T * 2.1 + i : 8 * spin * spin + i;
            pen.box(v(.75, .78, .82), add(e, sc(u, r * .21)), sc(sd(s, f, g, 1), r * .46), sc(u, r * .012), sc(sd(s, f, g + Math.PI / 2, 1), r * .045));
            pen.box(arm, add(e, sc(u, -r * .2)), sc(s, r * .03), sc(u, r * .2), sc(f, r * .03));
        }
        if (load) pen.box(v(.62, .44, .24), add(q, sc(u, -r * .36)), sc(s, r * .26), sc(u, r * .2), sc(f, r * .26));
    }

    private void hammer(SceneShape p) {
        double c = pm(T * .035 * p.s + p.ph, 1), length = p.r;
        double g = c < .6 ? ease(c / .6) * 1.25 : c < .72 ? 1.25 * (1 - Math.pow((c - .6) / .12, 2)) : .12 * Math.sin(Math.min(1, (c - .72) / .2) * Math.PI);
        double[] w = around(Math.toRadians(p.part.yaw)), s = cross(U, w), grip = add(p.f, add(sc(w, length), v(0, length * .35, 0)));
        double[] d = norm(add(sc(w, -Math.cos(g)), sc(U, Math.sin(g)))), u = norm(cross(d, s));
        if (u[1] < 0) u = sc(u, -1);
        pen.box(v(.45, .3, .17), add(grip, sc(d, length * .5)), sc(d, length * .5), sc(u, length * .045), sc(s, length * .045));
        pen.box(p.c, add(grip, sc(d, length)), sc(d, length * .2), sc(u, length * .3), sc(s, length * .21));
        pen.box(br(p.c, .4), add(grip, add(sc(d, length), sc(u, -length * .31))), sc(d, length * .23), sc(u, length * .04), sc(s, length * .24));
    }

    private void slab(SceneShape p) {
        double c = pm(T * .02 * p.s + p.ph, 1), k = .5 - .5 * Math.cos(TAU * c);
        if (p.mode("press")) k = c < .55 ? 0 : c < .65 ? Math.pow((c - .55) / .1, 2) : c < .85 ? 1 : 1 - ease((c - .85) / .15);
        pen.box(p.c, add(p.f, sc(p.v, k * state.power())), v(p.m[0], 0, 0), v(0, p.m[1], 0), v(0, 0, p.m[2]));
    }

    /** A polished rod that slides out of its cylinder and back into it. Striking, it slams down at once and rises slowly. */
    private void piston(SceneShape p) {
        double c = pm(T * .02 * p.s + p.ph, 1);
        double k = c < .18 ? ease(c / .18) : c < .45 ? 1 : c < .85 ? 1 - ease((c - .45) / .4) : 0;
        if (p.mode("strike")) k = c < STRIKE ? Math.pow(c / STRIKE, 2) : c < .24 ? 1 : c < .8 ? 1 - ease((c - .24) / .56) : 0;
        double[] along = sub(p.e, p.f);
        double out = len(along) * k * state.power(), head = Math.min(p.w > 0 ? p.w : .2, out);
        if (out < .02) return;
        tube(p, along, p.r, 0, out - head, p.c);
        tube(p, along, p.tp > 0 ? p.tp : p.r * 1.4, out - head, out, p.d == null ? sc(p.c, .6) : p.d);
    }

    private void tube(SceneShape p, double[] along, double r, double low, double high, double[] color) {
        double[] w = norm(along), s = norm(cross(w, Math.abs(w[1]) > .9 ? v(0, 0, 1) : v(0, 1, 0))), u = cross(s, w);
        double[] bottom = add(p.f, sc(w, low)), top = add(p.f, sc(w, high)), lid = sc(color, .86);
        double turn = Math.toRadians(p.part.yaw);
        double[] lamp = norm(v(.75 * Math.cos(turn), .55, .75 * Math.sin(turn)));
        for (int i = 0; i < 20; i++) {
            double[] side = rim(s, u, TAU * (i + .5) / 20), a = sc(rim(s, u, TAU * i / 20), r), b = sc(rim(s, u, TAU * (i + 1) / 20), r);
            double light = Math.max(0, side[0] * lamp[0] + side[1] * lamp[1] + side[2] * lamp[2]);
            double[] shade = sc(color, .34 + .66 * Math.pow(light, 1.3));
            if (light > .8) shade = br(shade, .35);
            pen.quad(shade, shade, add(bottom, a), 1, add(bottom, b), 1, add(top, b), 1, add(top, a), 1);
            pen.quad(lid, lid, add(top, a), 1, add(top, b), 1, top, 1, top, 1);
        }
    }

    private static double[] rim(double[] s, double[] u, double angle) {
        return add(sc(s, Math.cos(angle)), sc(u, Math.sin(angle)));
    }

    private void flocs(SceneShape p) {
        for (int i = 0; i < p.amount(26); i++) {
            double ck = T * .004 * p.s * (.7 + .6 * hash(i * 5)) + hash(i * 3);
            int lap = floor(ck), s = i * 61 + lap * 23;
            double k = ck - lap, r = Math.sqrt(hash(s)) * p.m[0], g = hash(s + 1) * TAU + T * .012 * (1.2 - hash(s + 6) * .6), z = p.w * (.35 + .9 * k);
            double[] q = v(p.f[0] + Math.cos(g) * r, p.f[1] + p.m[1] - 2 * p.m[1] * k * k, p.f[2] + Math.sin(g) * r * p.m[2] / p.m[0]);
            pen.lump(sc(p.c, .8 + .3 * hash(s + 4)), q, z, T * .02 + s % 97);
            pen.lump(sc(p.c, .75 + .3 * hash(s + 5)), add(q, v(z * .9, z * .3, z * .4)), z * .7, T * .015 + s % 97);
        }
    }

    private void drum(SceneShape p) {
        int combs = p.amount(6);
        double g0 = T * .16 * p.s;
        double[] wood = { .5, .33, .16 };
        for (int i = 0; i < combs; i++) {
            double[] w = around(g0 + TAU * i / combs), s = around(g0 + TAU * i / combs + Math.PI / 2), q = add(p.f, sc(w, p.r));
            pen.box(p.c, q, sc(s, p.m[0] * .86), v(0, p.m[1] * .88, 0), sc(w, .05));
            for (int k = -1; k <= 1; k += 2) {
                pen.box(wood, add(q, sc(s, k * p.m[0] * .93)), sc(s, p.m[0] * .08), v(0, p.m[1], 0), sc(w, .08));
                pen.box(wood, add(q, v(0, k * p.m[1] * .94, 0)), sc(s, p.m[0]), v(0, p.m[1] * .07, 0), sc(w, .08));
            }
            for (int a = -1; a <= 1; a++) {
                for (int b = -2; b <= 2; b++) {
                    pen.box(sc(p.c, .62), add(add(q, sc(s, (a + ((b & 1) == 1 ? .25 : -.25)) * p.m[0] * .5)), add(v(0, b * p.m[1] * .33, 0), sc(w, .045))),
                            sc(s, p.m[0] * .13), v(0, p.m[1] * .1, 0), sc(w, .012));
                }
            }
        }
    }

    private void wafers(SceneShape p) {
        double length = len(sub(p.e, p.f)), step = p.st, c = T / (p.sp == 0 ? 80 : p.sp), k = ease(pm(c, 1) * 3) + Math.floor(c);
        double[] w = norm(sub(p.e, p.f)), line = { .18, .16, .3 };
        for (double x = pm(k * step, step); x <= length + .01; x += step) {
            double r = p.r * Math.min(1, Math.min(x, length - x) * 4 + .02);
            if (r < .03) continue;
            double[] q = add(p.f, sc(w, x)), top = add(q, v(0, .05, 0));
            pen.column(q, r, 0, r, .05, v(.45, .42, .6));
            for (int i = 0; i < 20; i++) {
                double[] col = lp(p.c, p.second(), .5 + .5 * Math.sin(i * .9 + T * .03));
                pen.quad(col, col, add(top, sc(around(TAU * i / 20), r)), 1, add(top, sc(around(TAU * (i + 1) / 20), r)), 1, top, 1, top, 1);
            }
            for (int i = -2; i <= 2; i++) {
                double z = Math.sqrt(1 - i * i * .12) * r * .82;
                pen.box(line, add(q, v(i * r * .3, .055, 0)), v(.008, 0, 0), v(0, .004, 0), v(0, 0, z));
                pen.box(line, add(q, v(0, .055, i * r * .3)), v(z, 0, 0), v(0, .004, 0), v(0, 0, .008));
            }
        }
    }
}
