package com.gtextras.gt.fx;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Turns the parts of one machine into shapes for one frame. Everything here depends only on what it is given. */
final class EffectDrawing {

    static final float FLASH = 12;
    private static final float[] BLACK = { 0.01f, 0.005f, 0.02f };
    /** Some shader packs wipe out anything fainter than half, so whatever has to be seen stays above it. */
    private static final float SOLID = 0.85f, HALO = 0.14f;

    static class State {
        float spool;
        float power;
        float shown;
        float flash = FLASH;
        /** How far the plants are, 0 to 1, and the ticks since they were last picked. */
        float grown;
        float picked = 100;
        /** How far vines have climbed. They stay up until the machine stops. */
        float climbed;
        String recipe = "";
        /** Ids of the running recipe and of what it uses, which decide how a rocket looks. */
        String cargo = "";
        final RocketFlight flight = new RocketFlight();
    }

    /** Turns pattern positions into positions next to the controller. */
    record Frame(Vec3 left, Vec3 up, Vec3 front, double[] controller) {

        Vec3 at(double[] p) {
            return left.scale(p[0] - controller[0]).add(up.scale(p[1] - controller[1]))
                    .add(front.scale(p[2] - controller[2]));
        }

        Vec3 way(double[] d) {
            return left.scale(d[0]).add(up.scale(d[1])).add(front.scale(d[2]));
        }

        Vec3 main(char axis) {
            return axis == 'x' ? left : axis == 'z' ? front : up;
        }

        Vec3 around(char axis, double angle) {
            Vec3 a = axis == 'x' ? up : left, b = axis == 'z' ? up : front;
            return a.scale(Math.cos(angle)).add(b.scale(Math.sin(angle)));
        }
    }

    private final Frame frame;
    private final State state;
    private final float time;
    private final List<EffectPart> parts;
    private boolean chosen;
    private boolean dark;
    private int beams;

    EffectDrawing(Frame frame, State state, float time, List<EffectPart> parts) {
        this.frame = frame;
        this.state = state;
        this.time = time;
        this.parts = parts;
        for (EffectPart part : parts) {
            if (part.kind == EffectPart.Kind.BEAM && part.delay < 0) beams++;
            if (part.dark) dark = true;
            if (highlighted(part)) chosen = true;
        }
    }

    boolean hasDark() {
        return dark;
    }

    void draw(EffectShapes out, boolean shade) {
        int beam = 0;
        for (EffectPart part : parts) {
            float start = part.kind == EffectPart.Kind.BEAM && part.delay < 0 ? 0.8f * beam++ / Math.max(1, beams) : 0;
            if (shade && !part.dark) continue;
            if (part.kind == EffectPart.Kind.FLASH) {
                if (!shade) flash(out, part);
                continue;
            }
            if (part.kind == EffectPart.Kind.ROCKET) {
                if (!shade) exhaust(out, part);
                continue;
            }
            float lit = lit(part, state, start);
            float alpha = (float) part.alpha * (part.always ? 1 : state.power);
            if (part.turnCount > 0 || part.beat != null) alpha *= (float) new SceneState(time, state.spool, state.power, state.shown).moment(part);
            if (lit <= 0 || alpha <= 0) continue;
            if (shade) {
                shade(out, part, lit, alpha);
                continue;
            }
            switch (part.kind) {
                case BEAM -> beam(out, part, lit, alpha);
                case ORB -> orb(out, part, lit * alpha);
                case RING -> ring(out, part, lit * alpha);
                case HELIX -> helix(out, part, lit, alpha);
                case HOOPS -> hoops(out, part, lit, alpha);
                case ARC -> arc(out, part, lit * alpha);
                case MOTES -> motes(out, part, lit, alpha);
                case RISE -> rise(out, part, lit, alpha);
                case SIGIL -> sigil(out, part, lit, alpha);
                case CUBE -> cube(out, part, lit, alpha);
                case GEM -> gem(out, part, lit, alpha);
                case RIPPLE -> ripple(out, part, lit, alpha);
                case SWEEP -> sweep(out, part, lit * alpha);
                case RAYS -> rays(out, part, lit, alpha);
                case FRAME -> frame(out, part, lit, alpha);
                case ZAPS -> zaps(out, part, lit * alpha);
                case TRACE -> trace(out, part, lit, alpha);
                case PLANT -> pick(out, part, alpha);
                default -> {}
            }
        }
    }

    static float lit(EffectPart part, State state, float start) {
        if (part.always) return 1;
        float from = part.delay >= 0 ? (float) part.delay * 0.8f : start;
        return Mth.clamp((state.spool - from) / 0.2f, 0, 1);
    }

    /** Where a part is now, on its orbit if it has one. */
    static Vec3 place(EffectPart part, Frame frame, float time) {
        Vec3 at = frame.at(part.from);
        if (part.orbit == 0) return at;
        double angle = time * 0.04 * part.speed + part.delay * 7;
        Vec3 main = frame.main(part.axis), out = frame.around(part.axis, angle);
        double lean = Math.toRadians(part.tilt);
        Vec3 low = frame.around(part.axis, 0);
        double along = out.dot(low);
        Vec3 leaned = out.subtract(low.scale(along)).add(low.scale(along * Math.cos(lean))).add(main.scale(along * Math.sin(lean)));
        return at.add(leaned.scale(part.orbit));
    }

    static float[] color(EffectPart part, float time) {
        return part.second == null ? part.color : mix(part.color, part.second, 0.5f + 0.5f * Mth.sin(time * 0.06f * (float) part.speed));
    }

    private boolean highlighted(EffectPart part) {
        return part.highlight != null && state.recipe.contains(part.highlight);
    }

    private double size(EffectPart part) {
        return part.radius * (part.grow ? 0.25 + 0.75 * state.shown : 1);
    }

    private float turn(EffectPart part) {
        return time * 0.05f * (float) part.speed;
    }

    /** What a round part turns around: its axis, leaning over by its tilt. */
    private Vec3 normal(EffectPart part) {
        double lean = Math.toRadians(part.tilt);
        return frame.main(part.axis).scale(Math.cos(lean)).add(frame.around(part.axis, turn(part)).scale(Math.sin(lean))).normalize();
    }

    private void shade(EffectShapes out, EffectPart part, float lit, float alpha) {
        switch (part.kind) {
            case BEAM -> {
                Vec3 from = frame.at(part.from), to = from.lerp(frame.at(part.to), lit);
                double width = part.width * (highlighted(part) ? 1.7 : 1);
                out.beam(BLACK, from, to, width * 0.75, SOLID * alpha, SOLID * alpha);
            }
            case ORB -> out.ball(BLACK, place(part, frame, time), beat(part) * 0.96, 0.95f * lit * alpha);
            case RING -> out.ring(BLACK, place(part, frame, time), normal(part), size(part), part.width * 0.7, 1.6f * lit * alpha, 0);
            case GEM -> gemFaces(out, part, BLACK, lit * 0.95, 0.95f * alpha);
            default -> {}
        }
    }

    private void beam(EffectShapes out, EffectPart part, float lit, float alpha) {
        boolean highlighted = highlighted(part);
        Vec3 from = frame.at(part.from), full = frame.at(part.to);
        Vec3 to = from.lerp(full, lit);
        double width = part.width * (highlighted ? 1.7 : 1);
        float strong = alpha;
        if (chosen && !highlighted && part.highlight != null) alpha *= 0.7f;
        float breath = 0.88f + 0.12f * Mth.sin(time * 0.15f * (float) part.speed);
        float[] a = part.color, b = part.second == null ? a : mix(a, part.second, lit);
        out.cone(a, b, from, to, width * 2.4, width * 2.4, 0.13f * alpha * breath, 0.13f * alpha * breath, 8);
        out.cone(a, b, from, to, width * 1.3, width * 1.3, 0.35f * alpha * breath, 0.35f * alpha * breath, 8);
        float[] core = part.dark ? a : bright(a, 0.7f), end = part.dark ? b : bright(b, 0.7f);
        if (!part.dark) out.cone(core, end, from, to, width * 0.5, width * 0.5, 0.9f * alpha, 0.9f * alpha, 6);
        out.ball(a, from, width * 2.6, 0.12f * alpha);
        out.ball(core, from, width * 1.6, 0.35f * alpha);
        double length = from.distanceTo(full);
        if (length < 0.1 || part.speed == 0) return;
        double gap = 2, reach = 0.6, nose = 0.16, thick = Math.max(width * 1.8, 0.13);
        for (double d = Mth.positiveModulo(time * 0.12 * part.speed, gap); d < length * lit; d += gap) {
            float[] here = part.second == null ? a : mix(a, part.second, (float) (d / length));
            float[] glow = bright(here, 0.4f), hot = bright(here, 0.88f);
            Vec3 tail = from.lerp(full, Math.max(0, d - reach) / length), head = from.lerp(full, d / length);
            Vec3 tip = from.lerp(full, Math.min(length, d + nose) / length);
            out.cone(glow, tail, head, thick * 0.6, thick * 1.5, 0, 0.45f * strong);
            out.cone(glow, head, tip, thick * 1.5, 0, 0.45f * strong, 0.45f * strong);
            out.cone(hot, tail, head, thick * 0.3, thick, 0, 0.95f * strong);
            out.cone(hot, head, tip, thick, 0, 0.95f * strong, 0.95f * strong);
        }
    }

    /** Seeds and petals that fly off a plant when it is picked. */
    private void pick(EffectShapes out, EffectPart part, float alpha) {
        float k = state.picked / 24;
        if (k >= 1) return;
        Vec3 at = frame.at(part.from).add(frame.up().scale(part.radius * 0.7));
        float[] second = part.second == null ? part.color : part.second;
        for (int i = 0; i < part.amount(6); i++) {
            int seed = seed(part) + i * 37;
            double angle = hash(seed) * Math.PI * 2, out1 = part.radius * (0.2 + 0.7 * k * (0.5 + hash(seed + 3)));
            Vec3 spot = at.add(frame.around('y', angle + k).scale(out1)).add(frame.up().scale(k * (0.4 + 0.8 * hash(seed + 7)) - 0.5 * k * k));
            float[] c = i % 2 == 0 ? part.color : second;
            double size = part.width * (1 - k) * (0.7 + 0.6 * hash(seed + 11));
            out.spark(bright(c, 0.4f), spot, size, 0.9f * alpha);
            out.spark(c, spot, size * 2.2, HALO * alpha);
        }
    }

    static int seed(EffectPart part) {
        return (int) Math.round(part.from[0] * 131 + part.from[1] * 17 + part.from[2] * 911);
    }

    private double beat(EffectPart part) {
        return size(part) * (1 + 0.03 * Mth.sin(time * 0.2f * (float) part.speed));
    }

    private void orb(EffectShapes out, EffectPart part, float alpha) {
        Vec3 at = place(part, frame, time);
        double radius = beat(part);
        float[] c = color(part, time);
        if (!part.dark) out.ball(bright(c, 0.7f), at, radius * 0.9, 0.22f * alpha);
        out.ball(c, at, radius, 0.20f * alpha);
        out.ball(c, at, radius * 1.10, 0.10f * alpha);
        out.ball(c, at, radius * 1.22, 0.05f * alpha);
    }

    private void ring(EffectShapes out, EffectPart part, float alpha) {
        Vec3 at = place(part, frame, time), normal = normal(part);
        float[] c = color(part, time);
        out.ring(c, at, normal, size(part), part.width * 2.2, 0.16f * alpha, turn(part) * 2);
        out.ring(part.dark ? c : bright(c, 0.45f), at, normal, size(part), part.width, 0.75f * alpha, turn(part) * 2);
    }

    private void helix(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 from = frame.at(part.from), along = frame.at(part.to).subtract(from);
        double length = along.length();
        if (length < 0.05) return;
        Vec3 way = along.scale(1 / length), side = across(way), up = way.cross(side);
        double far = part.taper < 0 ? part.radius : part.taper;
        double turns = part.turns != 0 ? part.turns : length / Math.max(0.6, 3 * Math.max(part.radius, far));
        int strands = part.amount(2), steps = Math.max(12, Math.min(72, (int) (Math.abs(turns) * 14)));
        float spin = -turn(part) * 1.6f;
        Vec3[][] points = new Vec3[strands][steps + 1];
        for (int s = 0; s < strands; s++) {
            for (int i = 0; i <= steps; i++) {
                double k = lit * i / steps;
                points[s][i] = from.add(along.scale(k)).add(EffectShapes.around(side, up,
                        (float) (Mth.TWO_PI * (turns * k + (double) s / strands) + spin), Mth.lerp(k, part.radius, far)));
            }
        }
        for (int s = 0; s < strands; s++) {
            float[] base = part.second != null && s % 2 == 1 ? part.second : part.color;
            float[] core = bright(base, 0.45f);
            for (int i = 0; i < steps; i++) {
                double fade = Math.min(1, Math.min(i + 1, steps - i) / 4.0);
                double next = Math.min(1, Math.min(i + 2, steps - i - 1) / 4.0);
                out.cone(base, base, points[s][i], points[s][i + 1], part.width * 2.4 * fade, part.width * 2.4 * next, HALO * alpha, HALO * alpha, 4);
                out.cone(core, core, points[s][i], points[s][i + 1], part.width * fade, part.width * next, SOLID * alpha, SOLID * alpha, 4);
            }
        }
        if (!part.rungs || strands < 2) return;
        for (int i = 3; i < steps - 1; i += 3) {
            Vec3 a = points[0][i], b = points[1][i], middle = a.lerp(b, 0.5);
            out.line(bright(part.color, 0.3f), a, middle, part.width * 0.55, SOLID * alpha);
            out.line(bright(part.second == null ? part.color : part.second, 0.3f), middle, b, part.width * 0.55, SOLID * alpha);
        }
    }

    private void hoops(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 from = frame.at(part.from), along = frame.at(part.to).subtract(from);
        double length = along.length();
        if (length < 0.05) return;
        Vec3 way = along.scale(1 / length);
        double far = part.taper < 0 ? part.radius : part.taper;
        int count = part.amount(4);
        for (int i = 0; i < count; i++) {
            double k = Mth.positiveModulo((double) i / count + time * 0.035 * part.speed / length, 1);
            double thick = part.width * Math.min(1, Math.min(k, 1 - k) * 6) * lit;
            float[] c = part.second == null ? part.color : mix(part.color, part.second, (float) k);
            Vec3 at = from.add(along.scale(k));
            double radius = Mth.lerp(k, part.radius, far);
            out.hoop(c, at, way, radius, thick * 2.4, HALO * alpha);
            out.hoop(bright(c, 0.45f), at, way, radius, thick, SOLID * alpha);
        }
    }

    private void arc(EffectShapes out, EffectPart part, float alpha) {
        Vec3 from = frame.at(part.from), along = frame.at(part.to).subtract(from);
        double length = along.length();
        if (length < 0.05) return;
        Vec3 way = along.scale(1 / length), side = across(way), up = way.cross(side);
        int steps = Math.max(5, Math.min(14, (int) (length * 3)));
        double jump = Math.min(0.5, length * 0.12);
        for (int bolt = 0; bolt < part.amount(2); bolt++) {
            double clock = time * 0.22 * part.speed + bolt * 0.37;
            int seed = (int) Math.floor(clock) * 31 + bolt * 977 + (int) (part.from[0] * 13 + part.from[2] * 7 + part.to[1] * 5);
            double left = 1 - (clock - Math.floor(clock));
            if (hash(seed) > 0.78f) continue;
            float[] c = part.second != null && bolt % 2 == 1 ? part.second : part.color;
            double width = part.width * (0.45 + 0.75 * left);
            Vec3 last = from;
            for (int i = 1; i <= steps; i++) {
                double k = (double) i / steps, room = i == steps ? 0 : jump * Math.sin(Math.PI * k) + 0.04;
                Vec3 next = from.add(along.scale(k)).add(side.scale((hash(seed + i * 17) - 0.5) * 2 * room))
                        .add(up.scale((hash(seed + i * 29) - 0.5) * 2 * room));
                out.line(c, last, next, width * 2.6, HALO * 1.6f * alpha);
                out.line(bright(c, 0.75f), last, next, width, 0.95f * alpha);
                if (i > 1 && i < steps && hash(seed + i * 41) > 0.72f) {
                    Vec3 fork = next.add(way.scale(0.3 * jump + 0.1)).add(side.scale((hash(seed + i * 53) - 0.5) * 3 * jump))
                            .add(up.scale((hash(seed + i * 61) - 0.5) * 3 * jump));
                    out.cone(bright(c, 0.6f), bright(c, 0.6f), next, fork, width * 0.7, 0, 0.9f * alpha, 0.9f * alpha, 4);
                }
                last = next;
            }
            out.spark(bright(c, 0.8f), last, width * 3, 0.9f * alpha);
        }
    }

    private void motes(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 at = place(part, frame, time);
        int count = part.amount(10);
        double trail = part.stretch > 0 ? part.stretch : 0.5, radius = size(part);
        for (int i = 0; i < count; i++) {
            double r = radius * (0.7 + 0.3 * hash(i * 7 + 3)) * (0.4 + 0.6 * lit);
            double lean = Math.toRadians(part.tilt == 0 ? hash(i * 11 + 5) * 150 - 75 : part.tilt * (hash(i * 11 + 5) * 2 - 1));
            double node = hash(i * 13 + 1) * Math.PI * 2, rate = 0.05 * part.speed * (0.7 + 0.6 * hash(i * 19 + 2));
            double angle = hash(i * 23 + 9) * Math.PI * 2 + time * rate;
            float[] c = part.second != null && i % 2 == 1 ? part.second : part.color;
            Vec3 head = at.add(circle(part.axis, node, lean, angle, r));
            Vec3 last = head;
            for (int s = 1; s <= 3; s++) {
                Vec3 next = at.add(circle(part.axis, node, lean, angle - Math.signum(part.speed) * trail / Math.max(0.3, r) * s / 3, r));
                out.cone(c, c, last, next, part.width * 0.7 * (4 - s) / 3, part.width * 0.7 * (3 - s) / 3, SOLID * alpha, SOLID * alpha, 4);
                last = next;
            }
            out.spark(bright(c, 0.7f), head, part.width * 1.3, 0.95f * alpha);
            out.spark(c, head, part.width * 2.8, HALO * alpha);
        }
    }

    private Vec3 circle(char axis, double node, double lean, double angle, double radius) {
        Vec3 a = frame.around(axis, node), b = frame.around(axis, node + Math.PI / 2);
        Vec3 c = b.scale(Math.cos(lean)).add(frame.main(axis).scale(Math.sin(lean)));
        return a.scale(Math.cos(angle) * radius).add(c.scale(Math.sin(angle) * radius));
    }

    private void rise(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 from = frame.at(part.from), along = frame.at(part.to).subtract(from);
        double height = along.length();
        if (height < 0.05) return;
        Vec3 way = along.scale(1 / height);
        int count = part.amount(12);
        for (int i = 0; i < count; i++) {
            double clock = time * 0.03 * part.speed * (0.7 + 0.6 * hash(i * 5 + 4)) / height + hash(i * 3 + 8);
            int lap = (int) Math.floor(clock);
            double k = clock - lap, spot = hash(i * 17 + lap * 71) * Math.PI * 2;
            double r = part.radius * Math.sqrt(hash(i * 29 + lap * 37)), sway = part.stretch > 0 ? 0 : 0.12 * Math.sin(k * 9 + i);
            double thick = part.width * (0.6 + 0.7 * hash(i * 41)) * Math.min(1, Math.min(k, 1 - k) * 5) * lit;
            if (thick <= 0.003) continue;
            float[] c = part.second == null ? part.color : mix(part.color, part.second, (float) k);
            Vec3 at = from.add(along.scale(k)).add(frame.around('y', spot).scale(r + sway));
            if (part.stretch > 0) {
                Vec3 tail = at.subtract(way.scale(Math.min(part.stretch, k * height)));
                out.cone(c, c, tail, at, 0, thick, SOLID * alpha, SOLID * alpha, 4);
                out.cone(bright(c, 0.6f), bright(c, 0.6f), at, at.add(way.scale(thick * 1.5)), thick, 0, 0.95f * alpha, 0.95f * alpha, 4);
            } else {
                out.spark(bright(c, 0.5f), at, thick, 0.9f * alpha);
                out.spark(c, at, thick * 2.2, HALO * alpha);
            }
        }
    }

    private void sigil(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 at = place(part, frame, time), normal = normal(part), side = across(normal), up = normal.cross(side);
        double radius = size(part) * (0.3 + 0.7 * lit), width = part.width;
        float turn = turn(part) * 0.5f;
        float[] c = part.color, d = part.second == null ? c : part.second;
        out.hoop(c, at, normal, radius, width * 2.4, HALO * alpha);
        out.hoop(bright(c, 0.4f), at, normal, radius, width, SOLID * alpha);
        out.hoop(bright(c, 0.4f), at, normal, radius * 0.86, width * 0.6, SOLID * alpha);
        int points = part.points, skip = points < 5 ? 1 : points == 7 || points >= 9 ? 3 : 2;
        star(out, bright(d, 0.35f), at, side, up, radius * 0.86, points, skip, turn, width * 0.8, alpha);
        star(out, bright(c, 0.35f), at, side, up, radius * 0.42, Math.max(3, points / 2 + 1), 1, -turn * 2, width * 0.6, alpha);
        for (int i = 0; i < points; i++) {
            Vec3 tip = at.add(EffectShapes.around(side, up, turn + Mth.TWO_PI * i / points, radius * 0.93));
            out.spark(bright(d, 0.7f), tip, width * 2.2, 0.95f * alpha);
        }
    }

    private static void star(EffectShapes out, float[] c, Vec3 at, Vec3 side, Vec3 up, double radius, int points, int skip,
                             float turn, double width, float alpha) {
        for (int i = 0; i < points; i++) {
            Vec3 a = at.add(EffectShapes.around(side, up, turn + Mth.TWO_PI * i / points, radius));
            Vec3 b = at.add(EffectShapes.around(side, up, turn + Mth.TWO_PI * (i + skip) / points, radius));
            out.line(c, a, b, width, SOLID * alpha);
        }
    }

    private void cube(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 at = place(part, frame, time);
        int nested = Math.min(4, part.amount(1));
        Vec3[][] corners = new Vec3[nested][8];
        for (int n = 0; n < nested; n++) {
            double half = size(part) * lit * 0.5 * (1 - 0.45 * n / Math.max(1, nested - 1.0) * (nested > 1 ? 1 : 0));
            double spin = turn(part) * (nested > 1 ? 0.6 : 0.8), nod = part.tilt == 0 ? spin * 0.6 : Math.toRadians(part.tilt);
            Vec3 a = frame.around('y', spin), b = frame.around('y', spin + Math.PI / 2);
            Vec3 u = frame.up().scale(Math.cos(nod)).add(b.scale(Math.sin(nod))), v = b.scale(Math.cos(nod)).subtract(frame.up().scale(Math.sin(nod)));
            for (int i = 0; i < 8; i++) {
                corners[n][i] = at.add(a.scale((i & 1) == 0 ? -half : half)).add(u.scale((i & 2) == 0 ? -half : half))
                        .add(v.scale((i & 4) == 0 ? -half : half));
            }
            float[] c = part.second != null && n % 2 == 1 ? part.second : part.color;
            for (int i = 0; i < 8; i++) {
                for (int bit = 1; bit < 8; bit <<= 1) {
                    if ((i & bit) != 0) continue;
                    out.line(c, corners[n][i], corners[n][i | bit], part.width * 2.2, HALO * alpha);
                    out.line(bright(c, 0.45f), corners[n][i], corners[n][i | bit], part.width, SOLID * alpha);
                }
                out.spark(bright(c, 0.75f), corners[n][i], part.width * 2, 0.95f * alpha);
                if (n > 0) out.line(bright(c, 0.2f), corners[n - 1][i], corners[n][i], part.width * 0.6, SOLID * alpha);
            }
        }
    }

    private void gem(EffectShapes out, EffectPart part, float lit, float alpha) {
        gemFaces(out, part, color(part, time), lit, 0.6f * alpha);
        Vec3[] p = gemPoints(part, lit);
        float[] edge = bright(color(part, time), 0.65f);
        for (int i = 0; i < 6; i++) {
            Vec3 a = p[i + 2], b = p[(i + 1) % 6 + 2];
            out.line(edge, a, b, part.width, 0.95f * alpha);
            out.line(edge, a, p[0], part.width * 0.8, 0.95f * alpha);
            out.line(edge, a, p[1], part.width * 0.8, 0.95f * alpha);
        }
    }

    private Vec3[] gemPoints(EffectPart part, double lit) {
        Vec3 at = place(part, frame, time).add(frame.up().scale(0.06 * Mth.sin(time * 0.1f)));
        double tall = size(part) * lit, wide = tall * 0.42;
        Vec3[] p = new Vec3[8];
        p[0] = at.add(frame.up().scale(tall));
        p[1] = at.subtract(frame.up().scale(tall * 0.75));
        for (int i = 0; i < 6; i++) p[i + 2] = at.add(frame.around('y', turn(part) + Math.PI * i / 3).scale(wide)).add(frame.up().scale(tall * 0.22));
        return p;
    }

    private void gemFaces(EffectShapes out, EffectPart part, float[] c, double lit, float alpha) {
        Vec3[] p = gemPoints(part, lit);
        for (int i = 0; i < 6; i++) {
            Vec3 a = p[i + 2], b = p[(i + 1) % 6 + 2];
            float[] face = part.dark && c == BLACK ? c : bright(c, 0.12f * (i % 3));
            out.quad(face, a, alpha, b, alpha, p[0], alpha, p[0], alpha);
            out.quad(face, b, alpha, a, alpha, p[1], alpha, p[1], alpha);
        }
    }

    private void ripple(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 at = place(part, frame, time), normal = normal(part);
        int count = part.amount(3);
        for (int i = 0; i < count; i++) {
            double k = Mth.positiveModulo((double) i / count + time * 0.012 * part.speed, 1);
            double thick = part.width * Math.min(1, k * 8) * (1 - k) * 1.4 * lit;
            float[] c = part.second == null ? part.color : mix(part.color, part.second, (float) k);
            out.hoop(c, at, normal, size(part) * k, thick * 2.4, HALO * alpha);
            out.hoop(bright(c, 0.45f), at, normal, size(part) * k, thick, SOLID * alpha);
        }
    }

    private void sweep(EffectShapes out, EffectPart part, float alpha) {
        double phase = time * 0.05 * part.speed, k = 0.5 - 0.5 * Math.cos(phase), was = 0.5 - 0.5 * Math.cos(phase - 0.55 * Math.signum(part.speed));
        Vec3 by = frame.way(part.move), from = frame.at(part.from), to = frame.at(part.to);
        Vec3 a = from.add(by.scale(k)), b = to.add(by.scale(k)), a2 = from.add(by.scale(was)), b2 = to.add(by.scale(was));
        float[] c = part.color, d = part.second == null ? c : part.second;
        out.quad(c, a, 0.3f * alpha, b, 0.3f * alpha, b2, 0, a2, 0);
        out.cone(c, d, a, b, part.width * 2.4, part.width * 2.4, 0.2f * alpha, 0.2f * alpha, 6);
        out.cone(bright(c, 0.6f), bright(d, 0.6f), a, b, part.width * 0.8, part.width * 0.8, 0.95f * alpha, 0.95f * alpha, 4);
        out.spark(bright(c, 0.8f), a, part.width * 2, 0.95f * alpha);
        out.spark(bright(d, 0.8f), b, part.width * 2, 0.95f * alpha);
    }

    private void rays(EffectShapes out, EffectPart part, float lit, float alpha) {
        Vec3 at = place(part, frame, time);
        int count = part.amount(12);
        float turn = turn(part) * 0.4f;
        for (int i = 0; i < count; i++) {
            double high = 1 - 2 * (i + 0.5) / count, flat = Math.sqrt(1 - high * high), angle = i * 2.39996 + turn;
            Vec3 way = frame.around('y', angle).scale(flat).add(frame.up().scale(high));
            double reach = size(part) * lit * (0.62 + 0.38 * Mth.sin(time * 0.11f * (float) part.speed + i * 2.1f));
            float[] c = part.second != null && i % 2 == 1 ? part.second : part.color;
            Vec3 tip = at.add(way.scale(reach));
            out.cone(c, c, at, tip, part.width * 2, 0, HALO * 1.5f * alpha, HALO * 1.5f * alpha, 4);
            out.cone(bright(c, 0.75f), bright(c, 0.2f), at, tip, part.width, 0, SOLID * alpha, SOLID * alpha, 4);
        }
    }

    private Vec3 corner(EffectPart part, double x, double y, double z) {
        return frame.at(new double[] { part.from[0] + part.move[0] * x, part.from[1] + part.move[1] * y, part.from[2] + part.move[2] * z });
    }

    private void frame(EffectShapes out, EffectPart part, float lit, float alpha) {
        int count = part.amount(1);
        for (int i = 0; i < count; i++) {
            double phase = time * 0.045 * part.speed + Math.PI * 2 * i / count, high = Math.sin(phase);
            double was = Math.sin(phase - 0.5 * Math.signum(part.speed));
            float[] c = part.second != null && i % 2 == 1 ? part.second : part.color;
            for (int k = 0; k < 4; k++) {
                double x1 = k == 0 || k == 3 ? -1 : 1, z1 = k < 2 ? -1 : 1, x2 = k < 2 ? 1 : -1, z2 = k == 0 || k == 3 ? -1 : 1;
                Vec3 a = corner(part, x1, high, z1), b = corner(part, x2, high, z2);
                Vec3 end = a.lerp(b, lit);
                out.quad(c, a, 0.28f * alpha, end, 0.28f * alpha, corner(part, x1, was, z1).lerp(corner(part, x2, was, z2), lit), 0,
                        corner(part, x1, was, z1), 0);
                out.line(c, a, end, part.width * 2.4, HALO * alpha);
                out.line(bright(c, 0.5f), a, end, part.width, SOLID * alpha);
                out.spark(bright(c, 0.8f), a, part.width * 2.4, 0.95f * alpha);
            }
        }
    }

    private void zaps(EffectShapes out, EffectPart part, float alpha) {
        for (int bolt = 0; bolt < part.amount(4); bolt++) {
            double clock = time * 0.16 * part.speed + bolt * 0.41;
            int seed = (int) Math.floor(clock) * 131 + bolt * 1009 + (int) (part.move[1] * 57 + part.color[0] * 8111 + part.color[1] * 4021 + part.color[2] * 2017);
            double left = 1 - (clock - Math.floor(clock));
            if (hash(seed) > 0.7f) continue;
            float pick = hash(seed + 1);
            boolean top = pick > 0.75f, side = pick < 0.375f;
            double way = hash(seed + 2) > 0.5f ? 1 : -1, u = hash(seed + 3) * 1.8 - 0.9, v = hash(seed + 4) * 1.8 - 0.9;
            double reach = 0.45 + 0.6 * hash(seed + 5);
            double u2 = Mth.clamp(u + (hash(seed + 6) - 0.5) * 1.6, -1, 1), v2 = Mth.clamp(v + (hash(seed + 7) - 0.5) * 1.6, -1, 1);
            float[] c = part.second != null && bolt % 2 == 1 ? part.second : part.color;
            double width = part.width * (0.45 + 0.75 * left);
            int steps = 8;
            Vec3 last = null;
            for (int i = 0; i <= steps; i++) {
                double k = (double) i / steps, off = reach * Math.sin(Math.PI * k) + 0.02;
                double p = Mth.lerp(k, u, u2), q = Mth.lerp(k, v, v2);
                Vec3 at = top ? corner(part, p, 1, q) : side ? corner(part, way, q, p) : corner(part, p, q, way);
                double rough = i == 0 || i == steps ? 0 : 0.22;
                double[] push = { (hash(seed + i * 17) - 0.5) * rough, (hash(seed + i * 29) - 0.5) * rough, (hash(seed + i * 43) - 0.5) * rough };
                push[top ? 1 : side ? 0 : 2] += (top ? 1 : way) * off;
                at = at.add(frame.way(push));
                if (last != null) {
                    out.line(c, last, at, width * 2.6, HALO * 1.6f * alpha);
                    out.line(bright(c, 0.75f), last, at, width, 0.95f * alpha);
                }
                if (i == 0 || i == steps) out.spark(bright(c, 0.8f), at, width * 3.2, 0.9f * alpha);
                last = at;
            }
        }
    }

    /** A walk over all eight corners of a box and back to the first, along its edges. */
    private static final int[][] WALK = { { -1, -1, -1 }, { 1, -1, -1 }, { 1, 1, -1 }, { 1, 1, 1 }, { 1, -1, 1 }, { -1, -1, 1 },
            { -1, 1, 1 }, { -1, 1, -1 }, { -1, -1, -1 } };

    /** Along the edges of a box, or once around its outline if one of its sides has no length. */
    private static int[][] path(EffectPart part) {
        int flat = part.move[0] <= 0 ? 0 : part.move[1] <= 0 ? 1 : part.move[2] <= 0 ? 2 : -1;
        if (flat < 0) return WALK;
        int first = flat == 0 ? 2 : 0, second = flat == 1 ? 2 : 1;
        int[][] way = new int[5][3];
        for (int i = 0; i < 5; i++) {
            way[i][first] = i == 1 || i == 2 ? 1 : -1;
            way[i][second] = i == 2 || i == 3 ? 1 : -1;
        }
        return way;
    }

    private Vec3 walk(EffectPart part, int[][] path, double[] lengths, double total, double d) {
        d = Mth.positiveModulo(d, total);
        for (int i = 0; i < lengths.length; i++) {
            if (d <= lengths[i]) {
                double k = d / lengths[i];
                int[] a = path[i], b = path[i + 1];
                return corner(part, Mth.lerp(k, a[0], b[0]), Mth.lerp(k, a[1], b[1]), Mth.lerp(k, a[2], b[2]));
            }
            d -= lengths[i];
        }
        return corner(part, -1, -1, -1);
    }

    private void trace(EffectShapes out, EffectPart part, float lit, float alpha) {
        int[][] path = path(part);
        double[] lengths = new double[path.length - 1];
        double total = 0;
        for (int i = 0; i < lengths.length; i++) {
            int[] a = path[i], b = path[i + 1];
            lengths[i] = Math.max(1.0E-3, 2 * (a[0] != b[0] ? part.move[0] : a[1] != b[1] ? part.move[1] : part.move[2]));
            total += lengths[i];
        }
        int count = part.amount(4);
        double trail = part.stretch > 0 ? part.stretch : 1.6;
        int steps = Mth.clamp((int) (trail * 4), 7, 48);
        for (int i = 0; i < count; i++) {
            double head = total * i / count + time * 0.09 * part.speed;
            float[] c = part.second != null && i % 2 == 1 ? part.second : part.color;
            Vec3 last = walk(part, path, lengths, total, head);
            for (int s = 1; s <= steps; s++) {
                Vec3 next = walk(part, path, lengths, total, head - Math.signum(part.speed) * trail * lit * s / steps);
                double thick = part.width * (steps - s + 1) / steps, thin = part.width * (steps - s) / steps;
                out.cone(c, c, last, next, thick * 2.4, thin * 2.4, HALO * alpha, HALO * alpha, 4);
                out.cone(bright(c, 0.5f), bright(c, 0.5f), last, next, thick, thin, SOLID * alpha, SOLID * alpha, 4);
                last = next;
            }
            out.spark(bright(c, 0.85f), walk(part, path, lengths, total, head), part.width * 2.4, 0.95f * alpha);
        }
    }

    /** Middle of the bottom of a rocket right now. */
    static Vec3 rocketBase(EffectPart part, Frame frame, State state, float time) {
        RocketFlight flight = state.flight;
        float height = flight.height(), shake = flight.thrust() * (height < 40 ? 0.018f : 0);
        return frame.at(part.from).add(frame.up().scale(height))
                .add(frame.left().scale(shake * Mth.sin(time * 9.1f))).add(frame.front().scale(shake * Mth.sin(time * 7.3f + 1)));
    }

    private void exhaust(EffectShapes out, EffectPart part) {
        RocketFlight flight = state.flight;
        float thrust = flight.thrust(), height = flight.height();
        if (!flight.visible() || thrust <= 0) return;
        EffectPart.Look look = part.lookFor(flight.cargo);
        float[] flame = look.flame(), hot = bright(flame, 0.85f), warm = bright(flame, 0.35f);
        Vec3 base = rocketBase(part, frame, state, time), down = frame.up().scale(-1);
        float roll = flight.roll();
        Vec3 side = frame.left().scale(Math.cos(roll)).add(frame.front().scale(Math.sin(roll)));
        double free = height + 0.35, far = Math.min(1, height / 45.0);
        for (double[] engine : RocketShape.engines(look, part.radius)) {
            Vec3 nozzle = base.add(side.scale(engine[0])).add(frame.up().scale(0.25));
            double size = engine[2] * (0.75 + 0.25 * thrust) * (1 + 0.8 * far);
            double flicker = 0.9 + 0.1 * Mth.sin(time * 4.7f + (float) engine[0]) + 0.05 * Mth.sin(time * 11.3f);
            double length = Math.min(free, size * 11 * thrust * flicker);
            Vec3 middle = nozzle.add(down.scale(length * 0.3)), end = nozzle.add(down.scale(length));
            boolean blocked = length >= free - 0.01;
            double fan = blocked ? 1.5 : 0.12;
            out.cone(flame, flame, nozzle, middle, size * 1.5, size * 2.1, 0.22f * thrust, 0.2f * thrust, 12);
            out.cone(flame, flame, middle, end, size * 2.1, size * (blocked ? 2.4 : 0.6), 0.2f * thrust, 0.08f * thrust, 12);
            out.cone(warm, flame, nozzle, middle, size * 0.95, size * 1.25, SOLID * thrust, 0.7f * thrust, 12);
            out.cone(flame, flame, middle, end, size * 1.25, size * fan, 0.7f * thrust, 0.5f * thrust, 12);
            Vec3 tip = nozzle.add(down.scale(length * 0.62));
            out.cone(hot, hot, nozzle, tip, size * 0.62, blocked ? size * 0.7 : 0.02, 0.98f * thrust, 0.9f * thrust, 10);
            for (int i = 1; i <= 3; i++) {
                double d = size * (0.9 + i * 1.55);
                if (d < length * 0.8) out.spark(hot, nozzle.add(down.scale(d)), size * (0.62 - i * 0.1), 0.95f * thrust);
            }
        }
        out.ball(flame, base, part.radius * 2.2, 0.16f * thrust);
        if (height < 9) {
            float near = 1 - height / 9;
            Vec3 floor = frame.at(part.from).add(frame.up().scale(0.12));
            for (int i = 0; i < 14; i++) {
                double angle = Math.PI * 2 * i / 14 + 0.3 * hash(i * 31 + (int) (time * 0.4f)), wave = 0.7 + 0.3 * Mth.sin(time * 1.9f + i * 2.4f);
                double reach = part.radius * (1.4 + 1.6 * wave) * thrust * near;
                Vec3 way = frame.around('y', angle);
                Vec3 a = floor.add(way.scale(part.radius * 0.35)), b = floor.add(way.scale(part.radius * 0.35 + reach * 0.55)).add(frame.up().scale(0.18 * wave));
                Vec3 c = floor.add(way.scale(part.radius * 0.35 + reach)).add(frame.up().scale(0.75 * wave));
                out.cone(hot, warm, a, b, 0.26, 0.34, 0.95f * thrust * near, SOLID * thrust, 6);
                out.cone(warm, flame, b, c, 0.34, 0.02, SOLID * thrust, 0.55f, 6);
            }
        }
        if (height > 70) {
            double star = 0.35 + (height - 70) * 0.011;
            out.spark(hot, base, star * (1 + 0.2 * Mth.sin(time * 1.3f)), 0.95f);
            out.ball(flame, base, star * 1.6, 0.3f);
        }
    }

    private void flash(EffectShapes out, EffectPart part) {
        if (state.flash >= FLASH) return;
        float t = state.flash / FLASH;
        float alpha = (1 - t) * (1 - t) * (float) part.alpha;
        double radius = part.radius * (0.15 + 0.85 * Math.sqrt(t));
        Vec3 at = frame.at(part.from);
        out.ball(bright(part.color, 0.7f), at, radius * 0.6, 0.5f * alpha);
        out.ball(part.color, at, radius, 0.35f * alpha);
        out.ring(part.color, at, frame.up(), radius * 1.15, 0.05, 0.9f * alpha, 0);
    }

    private static Vec3 across(Vec3 way) {
        return way.cross(Math.abs(way.y) > 0.99 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize();
    }

    /** The same number for the same seed, spread evenly over 0 to 1. */
    static float hash(int seed) {
        int h = seed * 0x9E3779B1;
        h = (h ^ h >>> 15) * 0x85EBCA6B;
        h = (h ^ h >>> 13) * 0xC2B2AE35;
        return ((h ^ h >>> 16) & 0xFFFFFF) / (float) 0x1000000;
    }

    /** The same colour, part of the way to white. */
    private static float[] bright(float[] c, float white) {
        return new float[] { c[0] + (1 - c[0]) * white, c[1] + (1 - c[1]) * white, c[2] + (1 - c[2]) * white };
    }

    private static float[] mix(float[] a, float[] b, float k) {
        return new float[] { Mth.lerp(k, a[0], b[0]), Mth.lerp(k, a[1], b[1]), Mth.lerp(k, a[2], b[2]) };
    }
}
