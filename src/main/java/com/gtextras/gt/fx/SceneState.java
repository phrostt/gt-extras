package com.gtextras.gt.fx;

/** What the shapes of a machine need to know about its recipe for one frame. */
record SceneState(double time, double spool, double power, double shown) {

    double lit(EffectPart part) {
        if (part.always) return 1;
        return Vecs.cl((spool - (part.delay >= 0 ? part.delay * .8 : 0)) / .2, 0, 1);
    }

    /** 0 while it is another shape's turn. */
    double turn(EffectPart part) {
        if (part.turnCount == 0) return 1;
        double c = time / (part.period == 0 ? 30 : part.period), f = c - Math.floor(c);
        return Math.floorMod((long) Math.floor(c), part.turnCount) == part.turnIndex ? Math.min(1, Math.min(f, 1 - f) * 8) : 0;
    }

    /** How far into its moment a part is, or -1 outside of it. */
    double beat(EffectPart part) {
        double k = (Vecs.pm(time, part.beat[2]) - part.beat[0]) / part.beat[1];
        return k < 0 || k > 1 ? -1 : k;
    }

    /** How strong a part is right now because of its turn and its beat. */
    double moment(EffectPart part) {
        double a = part.kind == EffectPart.Kind.EXPOSE || part.kind == EffectPart.Kind.MIST ? 1 : turn(part);
        if (part.beat != null && part.kind != EffectPart.Kind.PULSE) {
            double k = beat(part);
            a *= k < 0 ? 0 : Math.sin(Math.PI * Math.sqrt(k));
        }
        return a;
    }
}
