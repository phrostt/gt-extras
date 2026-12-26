package com.gtextras.gt.fx;

import java.util.ArrayList;
import java.util.List;

/** A part of a machine's effects together with the blocks of that machine it belongs to. */
final class SceneShape {

    /** A block of the structure: its middle, its open sides, and how many blocks it is from where a flow starts. */
    static final class Cell {
        final int x, y, z;
        final double[] p;
        final List<int[]> open = new ArrayList<>();
        int steps = 999;
        double along;

        Cell(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.p = new double[] { x + .5, y + .5, z + .5 };
        }
    }

    final EffectPart part;
    final EffectPart.Kind kind;
    final double[] at;
    final double[] f;
    final double[] e;
    final double[][] path;
    final double[] c;
    final double[] d;
    final double[] m;
    final double[] v;
    final double r, w, s, a, tp, tu, o, st, clear, ph, sp;
    /** The way a glow runs over the blocks. */
    final double[] wv;
    final int n, points;
    List<Cell> cells = List.of();
    double low, high, heat;
    double hole;

    SceneShape(EffectPart part) {
        this(part, part.from);
    }

    SceneShape(EffectPart part, double[] from) {
        this.part = part;
        this.kind = part.kind;
        this.at = from;
        this.f = middle(from);
        this.e = part.to == null ? null : middle(part.to);
        this.path = part.path == null ? null : new double[part.path.length][];
        if (path != null) for (int i = 0; i < path.length; i++) path[i] = middle(part.path[i]);
        this.c = wide(part.color);
        this.d = part.second == null ? null : wide(part.second);
        this.m = part.move;
        this.v = part.push;
        this.r = part.radius;
        this.w = part.width;
        this.s = part.speed;
        this.a = part.alpha;
        this.tp = part.taper;
        this.tu = part.turns;
        this.o = part.spread;
        this.st = part.stretch;
        this.clear = part.clear;
        this.ph = part.phase;
        this.sp = part.period;
        this.wv = part.towards;
        this.n = part.count;
        this.points = part.points;
    }

    private static double[] middle(double[] p) {
        return new double[] { p[0] + .5, p[1] + .5, p[2] + .5 };
    }

    private static double[] wide(float[] c) {
        return new double[] { c[0], c[1], c[2] };
    }

    double[] second() {
        return d == null ? c : d;
    }

    int amount(int normal) {
        return n < 0 ? normal : n;
    }

    int seed() {
        return (int) Math.round(at[0] * 131 + at[1] * 17 + at[2] * 911);
    }

    boolean mode(String name) {
        return name.equals(part.mode);
    }
}
