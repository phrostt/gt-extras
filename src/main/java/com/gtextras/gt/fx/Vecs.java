package com.gtextras.gt.fx;

/** Small helpers for points and colours kept as three numbers. */
final class Vecs {

    static final double TAU = Math.PI * 2;
    static final double[] U = { 0, 1, 0 }, L = { 1, 0, 0 }, F = { 0, 0, 1 };

    private Vecs() {}

    static double[] v(double x, double y, double z) {
        return new double[] { x, y, z };
    }

    static double[] add(double[] a, double[] b) {
        return new double[] { a[0] + b[0], a[1] + b[1], a[2] + b[2] };
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] { a[0] - b[0], a[1] - b[1], a[2] - b[2] };
    }

    static double[] sc(double[] a, double k) {
        return new double[] { a[0] * k, a[1] * k, a[2] * k };
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] { a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0] };
    }

    static double len(double[] a) {
        return Math.sqrt(dot(a, a));
    }

    static double[] norm(double[] a) {
        double l = len(a);
        return l < 1e-6 ? new double[3] : sc(a, 1 / l);
    }

    static double[] lp(double[] a, double[] b, double k) {
        return new double[] { a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k };
    }

    static double ler(double k, double a, double b) {
        return a + (b - a) * k;
    }

    static double cl(double v, double a, double b) {
        return v < a ? a : Math.min(v, b);
    }

    static double pm(double a, double b) {
        return ((a % b) + b) % b;
    }

    static double ease(double x) {
        x = cl(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    static double hash(int seed) {
        return EffectDrawing.hash(seed);
    }

    static int floor(double x) {
        return (int) Math.floor(x);
    }

    /** The same colour, part of the way to white. */
    static double[] br(double[] c, double w) {
        return new double[] { c[0] + (1 - c[0]) * w, c[1] + (1 - c[1]) * w, c[2] + (1 - c[2]) * w };
    }

    static double[] main(char axis) {
        return axis == 'x' ? L : axis == 'z' ? F : U;
    }

    static double[] around(double g) {
        return new double[] { Math.cos(g), 0, Math.sin(g) };
    }

    static double[] sd(double[] s, double[] u, double g, double r) {
        double c = Math.cos(g) * r, q = Math.sin(g) * r;
        return new double[] { s[0] * c + u[0] * q, s[1] * c + u[1] * q, s[2] * c + u[2] * q };
    }

    static double[] across(double[] w) {
        return norm(cross(w, Math.abs(w[1]) > .99 ? L : U));
    }

    /** Colour of something glowing at this temperature. */
    static double[] black(double t) {
        t /= 100;
        double r = t <= 66 ? 1 : cl(1.293 * Math.pow(t - 60, -.1332), 0, 1);
        double g = t <= 66 ? cl(.39 * Math.log(t) - .632, 0, 1) : cl(1.13 * Math.pow(t - 60, -.0755), 0, 1);
        double b = t >= 66 ? 1 : t <= 19 ? 0 : cl(.543 * Math.log(t - 10) - 1.196, 0, 1);
        return new double[] { r, g, b };
    }

    static double plen(double[][] path) {
        double length = 0;
        for (int i = 1; i < path.length; i++) length += len(sub(path[i], path[i - 1]));
        return length;
    }

    static double[] along(double[][] path, double k) {
        k = cl(k, 0, 1);
        double d = k * plen(path);
        for (int i = 1; i < path.length; i++) {
            double s = len(sub(path[i], path[i - 1]));
            if (d <= s || i == path.length - 1) return lp(path[i - 1], path[i], s == 0 ? 0 : d / s);
            d -= s;
        }
        return path[0];
    }
}
