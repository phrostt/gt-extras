package com.gtextras.gt.fx;

/** One shape of a machine's effects. The setters return the part, so a script can chain them. */
public final class EffectPart {

    enum Kind { BEAM, ORB, RING, ITEM, FLASH, HELIX, HOOPS, ARC, MOTES, RISE, SIGIL, CUBE, GEM, RIPPLE, SWEEP, RAYS, RUNES, FRAME, ZAPS, TRACE, ROCKET, PLANT, VINE, STEAM,
        BLOCKS, COILS, PULSE, TUNNEL, WAVE, FIELD, SWARM, JET, EXPOSE, BURST, ABSORB, HOLE, CORONA, GLOBE, DIGITS, CLOUD, MIST, BITS, BEES, DRONE,
        HAMMER, SLAB, DEBRIS, DRUM, WAFERS, FALL, LIQUID, FLOCS, SPARKS, DISK, BUILD, GAS, LOGS, ANSWER, HOLO, CHERENKOV, VOIDPIT, BRAIN, ROTOR,
        CAPSULE, COLLIDE, LAUNCH, PISTON }

    /** How a rocket is painted while the recipe or one of its items matches. */
    record Look(String match, float[] band, float[] flame, boolean boosters) {}

    final Kind kind;
    final double[] from;
    final double[] to;
    double radius;
    float[] color;

    double width;
    double speed = 1;
    double tilt = 0;
    double alpha = 1;
    double delay = -1;
    double taper = -1;
    double turns;
    double orbit;
    double stretch;
    int count = -1;
    int points = 6;
    char axis = 'y';
    float[] second;
    double[] move;
    String text = "";
    /** The way a pressing block moves. */
    double[] push;
    /** The points a pulse or a tunnel runs through. */
    double[][] path;
    /** Which blocks of the machine this belongs to, where a glow along them starts and which way it runs. */
    String block;
    double[] start;
    double[] towards;
    /** Repeats the shape on every block with this name. */
    String on;
    /** Blocks that tumble down instead of plain rubble. */
    String[] stones;
    double spread;
    double clear = 0.42;
    double denseTo;
    double denseHalf;
    double phase;
    double period;
    double yaw;
    String mode = "";
    boolean round;
    boolean surface;
    boolean decay;
    boolean smoke;
    /** Takes turns with others: which one this is, of how many, and ticks for each. */
    int turnIndex, turnCount;
    /** Shown once in a while: from this tick, for this long, out of this many. */
    double[] beat;
    boolean grow;
    boolean rungs;
    boolean alt;
    boolean dark;
    boolean always;
    String highlight;
    String sound;
    String landingSound;
    final java.util.List<Look> looks = new java.util.ArrayList<>();

    EffectPart(Kind kind, double[] from, double[] to, int color, double radius, double width) {
        this.kind = kind;
        this.from = from;
        this.to = to;
        this.radius = radius;
        this.width = width;
        this.color = rgb(color);
    }

    private static float[] rgb(int color) {
        return new float[] { (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f };
    }

    int amount(int normal) {
        return count < 0 ? normal : count;
    }

    /** Thickness of a beam or a ring, in blocks from its middle to its edge. */
    public EffectPart width(double width) {
        this.width = Math.max(0.005, width);
        return this;
    }

    /** How fast it pulses or turns. 1 is normal, a negative value turns a ring the other way. */
    public EffectPart speed(double speed) {
        this.speed = speed;
        return this;
    }

    /** Leans a ring over, in degrees. A leaning ring tumbles around the machine's vertical axis. */
    public EffectPart tilt(double degrees) {
        this.tilt = degrees;
        return this;
    }

    /** 0 to 1. */
    public EffectPart opacity(double alpha) {
        this.alpha = Math.max(0, Math.min(1, alpha));
        return this;
    }

    /** When it appears while the machine starts up, 0 to 1. Beams light up one after another by default. */
    public EffectPart delay(double delay) {
        this.delay = Math.max(0, Math.min(1, delay));
        return this;
    }

    /** A second colour. Shapes with two ends run from one to the other, the rest fade between them. */
    public EffectPart to(int color) {
        this.second = rgb(color);
        return this;
    }

    /** How many: strands, hoops, bolts, sparks, rays, nested cubes or ripples. */
    public EffectPart count(int count) {
        this.count = Math.max(1, Math.min(64, count));
        return this;
    }

    /** Points of a sigil's star, or how many letters fit next to each other on a screen of code. 3 to 64. */
    public EffectPart points(int points) {
        this.points = Math.max(3, Math.min(64, points));
        return this;
    }

    /** What a round shape turns around: 'x' along the strings, 'y' up, 'z' along the aisles. */
    public EffectPart axis(String axis) {
        this.axis = axis == null || axis.isEmpty() ? 'y' : Character.toLowerCase(axis.charAt(0));
        return this;
    }

    /** Radius at the far end of a helix or of hoops. */
    public EffectPart taper(double radius) {
        this.taper = Math.max(0, radius);
        return this;
    }

    /** Full turns of a helix from end to end. */
    public EffectPart turns(double turns) {
        this.turns = turns;
        return this;
    }

    /** Joins the strands of a helix like the steps of a ladder. */
    public EffectPart rungs() {
        this.rungs = true;
        return this;
    }

    /** Moves the shape in a circle this wide around its position. */
    public EffectPart orbit(double radius) {
        this.orbit = radius;
        return this;
    }

    /** Length of the trail behind each spark, in blocks. */
    public EffectPart stretch(double blocks) {
        this.stretch = Math.max(0, blocks);
        return this;
    }

    /** Starts small and reaches its full size as the recipe finishes. */
    public EffectPart grow() {
        this.grow = true;
        return this;
    }

    /** Draws runes in the enchanting table's alphabet. */
    public EffectPart alt() {
        this.alt = true;
        return this;
    }

    /** Black in the middle, with the colour only around the edge. */
    public EffectPart dark() {
        this.dark = true;
        return this;
    }

    /** Shown whenever the multiblock is formed, not only while it works. */
    public EffectPart always() {
        this.always = true;
        return this;
    }

    /**
     * Paints a rocket for recipes whose id, or the id of one of their item inputs, contains {@code match}.
     *
     * @param band     colour of its stripes and fins
     * @param flame    colour of its exhaust
     * @param boosters whether it has a booster on each side
     */
    public EffectPart look(String match, int band, int flame, boolean boosters) {
        if (match != null && !match.isEmpty()) looks.add(new Look(match, rgb(band), rgb(flame), boosters));
        return this;
    }

    /** A sound for every blow of a striking piston. The machine then keeps its usual working sound to itself. */
    public EffectPart sound(String hit) {
        this.sound = hit;
        return this;
    }

    /** Whether it makes its own noise, in time with its movement. */
    boolean strikes() {
        return kind == Kind.PISTON && sound != null && !sound.isEmpty();
    }

    /** Sounds of a rocket taking off and of it coming back. Either can be left empty. */
    public EffectPart sound(String launch, String landing) {
        this.sound = launch;
        this.landingSound = landing;
        return this;
    }

    Look lookFor(String cargo) {
        for (Look look : looks) if (cargo.contains(look.match())) return look;
        return new Look("", color, second == null ? color : second, false);
    }

    /** Turns a shape around, in degrees. For a piston it is the side the light comes from. */
    public EffectPart yaw(double degrees) {
        this.yaw = degrees;
        return this;
    }

    /** Starts a repeating shape part of the way in, 0 to 1. */
    public EffectPart phase(double phase) {
        this.phase = phase;
        return this;
    }

    /** Another way of moving: 'flow' for blocks, 'press' for a slab, 'strike' for a piston, 'melt' for an item. */
    public EffectPart mode(String mode) {
        this.mode = mode == null ? "" : mode;
        return this;
    }

    /** Makes a body of liquid round instead of square. */
    public EffectPart round() {
        this.round = true;
        return this;
    }

    /** Makes the inner part of a black hole's disk solid, out to this radius and this many blocks high, to cover the blocks it runs around. */
    public EffectPart dense(double radius, double height) {
        this.denseTo = Math.max(0, radius);
        this.denseHalf = Math.max(0, height) / 2;
        return this;
    }

    /** How solid a liquid looks, 0 to 1. */
    public EffectPart clear(double opacity) {
        this.clear = Math.max(0, Math.min(1, opacity));
        return this;
    }

    /** The way a glow runs over the blocks. A longer way makes shorter waves. */
    public EffectPart towards(double x, double y, double z) {
        this.towards = new double[] { x, y, z };
        return this;
    }

    /** The block a glow starts from. It then follows the blocks that touch. */
    public EffectPart from(double x, double y, double z) {
        this.start = new double[] { x, y, z };
        return this;
    }

    /** Takes turns with other shapes: number {@code index} of {@code count}, each for this many ticks. */
    public EffectPart turn(int index, int count, double ticks) {
        this.turnIndex = index;
        this.turnCount = Math.max(1, count);
        this.period = Math.max(1, ticks);
        return this;
    }

    /** Repeats the shape on every block of the machine with this name. Its position is then counted from that block. */
    public EffectPart on(String block) {
        this.on = block;
        return this;
    }

    /** A wave that is strongest in its middle. */
    public EffectPart decay() {
        this.decay = true;
        return this;
    }

    public EffectPart size(double size) {
        this.radius = size;
        return this;
    }

    /** Keeps sparks on the sides of their box. */
    public EffectPart surface() {
        this.surface = true;
        return this;
    }

    /** Smoke of this colour instead of steam. */
    public EffectPart smoke(int color) {
        this.smoke = true;
        this.color = rgb(color);
        return this;
    }

    public EffectPart spread(double spread) {
        this.spread = spread;
        return this;
    }

    /** Shown from tick {@code start}, for {@code length} ticks, out of every {@code every}. */
    public EffectPart beat(double start, double length, double every) {
        this.beat = new double[] { start, Math.max(1, length), Math.max(1, every) };
        return this;
    }

    /** Lets rubble be made of these blocks. */
    public EffectPart as(String... blocks) {
        this.stones = blocks;
        return this;
    }

    /** Ticks for one round of a repeating shape. */
    public EffectPart period(double ticks) {
        this.period = Math.max(1, ticks);
        return this;
    }

    /** Stands out, and the other beams dim, while the id of the running recipe contains this text. */
    public EffectPart highlight(String recipe) {
        this.highlight = recipe == null || recipe.isEmpty() ? null : recipe;
        return this;
    }
}
