package com.gtextras.gt.fx;

import static com.gtextras.gt.fx.Vecs.*;

import java.util.List;

/** Shapes made of light. */
final class SceneGlow {

    private static final double[] WHITE = { 1, 1, 1 }, HOT = { 1, .95, .85 };

    private final EffectPen pen;
    private final SceneState state;
    private final double T;

    SceneGlow(EffectPen pen, SceneState state) {
        this.pen = pen;
        this.state = state;
        this.T = state.time();
    }

    void draw(SceneShape p, double l, double a) {
        a *= l;
        switch (p.kind) {
            case BLOCKS -> blocks(p, a);
            case COILS -> coils(p, a);
            case PULSE -> pulse(p, a);
            case TUNNEL -> tunnel(p, a);
            case COLLIDE -> collide(p, a);
            case WAVE -> wave(p, a);
            case FIELD -> field(p, a);
            case SWARM -> swarm(p, a);
            case JET -> jet(p, a);
            case EXPOSE -> expose(p, a);
            case BURST -> burst(p, a);
            case ABSORB -> absorb(p, a);
            case HOLE -> hole(p, a);
            case CORONA -> corona(p, a);
            case DIGITS -> digits(p, a);
            case BITS -> bits(p, a);
            case SPARKS -> sparks(p, a);
            case DISK -> disk(p, a);
            case GAS -> gas(p, a);
            case HOLO -> holo(p, a);
            case CHERENKOV -> cherenkov(p, a);
            case VOIDPIT -> voidpit(p, a);
            case CAPSULE -> capsule(p, a);
            case LAUNCH -> launch(p, a);
            default -> {}
        }
    }

    /** Part of a side of a block, a little in front of it. */
    private void face(double[] c, double[] q, int axis, int sign, double u0, double u1, double v0, double v1, double out, double a0, double a1) {
        int u = axis == 0 ? 2 : 0, v = axis == 1 ? 2 : 1;
        double[] m = q.clone();
        m[axis] += sign * (.5 + out);
        double[] p1 = m.clone(), p2 = m.clone(), p3 = m.clone(), p4 = m.clone();
        p1[u] += u0;
        p1[v] += v0;
        p2[u] += u0;
        p2[v] += v1;
        p3[u] += u1;
        p3[v] += v1;
        p4[u] += u1;
        p4[v] += v0;
        pen.quad(c, c, p1, a0, p2, a0, p3, a1, p4, a1);
    }

    private void blocks(SceneShape p, double a) {
        double speed = .09 * p.s;
        boolean flow = p.mode("flow");
        for (SceneShape.Cell k : p.cells) {
            double ph = p.part.start != null ? -k.steps * .75 : p.wv != null ? -dot(k.p, p.wv) : k.p[1] * .9;
            double w = Math.sin(T * speed + ph), g = Math.pow(.5 + .5 * w, p.part.start != null || p.wv != null ? 5 : 2);
            double[] c = flow ? lp(p.c, p.second(), (k.along - p.low) / Math.max(1e-6, p.high - p.low)) : p.d != null ? lp(p.c, p.d, .5 + .5 * w) : p.c;
            double al = (.1 + .75 * g) * a;
            for (int[] f : k.open) face(c, k.p, f[0], f[1], -.5, .5, -.5, .5, .014, al, al);
        }
    }

    private void coils(SceneShape p, double a) {
        List<SceneShape.Cell> q = p.cells;
        if (q.isEmpty()) return;
        a *= state.spool();
        double[] tc = black(p.heat), hot = br(tc, .35);
        for (SceneShape.Cell k : q) {
            for (int[] f : k.open) {
                if (f[0] == 1 && f[1] < 0) continue;
                for (int w = 0; w < 3; w++) {
                    double h = pm(T * .013 * p.s + w / 3.0 + k.p[1] * .05, 1);
                    double e = (1 - h) * (1 - h) * Math.min(1, h * 6) * (.3 + .08 * Math.sin(T * .07 + k.p[0] * 1.7 + k.p[2] * 1.3 + k.p[1]));
                    face(tc, k.p, f[0], f[1], -.5, .5, -.5, .5, .03 + h * .55, e * a, e * a);
                }
            }
        }
        int count = (int) Math.min(46, Math.ceil(q.size() * 1.3));
        for (int i = 0; i < count; i++) {
            double ck = T * .017 * (.7 + .6 * hash(i * 5)) + hash(i * 3) * 7;
            int lap = floor(ck), s = i * 61 + lap * 23;
            double k = ck - lap;
            SceneShape.Cell c = q.get((int) (hash(s) * q.size()));
            int[] f = c.open.get((int) (hash(s + 1) * c.open.size()));
            if (f[0] == 1 && f[1] < 0) continue;
            double[] o = c.p.clone();
            o[f[0]] += f[1] * (.52 + k * .55);
            if (f[0] != 1) o[1] += hash(s + 2) - .5;
            o[f[0] == 0 ? 2 : 0] += hash(s + 3) - .5 + .12 * Math.sin(T * .12 + i);
            if (f[0] == 1) o[2] += hash(s + 4) - .5;
            o[1] += k * k * 1.1;
            pen.spark(hot, o, .046 * (1 - k * .6), Math.min(1, k * 8) * (1 - k) * a);
        }
        int bolts = Math.max(2, Math.min(6, Math.round(q.size() / 9f)));
        for (int i = 0; i < bolts; i++) {
            double ck = T / 11 + i * .37;
            int lap = floor(ck), s = i * 97 + lap * 41;
            double k = ck - lap;
            if (hash(s + 9) < .35 || k > .7) continue;
            SceneShape.Cell c = q.get((int) (hash(s) * q.size()));
            List<int[]> sides = c.open.stream().filter(z -> z[0] != 1).toList();
            if (sides.isEmpty()) continue;
            int[] f = sides.get((int) (hash(s + 1) * 4) % sides.size());
            int u = f[0] == 0 ? 2 : 0;
            double[] from = c.p.clone();
            from[f[0]] += f[1] * .54;
            from[u] += hash(s + 2) - .5;
            from[1] += hash(s + 3) - .5;
            double[] to = from.clone();
            to[u] += (hash(s + 4) - .5) * 2.6;
            to[1] += (hash(s + 5) - .5) * 2;
            double[] last = from;
            for (int j = 1; j <= 7; j++) {
                double z = j / 7.0, g = Math.sin(Math.PI * z);
                double[] next = lp(from, to, z);
                int t = floor(T / 2) * 7 + j * 13 + s;
                next[f[0]] += f[1] * g * (.18 + .35 * hash(s + 6));
                next[1] += (hash(t) - .5) * .3 * g;
                next[u] += (hash(t + 1) - .5) * .3 * g;
                pen.line(tc, last, next, .05, .3 * a);
                pen.line(HOT, last, next, .014, a * (1 - k));
                last = next;
            }
        }
    }

    private void pulse(SceneShape p, double a) {
        double[][] path = p.path;
        double length = plen(path);
        for (int i = 1; i < path.length; i++) pen.line(p.c, path[i - 1], path[i], p.w * .45, .35 * a);
        int count = p.amount(2);
        for (int n = 0; n < count; n++) {
            double k = p.part.beat != null ? state.beat(p.part) : pm((double) n / count + T * .09 * p.s / length + p.ph, 1.25);
            if (k > 1 || k < 0) continue;
            double[] c = p.d == null ? p.c : lp(p.c, p.d, k), glow = br(c, .6), last = along(path, k);
            double trail = p.st == 0 ? 1.1 : p.st;
            pen.spark(br(c, .8), last, p.w * 2.6, a);
            for (int i = 1; i <= 6; i++) {
                double[] q = along(path, k - i * trail / 6 / length);
                pen.cone(c, c, last, q, p.w * (7 - i) / 6 * 2.6, p.w * (6 - i) / 6 * 2.6, .3 * a, .2 * a, 4);
                pen.cone(glow, c, last, q, p.w * (7 - i) / 6, p.w * (6 - i) / 6, a, .8 * a, 4);
                last = q;
            }
        }
    }

    private void wave(SceneShape p, double a) {
        double[] al = sub(p.e, p.f), s = main(p.part.axis), last = null;
        double before = 0;
        int steps = (int) Math.min(160, Math.max(24, p.tu * 14));
        for (int i = 0; i <= steps; i++) {
            double k = (double) i / steps, g = p.part.grow ? k * k : 1;
            double[] q = add(add(p.f, sc(al, k)), sc(s, Math.sin(TAU * p.tu * k - T * .35 * p.s) * p.r * (p.part.decay ? Math.exp(-3 * Math.abs(k - .5)) : 1)));
            if (last != null) {
                double[] c = p.d == null ? p.c : lp(p.c, p.d, k), b = br(c, .5);
                pen.cone(c, c, last, q, p.w * 2.4, p.w * 2.4, .18 * a * before, .18 * a * g, 4);
                pen.cone(b, b, last, q, p.w, p.w, .95 * a * before, .95 * a * g, 4);
            }
            last = q;
            before = g;
        }
    }

    private void field(SceneShape p, double a) {
        double[] al = sub(p.e, p.f), way = norm(al), up = across(way), side = cross(way, up);
        int lines = p.amount(6);
        for (int i = 0; i < lines; i++) {
            double[] o = sd(up, side, TAU * i / lines, 1), last = null;
            for (int j = 0; j <= 14; j++) {
                double k = j / 14.0;
                double[] q = add(add(p.f, sc(al, k)), sc(o, p.r * (.25 + .75 * Math.sin(Math.PI * k))));
                if (last != null) pen.line(p.c, last, q, p.w * .5, .5 * a);
                last = q;
            }
            for (int j = 0; j < 2; j++) {
                double k = pm(T * .012 * p.s + i * .37 + j * .5, 1);
                pen.spark(br(p.second(), .5), add(add(p.f, sc(al, k)), sc(o, p.r * (.25 + .75 * Math.sin(Math.PI * k)))), p.w * 2, .9 * a);
            }
        }
    }

    private void burst(SceneShape p, double a) {
        for (int i = 0; i < p.amount(30); i++) {
            double ck = T * .025 * p.s * (.7 + .6 * hash(i * 7)) + hash(i * 3);
            int lap = floor(ck), s = i * 53 + lap * 17;
            double k = ck - lap, y = hash(s) * 2 - 1, g = hash(s + 1) * TAU, f = Math.sqrt(1 - y * y);
            double[] w = v(Math.cos(g) * f, y * (p.tp < 0 ? 1 : p.tp), Math.sin(g) * f);
            double r0 = p.o == 0 ? .1 : p.o, r1 = ler(k, r0, p.r);
            double[] c = p.d == null ? p.c : lp(p.c, p.d, k);
            pen.cone(c, br(c, .5), add(p.f, sc(w, Math.max(r0, r1 - (p.st == 0 ? .7 : p.st)))), add(p.f, sc(w, r1)), 0, p.w * (1 - k * .6), 0,
                    .95 * a * (1 - k * k), 4);
        }
    }

    private double[] inside(SceneShape p, int s) {
        return v(p.f[0] + (hash(s) * 2 - 1) * p.m[0], p.f[1] + (hash(s + 1) * 2 - 1) * p.m[1], p.f[2] + (hash(s + 2) * 2 - 1) * p.m[2]);
    }

    private void sparks(SceneShape p, double a) {
        for (int i = 0; i < p.amount(8); i++) {
            double ck = T * .06 * p.s + hash(i * 7) * 9;
            int lap = floor(ck), s = i * 97 + lap * 31;
            double k = ck - lap;
            if (k > .55) continue;
            k /= .55;
            double[] q = inside(p, s);
            if (p.part.surface) {
                int ax = hash(s + 9) > .5 ? 0 : 2;
                q[ax] = p.f[ax] + (hash(s + 8) > .5 ? 1 : -1) * p.m[ax];
            }
            for (int j = 0; j < 5; j++) {
                double g = hash(s + j * 5 + 11) * TAU, e = hash(s + j * 5 + 12) * 1.6 - .5, r = (.25 + .5 * hash(s + j * 5 + 13)) * (p.r == 0 ? .5 : p.r);
                double far = k * r, near = Math.max(0, k - .3) * r, drop = -.35 * k * k * r;
                double[] w = v(Math.cos(g), e, Math.sin(g));
                pen.cone(p.c, br(p.c, .7), add(q, add(sc(w, near), v(0, drop * .6, 0))), add(q, add(sc(w, far), v(0, drop, 0))), 0, p.w * (1 - k),
                        .3 * a, a * (1 - k), 4);
            }
            pen.spark(br(p.c, .8), q, p.w * 3 * (1 - k), a * (1 - k));
        }
    }

    private void absorb(SceneShape p, double a) {
        int count = p.amount(4), seed = p.seed();
        for (int i = 0; i < count; i++) {
            double ck = T * .012 * p.s + hash(i * 3 + seed) + (double) i / count;
            int lap = floor(ck), s = i * 37 + lap * 11 + seed;
            double k = ck - lap, g = hash(s) * TAU + k * 2, e = .3 + .9 * hash(s + 1), r = p.r * (1 - ease(k));
            double[] q = add(p.f, v(Math.cos(g) * r * Math.cos(e), Math.sin(e) * r, Math.sin(g) * r * Math.cos(e))), c = p.d == null ? p.c : lp(p.c, p.d, k);
            pen.spark(br(c, .5), q, p.w * Math.min(1, k * 5) * (1.2 - k * .6), .9 * a);
            pen.spark(c, q, p.w * 2.2 * Math.min(1, k * 5), .15 * a);
        }
        double glow = .5 + .5 * Math.sin(T * .035 * p.s + hash(seed) * 9);
        pen.ball(p.second(), p.f, .3 + .08 * glow, (.08 + .2 * glow) * a);
    }

    private void swarm(SceneShape p, double a) {
        double[] al = sub(p.e, p.f), w = norm(al), u = across(w), side = cross(w, u);
        double length = len(al);
        for (int i = 0; i < p.amount(28); i++) {
            double k = pm(T * .014 * p.s * (.8 + .4 * hash(i * 5)) + hash(i * 3), 1.35), h = hash(i * 11) * TAU;
            double[] q;
            if (k < 1) {
                double b = Math.sin(Math.PI * k) * (.25 + .5 * hash(i * 13)) * Math.min(1.4, length * .3);
                q = add(add(p.f, sc(al, ease(k))), sd(u, side, h + k * 5, b + .06));
            } else {
                double g = h + T * .12, e = hash(i * 17) * 2 - 1, f = Math.sqrt(1 - e * e);
                q = add(p.e, sc(v(Math.cos(g) * f, e, Math.sin(g) * f), p.r));
            }
            double[] c = p.d != null && i % 2 == 1 ? p.d : p.c;
            pen.spark(br(c, .45), q, p.w * (.7 + .5 * hash(i * 19)), a);
            pen.spark(c, q, p.w * 2, .14 * a);
        }
    }

    private void expose(SceneShape p, double a) {
        a *= state.turn(p.part);
        if (a <= 0) return;
        for (int i = 0; i < 16; i++) {
            double[] A = around(TAU * i / 16), B = around(TAU * (i + 1) / 16);
            pen.quad(p.c, p.c, add(p.f, sc(A, p.r * .18)), .35 * a, add(p.f, sc(B, p.r * .18)), .35 * a, add(p.e, sc(B, p.r)), .1 * a, add(p.e, sc(A, p.r)), .1 * a);
            pen.quad(p.c, p.c, add(p.e, sc(A, p.r)), .4 * a, add(p.e, sc(B, p.r)), .4 * a, p.e, .75 * a, p.e, .75 * a);
        }
    }

    private void bits(SceneShape p, double a) {
        int nx = p.points, ny = p.tu == 0 ? 8 : (int) p.tu;
        double[] x = p.part.axis == 'x' ? F : L;
        double w = p.m[0] * 2 / nx, h = p.m[1] * 2 / ny;
        for (int i = 0; i < nx; i++) {
            int fallen = floor(T * .1 * p.s * (.6 + .8 * hash(i * 7)));
            for (int j = 0; j < ny; j++) {
                double here = hash(i * 131 + (j + fallen) * 17);
                if (here < .45) continue;
                double[] q = add(add(p.f, sc(x, (i + .1) * w - p.m[0])), v(0, p.m[1] - (j + .15) * h, 0)), c = here > .93 ? p.second() : p.c;
                double al = (.35 + .65 * here) * a;
                double[] r = add(q, sc(x, w * .8)), down = v(0, -h * .7, 0);
                pen.quad(c, c, q, al, r, al, add(r, down), al, add(q, down), al);
            }
        }
    }

    private void digits(SceneShape p, double a) {
        pen.face(p.f);
        for (int i = 0; i < p.amount(24); i++) {
            double ck = T * .011 * p.s + hash(i * 3);
            int lap = floor(ck), s = i * 41 + lap * 13;
            double k = ck - lap, g = hash(s) * TAU + k * k * 2.5, y = (hash(s + 1) * 2 - 1) * p.w * (1 - k), r = p.r * (1 - ease(k)) + .12;
            pen.glyph(br(p.c, .2), add(p.f, v(Math.cos(g) * r, y, Math.sin(g) * r)), pen.cam[0], pen.cam[1], .05 * (1 - k * .75) * (p.st == 0 ? 1 : p.st),
                    hash(s + 3) > .5 ? '1' : '0', Math.min(1, k * 4) * a);
        }
        double b = .5 + .5 * Math.sin(T * .2);
        pen.ball(br(p.second(), .5), p.f, .1 + .03 * b, .7 * a);
        pen.ball(p.second(), p.f, .22 + .05 * b, .2 * a);
    }

    private double[] rim(double g) {
        return sd(pen.cam[0], pen.cam[1], g, 1);
    }

    private void hole(SceneShape p, double a) {
        pen.face(p.f);
        double r = p.r * (1 - .72 * ease(state.shown() * 1.1));
        p.hole = r;
        double[] in = br(p.c, .6);
        for (int i = 0; i < 40; i++) {
            double g = TAU * i / 40, h = TAU * (i + 1) / 40, z = .6 + .4 * Math.sin(g + .6), z2 = .6 + .4 * Math.sin(h + .6);
            double[] A = rim(g), B = rim(h);
            pen.quad(in, p.c, add(p.f, sc(A, r * 1.03)), z * a, add(p.f, sc(B, r * 1.03)), z2 * a, add(p.f, sc(B, r * 1.4)), 0, add(p.f, sc(A, r * 1.4)), 0);
        }
        for (int i = 0; i < p.amount(40); i++) {
            double k = pm(T * .012 * p.s + hash(i * 3), 1), R = ler(1 - k * k, r * 1.05, p.r * 1.9);
            double an = hash(i * 7) * TAU + 6 / (R + .4) + T * .02, y = (hash(i * 11) - .5) * .5 * (R - r);
            double[] q = add(p.f, v(Math.cos(an) * R, y, Math.sin(an) * R)), t = add(p.f, v(Math.cos(an - .5) * R * 1.06, y, Math.sin(an - .5) * R * 1.06));
            double[] c = lp(p.second(), br(p.c, .6), k);
            pen.cone(c, c, t, q, 0, p.w, 0, Math.min(1, k * 5) * a, 4);
        }
    }

    private void corona(SceneShape p, double a) {
        pen.face(p.f);
        double inner = p.tp < 0 ? .55 : p.tp;
        double[] in = br(p.c, .4);
        for (int i = 0; i < 48; i++) {
            double g = TAU * i / 48, h = TAU * (i + 1) / 48;
            double[] A = rim(g), B = rim(h);
            pen.quad(in, p.c, add(p.f, sc(A, p.r * inner)), .5 * a, add(p.f, sc(B, p.r * inner)), .5 * a, add(p.f, sc(B, flare(p, h))), 0, add(p.f, sc(A, flare(p, g))), 0);
        }
    }

    private double flare(SceneShape p, double x) {
        return p.r * (1.25 + .18 * Math.sin(x * 5 + T * .05 * p.s) + .12 * Math.sin(x * 11 - T * .08 * p.s));
    }

    private void jet(SceneShape p, double a) {
        double[] al = sub(p.e, p.f), w = norm(al);
        pen.cone(br(p.c, .5), p.second(), p.f, p.e, p.r * .35, p.r, .4 * a, 0, 10);
        pen.cone(br(p.c, .8), p.c, p.f, add(p.f, sc(al, .7)), p.r * .14, p.r * .3, a, 0, 8);
        for (int i = 0; i < 4; i++) {
            double k = pm(T * .03 * p.s + i / 4.0, 1);
            double[] q = add(p.f, sc(al, k));
            pen.hoop(br(p.c, .4), q, w, p.r * (.3 + .7 * k), .05 * (1 - k) + .02, .9 * (1 - k) * a);
            pen.spark(br(p.c, .7), q, .16 * (1 - k) + .04, .9 * (1 - k) * a);
        }
    }

    private static final double LAP = 112;
    private static final double[][] TRACKS = { { 1, .82, .3 }, { .45, .85, 1 }, { 1, .4, .55 }, { .5, 1, .6 }, { .8, .6, 1 } };

    private static double[] onRing(SceneShape p, double g, double r) {
        return add(p.f, v(Math.cos(g) * r, 0, Math.sin(g) * r));
    }

    private void bunch(SceneShape p, double[] c, double g, int way, double r, double tail, double w, double a) {
        int steps = 14;
        double[] last = onRing(p, g, r);
        for (int i = 1; i <= steps; i++) {
            double k = (double) i / steps, next = k + 1.0 / steps;
            double[] at = onRing(p, g - way * tail * k, r);
            pen.cone(c, c, last, at, w * (1 - k * .75), w * (1 - next * .75), .8 * (1 - k) * a, .8 * Math.max(0, 1 - next) * a, 5);
            last = at;
        }
        double[] head = onRing(p, g, r);
        pen.spark(br(c, .75), head, w * 1.9, .95 * a);
        pen.ball(c, head, w * 3.2, .2 * a);
    }

    private void collide(SceneShape p, double a) {
        double speed = Math.max(.05, Math.abs(p.s)), turn = T * TAU / LAP * speed, far = p.o > 0 ? p.o : 3.4;
        double[] c = p.c, d = p.second();
        pen.hoop(c, p.f, v(0, 1, 0), p.r, .03, .16 * a);
        for (int i = 0; i < 2; i++) {
            bunch(p, c, turn + Math.PI * i, 1, p.r, .55, p.w, a);
            bunch(p, d, -turn + Math.PI * i, -1, p.r, .55, p.w, a);
        }
        if (p.tp > 0) {
            bunch(p, c, turn * 3, 1, p.tp, .9, p.w * .7, a);
            bunch(p, d, -turn * 3 + Math.PI, -1, p.tp, .9, p.w * .7, a);
        }
        double every = LAP / 4 / speed, clock = T / every;
        int round = floor(clock);
        double age = (clock - round) * every / 24;
        if (age >= 1 || p.path == null) return;
        for (int i = 0; i < p.path.length; i++) {
            double[] o = p.path[i], off = sub(o, p.f);
            boolean alongX = Math.abs(off[2]) > Math.abs(off[0]);
            if ((round % 2 == 0) == alongX) continue;
            shower(p, o, alongX, i * 131 + round * 37, age, far, a);
        }
    }

    /** Tracks that curl away from a collision, as in a detector's picture of it. */
    private void shower(SceneShape p, double[] o, boolean alongX, int seed, double age, double far, double a) {
        double grown = 1 - Math.pow(1 - Math.min(1, age * 2.6), 3), fade = age < .35 ? 1 : Math.pow(1 - (age - .35) / .65, 1.5);
        double[] beam = alongX ? v(1, 0, 0) : v(0, 0, 1), side = alongX ? v(0, 0, 1) : v(1, 0, 0);
        pen.ball(WHITE, o, .32 * (1 - age) + .05, .95 * fade * a);
        pen.ball(p.second(), o, .8 * (1 - age * .6), .3 * fade * a);
        for (int j = 0; j < p.amount(18); j++) {
            double g = hash(seed + j * 7) * TAU, m = (hash(seed + j * 5) * 2 - 1) * .75, bend = (hash(seed + j * 11) - .5) * 1.5;
            double length = far * (.7 + .3 * hash(seed + j * 13)), out = Math.sqrt(1 - m * m * .6);
            double[] c = TRACKS[Math.min(TRACKS.length - 1, (int) (hash(seed + j * 17) * TRACKS.length))], last = o;
            for (int q = 1; q <= 7; q++) {
                double z = q / 7.0 * grown, turn = g + bend * z, r = length * z * out;
                double[] at = add(o, add(sc(beam, m * length * z * 1.15), add(sc(side, Math.cos(turn) * r), v(0, Math.sin(turn) * r, 0))));
                pen.line(c, last, at, .022, .85 * fade * a * (1 - .5 * q / 7));
                last = at;
            }
            pen.spark(c, last, .07, .9 * fade * a);
        }
    }

    private void tunnel(SceneShape p, double a) {
        double[][] path = p.path;
        double length = plen(path), clock = pm(T * .006 * p.s, 1.3) - .15;
        int steps = (int) Math.max(10, Math.round(length * 2.2));
        double[][] at = new double[steps + 1][], way = new double[steps + 1][];
        double[] wide = new double[steps + 1], peak = new double[steps + 1];
        for (int i = 0; i <= steps; i++) {
            double k = (double) i / steps, e = Math.abs(k - clock);
            at[i] = along(path, k);
            way[i] = norm(sub(along(path, Math.min(1, k + .02)), along(path, Math.max(0, k - .02))));
            peak[i] = Math.exp(-e * e * 70);
            wide[i] = p.r * (.72 + .28 * Math.pow(2 * k - 1, 2)) * (1 + .16 * peak[i] * Math.sin(T * .9 - k * 60));
            pen.hoop(p.d == null ? p.c : lp(p.c, p.d, k), at[i], way[i], wide[i], .02 + .035 * peak[i], (.3 + .65 * peak[i]) * a);
        }
        for (int j = 0; j < 6; j++) {
            double[] last = null;
            for (int i = 0; i <= steps; i++) {
                double[] s = across(way[i]), u = cross(way[i], s), x = add(at[i], sd(s, u, TAU * j / 6 + i * .16 + T * .01 * p.s, wide[i]));
                if (last != null) pen.line(j % 2 == 1 ? p.second() : p.c, last, x, .014, .6 * a);
                last = x;
            }
        }
        double[] last = null, core = br(p.c, .7);
        for (int i = 0; i <= steps * 6; i++) {
            double k = i / (steps * 6.0), e = k - clock, en = Math.exp(-e * e * 120);
            if (en < .02) {
                last = null;
                continue;
            }
            double[] x = add(along(path, k), v(0, Math.sin(k * length * 9 - T * .8) * p.r * .55 * en, 0));
            if (last != null) pen.line(core, last, x, .035 * en + .01, a * en);
            last = x;
        }
    }

    private void gas(SceneShape p, double a) {
        double c = pm(T / 110 * p.s, 1), k = c < .6 ? ease(c / .6) : c < .8 ? 1 : 1 - ease((c - .8) / .2), f = ler(k, 1, .36), w = 1.2 + k * 2.2;
        double[] col = br(lp(p.c, p.second(), k), .35);
        for (int i = 0; i < p.amount(46); i++) {
            double x = Math.sin(T * .026 * (.6 + hash(i * 3)) + hash(i * 7) * TAU + w * Math.sin(T * .011 + i));
            double y = Math.sin(T * .021 * (.6 + hash(i * 5)) + hash(i * 11) * TAU + w * Math.sin(T * .013 + i * 2));
            double z = Math.sin(T * .024 * (.6 + hash(i * 13)) + hash(i * 17) * TAU + w * Math.sin(T * .012 + i * 3));
            double r = Math.max(1, Math.sqrt(x * x + z * z));
            pen.spark(col, add(p.f, v(x / r * p.r * f, y * p.w * f, z / r * p.r * f)), .036 + .012 * k, (.45 + .5 * k) * a);
        }
    }

    /** How close to the ball of a hole a player can come before it makes way. */
    static final double NEAR = 1.5;
    static final int DISK_STEPS = 108, DISK_BANDS = 18;
    private static final double[] HOT_INNER = { 1, .96, .88 }, COOL_INNER = { .93, .97, 1 };

    /** Moves a point behind the hole outwards, the way gravity bends the light that comes from it. */
    private double[] bent(double[] q, double[] middle, double size) {
        double[] eye = pen.eye, ray = sub(q, eye);
        double far = len(ray), near = dot(sub(middle, eye), sc(ray, 1 / far)), behind = far - near;
        if (behind <= 0 || near <= .5) return q;
        double[] off = sub(add(eye, sc(ray, near / far)), middle);
        double miss = len(off);
        if (miss < 1e-4) return q;
        double pull = .95 * size * behind * behind / (2.2 + behind), seen = (miss + Math.sqrt(miss * miss + 4 * pull)) / 2;
        return add(q, sc(off, (seen - miss) / miss * (far / near)));
    }

    static double[] diskColor(SceneShape p, double k) {
        double[] inner = p.mode("out") ? COOL_INNER : HOT_INNER;
        return k < .28 ? lp(inner, p.c, k / .28) : lp(p.c, p.second(), Math.min(1, (k - .28) / .6));
    }

    static double diskLight(EffectPen pen, double T, SceneShape p, double g, int band, boolean out) {
        double k = (double) band / DISK_BANDS, r = ler(k, p.r, p.w);
        double t = g + T * (out ? .022 : .05) * p.s * Math.pow(p.r / r, 1.5) + (out ? -3.2 : 2.4) * Math.log(r / p.r);
        double streak = (.3 + .7 * hash(band * 31 + 7)) * (.62 + .38 * Math.sin(t * (1 + (int) (hash(band * 13 + 5) * 4)) + hash(band * 17) * TAU));
        double arm = .6 + .4 * Math.sin(t * 2) * Math.sin(t + 1.3), flow = out ? .7 + .3 * Math.sin(k * 9 - T * .09 * p.s) : 1;
        double towards = 1 + (out ? .18 : .5) * (Math.sin(g) * pen.cam[2][0] - Math.cos(g) * pen.cam[2][2]);
        double edge = Math.min(1, k * 9 + .05) * Math.pow(1 - k, out ? 1.7 : 1.15);
        return Math.max(0, streak * arm * flow) * towards * towards * edge * (out ? 2.4 : 4.2);
    }

    /** A black hole's disk with its far side bent over it, or with the mode 'out' the light that streams out of a white hole. */
    private void disk(SceneShape p, double a) {
        boolean out = p.mode("out");
        double[] middle = v(p.f[0], p.f[1] + p.o, p.f[2]);
        pen.face(middle);
        a *= .65;
        double size = p.st == 0 ? p.r : p.st;
        double[] inner = out ? COOL_INNER : HOT_INNER;
        double[][] colors = new double[DISK_BANDS + 1][];
        for (int j = 0; j <= DISK_BANDS; j++) {
            colors[j] = diskColor(p, (double) j / DISK_BANDS);
        }
        double[][][] bent = new double[DISK_STEPS][DISK_BANDS + 1][];
        double[][] light = new double[DISK_STEPS][DISK_BANDS + 1];
        for (int i = 0; i < DISK_STEPS; i++) {
            double g = TAU * i / DISK_STEPS;
            double[] way = around(g);
            for (int j = 0; j <= DISK_BANDS; j++) {
                bent[i][j] = bent(add(p.f, sc(way, ler((double) j / DISK_BANDS, p.r, p.w))), middle, size);
                light[i][j] = diskLight(pen, T, p, g, j, out) * a;
            }
        }
        for (int i = 0; i < DISK_STEPS; i++) {
            int n = (i + 1) % DISK_STEPS;
            for (int j = 0; j < DISK_BANDS; j++) {
                pen.quad(colors[j], colors[j + 1], bent[i][j], light[i][j], bent[n][j], light[n][j], bent[n][j + 1], light[n][j + 1], bent[i][j + 1], light[i][j + 1]);
            }
        }
        double away = len(sub(pen.eye, middle));
        if (away < size + NEAR) return;
        a *= Math.min(1, (away - size - NEAR) / 2);
        double rim = size / Math.sqrt(1 - size * size / (away * away));
        if (!out) {
            halo(middle, rim, rim * 1.018, p.c, inner, .2 * a, a, .42);
            halo(middle, rim * 1.018, rim * 1.045, inner, p.c, a, .3 * a, .42);
            halo(middle, rim * 1.045, rim * 1.22, p.c, p.second(), .3 * a, 0, .42);
            return;
        }
        double breath = 1 + .02 * Math.sin(T * .04);
        halo(middle, rim * .96, rim * 1.04, inner, inner, a, .75 * a, 0);
        halo(middle, rim * 1.04, rim * 1.2 * breath, inner, p.c, .75 * a, .34 * a, 0);
        halo(middle, rim * 1.2 * breath, rim * 1.5 * breath, p.c, p.c, .34 * a, .11 * a, 0);
        halo(middle, rim * 1.5 * breath, rim * 2.1 * breath, p.c, p.second(), .11 * a, 0, 0);
        for (int i = 0; i < p.amount(34); i++) {
            double ck = T * .0055 * p.s * (.7 + .6 * hash(i * 7)) + hash(i * 3);
            int lap = floor(ck), s = i * 53 + lap * 17;
            double k = ck - lap, y = hash(s) * 2 - 1, g = hash(s + 1) * TAU + k * .9, f = Math.sqrt(1 - y * y), r = ler(1 - (1 - k) * (1 - k), size * 1.02, p.w * 1.05);
            double[] q = add(middle, v(Math.cos(g) * f * r, y * r, Math.sin(g) * f * r));
            double z = Math.min(1, k * 8) * (1 - k) * (1 - k);
            pen.spark(inner, q, .05 * (1 - .4 * k), .9 * z * a);
            pen.spark(p.c, q, .13, .22 * z * a);
        }
    }

    /** A flat ring facing the player, brighter on its left the more uneven it is. */
    private void halo(double[] middle, double r0, double r1, double[] c, double[] d, double a0, double a1, double uneven) {
        for (int i = 0; i < 72; i++) {
            double g = TAU * i / 72, h = TAU * (i + 1) / 72, x = 1 - uneven * Math.cos(g), y = 1 - uneven * Math.cos(h);
            double[] A = rim(g), B = rim(h);
            pen.quad(c, d, add(middle, sc(A, r0)), a0 * x, add(middle, sc(B, r0)), a0 * y, add(middle, sc(B, r1)), a1 * y, add(middle, sc(A, r1)), a1 * x);
        }
    }

    private void holo(SceneShape p, double a) {
        pen.face(p.f);
        double g0 = T * .012 * p.s, R = p.r;
        double[] ax = norm(v(.32, 1, 0)), x = norm(cross(ax, F)), z = cross(x, ax);
        for (int i = -2; i <= 2; i++) {
            for (int j = 0; j < 36; j++) globeLine(p, ax, x, z, g0, i * .5, j * TAU / 36, i * .5, (j + 1) * TAU / 36, (i != 0 ? .4 : .75) * a);
        }
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 24; j++) globeLine(p, ax, x, z, g0, j * TAU / 24, i * Math.PI / 6, (j + 1) * TAU / 24, i * Math.PI / 6, .4 * a);
        }
        for (int i = 0; i < 190; i++) {
            double la = Math.asin(1 - 2 * (i + .5) / 190), lo = i * 2.39996;
            double land = Math.sin(lo + 1.3) * Math.cos(la * 2.1 + .4) + .6 * Math.sin(lo * 2.3 + la * 3);
            if (land < .25) continue;
            double[] q = globe(p, ax, x, z, g0, la, lo, R);
            if (facing(p, q) < 1) continue;
            double[] n = norm(sub(q, p.f)), u = sc(across(n), R * .055), t = cross(n, u);
            pen.quad(p.c, p.c, add(q, add(u, t)), .75 * a, add(q, sub(u, t)), .75 * a, sub(q, add(u, t)), .75 * a, sub(q, sub(u, t)), .75 * a);
        }
        double[] c = p.second(), last = null;
        double f = pm(T * .008 * p.s, 1.25);
        for (int i = 0; i <= 30; i++) {
            double k = i / 30.0;
            if (k > f) break;
            double[] q = globe(p, ax, x, z, g0, ler(k, .35, -.25) + .35 * Math.sin(Math.PI * k), ler(k, .4, 2.3), R * (1.02 + .42 * Math.sin(Math.PI * k)));
            if (last != null) pen.line(c, last, q, .018 * R + .006, a);
            last = q;
        }
        if (last != null) pen.spark(br(c, .6), last, .06 * R + .02, a);
        for (int i = 0; i < 2; i++) {
            if (i == 1 && f < 1) continue;
            double h = .5 + .5 * Math.sin(T * .2);
            double[] q = globe(p, ax, x, z, g0, i == 0 ? .35 : -.25, i == 0 ? .4 : 2.3, R * 1.02);
            pen.hoop(c, q, norm(sub(q, p.f)), R * (.08 + .06 * h), .014, a * (1 - .6 * h));
            pen.spark(br(c, .5), q, .035, a);
        }
    }

    private static double[] globe(SceneShape p, double[] ax, double[] x, double[] z, double spin, double la, double lo, double r) {
        double c = Math.cos(la) * r, s = Math.sin(la) * r;
        return add(p.f, add(sc(ax, s), add(sc(x, Math.cos(lo + spin) * c), sc(z, Math.sin(lo + spin) * c))));
    }

    private double facing(SceneShape p, double[] q) {
        return dot(sub(q, p.f), pen.cam[2]) > 0 ? 1 : .28;
    }

    private void globeLine(SceneShape p, double[] ax, double[] x, double[] z, double spin, double la1, double lo1, double la2, double lo2, double a) {
        double[] q = globe(p, ax, x, z, spin, la1, lo1, p.r);
        pen.line(p.c, q, globe(p, ax, x, z, spin, la2, lo2, p.r), .008 * p.r + .004, a * facing(p, q));
    }

    private void cherenkov(SceneShape p, double a) {
        for (int e = 0; e < 2; e++) {
            double ck = T / 90 * p.s + e * .5;
            int lap = floor(ck), s = lap * 37 + e * 911;
            double c = ck - lap, g = hash(s) * TAU, el = .35 + .5 * hash(s + 1);
            double[] d = norm(v(Math.cos(g) * Math.cos(el), -Math.sin(el), Math.sin(g) * Math.cos(el)));
            double[] start = add(p.f, v((hash(s + 2) - .5) * p.r * .5, p.m[1] * .45 * hash(s + 3), (hash(s + 4) - .5) * p.r * .5)), u = across(d), w = cross(d, u);
            if (c < .12) {
                pen.cone(p.c, p.c, add(start, sc(d, -p.r * 2.6)), add(start, sc(d, -p.r * 2.6 * (1 - c / .12))), .004, .02, 0, .8 * a, 4);
                continue;
            }
            double f = (c - .12) / .88;
            pen.line(br(p.c, .8), start, add(start, sc(d, Math.min(1, f * 3) * p.r * .75)), .03, a * (1 - f));
            double[] last = null;
            for (int i = 0; i <= 40; i++) {
                double[] q = add(sc(d, Math.cos(.75)), sd(u, w, TAU * i / 40, Math.sin(.75)));
                double qa = q[0] * q[0] + q[2] * q[2], qb = 2 * ((start[0] - p.f[0]) * q[0] + (start[2] - p.f[2]) * q[2]);
                double qc = Math.pow(start[0] - p.f[0], 2) + Math.pow(start[2] - p.f[2], 2) - p.r * p.r;
                double t = (-qb + Math.sqrt(Math.max(0, qb * qb - 4 * qa * qc))) / (2 * qa + 1e-9);
                t = Math.min(t, q[1] < 0 ? (p.f[1] - p.m[1] - start[1]) / q[1] : 1e9);
                double go = Math.min(1, f / .3) * p.r * 2.4;
                double[] at = add(start, sc(q, Math.min(t, go)));
                if (f < .45 && i % 2 == 0) pen.cone(p.c, p.c, add(start, sc(q, Math.max(0, Math.min(t, go) - 1.4))), at, .004, .014, 0, .55 * a * (1 - f / .45), 4);
                if (last != null && go < t) pen.line(p.c, last, at, .03, .8 * a);
                if (go >= t && i < 40) {
                    double flash = Math.max(0, 1 - (f - t / (p.r * 2.4) * .3) * 1.5);
                    if (flash > 0) {
                        pen.spark(br(p.second(), .45), at, .13 * (.6 + .7 * hash(s + i * 7)), flash * a);
                        pen.spark(p.second(), at, .24, .16 * flash * a);
                    }
                }
                last = at;
            }
        }
    }

    private void voidpit(SceneShape p, double a) {
        pen.hoop(p.c, p.f, U, p.r * 1.02, .05, .8 * a);
        pen.hoop(br(p.c, .4), p.f, U, p.r * .98, .02, a);
        for (int i = 0; i < 46; i++) {
            double k = pm(T * .006 * p.s * (.7 + .6 * hash(i * 5)) + hash(i * 3), 1), g = hash(i * 7) * TAU, r = p.r * .96 * (1 - k * k);
            pen.spark(i % 4 == 0 ? WHITE : br(p.c, .5), add(p.f, v(Math.cos(g) * r, .03, Math.sin(g) * r)), .028 * (1 - k * .6), Math.min(1, k * 6) * (1 - k * k) * a);
        }
    }

    private void launch(SceneShape p, double a) {
        double c = pm(T / (p.sp == 0 ? 80 : p.sp), 1);
        double[] al = sub(p.e, p.f), w = norm(al), d = p.second(), u = across(w), side = cross(w, u);
        int hoops = p.amount(8);
        if (c < .5) {
            double k = c / .5;
            for (int i = 0; i < 22; i++) {
                double h = pm(k * 3 + hash(i * 3), 1), g = hash(i * 7) * TAU;
                pen.spark(d, add(p.f, add(sd(u, side, g, (1 - h) * p.r * 1.5), sc(w, -.8 * (1 - h) * (hash(i * 5) - .2)))), .035 * Math.min(1, h * 4), k * a);
            }
            pen.ball(d, p.f, .12 + .3 * k, .55 * k * a);
            for (int i = 0; i < hoops; i++) pen.hoop(p.c, add(p.f, sc(al, (i + .5) / hoops)), w, p.r, .018, .35 * k * a);
        } else if (c < .62) {
            double x = (c - .5) / .12, k = Math.pow(x, 1.7), b = Math.pow(Math.max(0, x - .22), 1.7);
            double[] head = add(p.f, sc(al, k));
            pen.cone(p.c, br(d, .6), add(p.f, sc(al, b)), head, .02, p.r * .24, 0, a, 8);
            pen.cone(WHITE, WHITE, add(p.f, sc(al, ler(.6, b, k))), head, .01, .1, 0, a, 6);
            for (int i = 0; i < hoops; i++) {
                double at = (i + .5) / hoops, z = k < at ? 0 : Math.exp(-(k - at) * 7);
                if (z > .03) pen.hoop(br(p.c, .5 * z), add(p.f, sc(al, at)), w, p.r * (1 + .05 * z), .03 + .05 * z, z * a);
                else pen.hoop(p.c, add(p.f, sc(al, at)), w, p.r, .018, .35 * a);
            }
        } else {
            double k = (c - .62) / .38, o = 1 - k;
            double[] e = add(p.e, sc(w, -.05));
            pen.ball(br(d, .6), e, .25 + 1.3 * Math.sqrt(k), o * o * .8 * a);
            pen.hoop(d, e, w, .2 + 1.9 * Math.sqrt(k), .06 * o, o * a);
            for (int i = 0; i < 34; i++) {
                double reach = k * 3.2 * (.5 + hash(i * 11));
                double[] way = norm(add(sc(w, -1), sd(u, side, hash(i * 7) * TAU, .25 + .9 * hash(i * 5))));
                pen.cone(i % 3 != 0 ? p.c : d, br(d, .5), add(e, sc(way, Math.max(0, reach - .5 * o))), add(e, add(sc(way, reach), v(0, -.8 * k * k, 0))), 0, .035 * o, 0,
                        a * o, 4);
            }
        }
    }

    private void capsule(SceneShape p, double a) {
        double c = state.shown();
        double[] d = p.d == null ? v(1, .75, .35) : p.d;
        if (c >= .3) {
            pen.ball(d, add(p.f, v(0, p.w * .42, 0)), p.r * .55, .25 * ease((c - .3) / .25) * (1 - ease((c - .85) / .15)) * a);
            return;
        }
        double k = c / .3;
        for (int i = 0; i < 2; i++) {
            int side = i == 1 ? 1 : -1;
            double[] q = add(p.f, v(0, p.w * k, side * SceneSolid.capsule(k) * p.r * 1.03));
            pen.spark(d, q, .11, a);
            for (int j = 0; j < 7; j++) {
                double x = T * .13 + hash(j * 3 + i), h = x - Math.floor(x), g = hash(j * 17 + i * 5 + floor(x)) * TAU;
                pen.spark(d, add(q, v(Math.cos(g) * h * .5, Math.sin(g) * h * .35 - h * h * .5, side * h * .45)), .035 * (1 - h), a * (1 - h));
            }
            for (int j = 0; j < 10; j++) {
                double b0 = j / 10.0 * k, b1 = (j + 1) / 10.0 * k;
                if (b1 <= 0) continue;
                pen.line(d, add(p.f, v(0, p.w * b0, side * SceneSolid.capsule(b0) * p.r * 1.02)), add(p.f, v(0, p.w * b1, side * SceneSolid.capsule(b1) * p.r * 1.02)), .022,
                        (.3 + .6 * b1 / k) * a);
            }
        }
    }
}
