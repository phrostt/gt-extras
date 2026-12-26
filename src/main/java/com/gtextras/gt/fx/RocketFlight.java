package com.gtextras.gt.fx;

import net.minecraft.util.Mth;

/** Where a rocket is on its trip: on the pad, taking off, away, or coming back down. Times are in ticks. */
final class RocketFlight {

    enum Phase { NONE, PAD, LAUNCH, AWAY, LAND }

    static final float IGNITION = 70, ASCENT = 190, LAUNCH = IGNITION + ASCENT, LAND = 180, REST = 70;
    static final float CEILING = 320;
    private static final float RISE = 0.0085f, FALL = 0.0098f;

    Phase phase = Phase.NONE;
    float clock;
    /** What is flying, so a new recipe does not repaint a rocket that is still in the air. */
    String cargo = "";
    /** Set for one update when it leaves or starts to land. */
    boolean launched, landing;

    /**
     * @param first    true the first time this machine is seen, which may be in the middle of a trip
     * @param elapsed  ticks into the recipe
     * @param duration ticks the recipe takes
     */
    void update(float step, boolean first, boolean working, float elapsed, float duration, String recipe) {
        launched = false;
        landing = false;
        if (first && working) {
            cargo = recipe;
            if (elapsed >= LAUNCH) go(Phase.AWAY, 0);
            else go(Phase.LAUNCH, elapsed);
            return;
        }
        clock += step;
        switch (phase) {
            case NONE, PAD -> {
                if (!working || phase == Phase.PAD && clock < REST) return;
                cargo = recipe;
                go(Phase.LAUNCH, 0);
                launched = true;
            }
            case LAUNCH -> {
                if (clock >= LAUNCH) go(Phase.AWAY, 0);
            }
            case AWAY -> {
                boolean stopped = !working && elapsed <= 0;
                boolean due = working && duration - elapsed <= LAND;
                if (!stopped && !due) return;
                go(Phase.LAND, 0);
                landing = true;
            }
            case LAND -> {
                if (clock >= LAND) go(Phase.PAD, 0);
            }
        }
    }

    private void go(Phase next, float at) {
        phase = next;
        clock = at;
    }

    boolean visible() {
        return phase != Phase.NONE && phase != Phase.AWAY;
    }

    /** Blocks above the pad. */
    float height() {
        float t = phase == Phase.LAUNCH ? clock - IGNITION : phase == Phase.LAND ? LAND - clock : 0;
        return t <= 0 ? 0 : (phase == Phase.LAND ? FALL : RISE) * t * t;
    }

    /** How hard the engines burn, 0 to 1. */
    float thrust() {
        if (phase == Phase.LAUNCH) return Mth.clamp((clock - IGNITION * 0.45f) / (IGNITION * 0.4f), 0, 1);
        if (phase == Phase.LAND) return Mth.clamp((LAND - clock) / 6, 0, 1);
        return 0;
    }

    /** Steam from the tanks while it stands there. */
    boolean venting() {
        return phase == Phase.LAUNCH && clock < IGNITION || phase == Phase.PAD && clock < REST;
    }

    /** Slow roll on the way up, in radians. */
    float roll() {
        return phase == Phase.LAUNCH ? 0.00009f * Mth.square(Math.max(0, clock - IGNITION - 30)) : 0;
    }

    /** How much of it has appeared the first time, 0 to 1. */
    float grown() {
        return phase == Phase.LAUNCH && clock < 14 ? Mth.clamp(0.02f + clock / 14, 0, 1) : 1;
    }
}
