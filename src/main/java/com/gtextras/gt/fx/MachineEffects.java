package com.gtextras.gt.fx;

import com.gtextras.GTExtras;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The effects drawn over one kind of multiblock. Scripts reach this class as {@code MachineEffects}.
 * Positions are those of the multiblock's own pattern: character, string and aisle, all counted from 0.
 */
public final class MachineEffects {

    private static final Map<ResourceLocation, MachineEffects> ALL = new ConcurrentHashMap<>();

    private final ResourceLocation machine;
    private final double[] controller;
    private final List<EffectPart> parts = new CopyOnWriteArrayList<>();
    private double[] low;
    private double[] high;

    private MachineEffects(ResourceLocation machine, double[] controller) {
        this.machine = machine;
        this.controller = controller;
        this.low = controller.clone();
        this.high = controller.clone();
    }

    /**
     * Starts the effects of a multiblock. Calling it again for the same machine replaces them.
     *
     * @param x character of the controller in its string
     * @param y string of the controller in its aisle
     * @param z aisle of the controller
     */
    public static MachineEffects create(String machine, double x, double y, double z) {
        ResourceLocation id = ResourceLocation.tryParse(machine);
        if (id == null) throw new IllegalArgumentException("Not a machine id: " + machine);
        MachineEffects effects = new MachineEffects(id, new double[] { x, y, z });
        ALL.put(id, effects);
        GTExtras.LOGGER.debug("[{}] effects for {}", GTExtras.MOD_ID, id);
        return effects;
    }

    public static void remove(String machine) {
        ResourceLocation id = ResourceLocation.tryParse(machine);
        if (id != null) ALL.remove(id);
    }

    public static MachineEffects get(ResourceLocation machine) {
        return ALL.get(machine);
    }

    public static boolean isEmpty() {
        return ALL.isEmpty();
    }

    public static Collection<ResourceLocation> machines() {
        return ALL.keySet();
    }

    public EffectPart beam(double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        return add(new EffectPart(EffectPart.Kind.BEAM, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, 0, 0.08), 0.5);
    }

    public EffectPart orb(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.ORB, new double[] { x, y, z }, null, color, radius, 0.1), radius * 1.4);
    }

    public EffectPart ring(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.RING, new double[] { x, y, z }, null, color, radius, 0.08), radius + 0.5);
    }

    /** The item being made, floating and turning. It grows with the recipe's progress. */
    public EffectPart item(double x, double y, double z, double size) {
        return add(new EffectPart(EffectPart.Kind.ITEM, new double[] { x, y, z }, null, 0xFFFFFF, size, 0), size);
    }

    /** Strands that wind around the line from the first point to the second. */
    public EffectPart helix(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.HELIX, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0.05), radius + 0.5);
    }

    /** Rings that travel from the first point to the second. */
    public EffectPart hoops(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.HOOPS, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0.05), radius + 0.5);
    }

    /** Lightning that jumps between two points. */
    public EffectPart arc(double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        return add(new EffectPart(EffectPart.Kind.ARC, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, 0, 0.035), 1);
    }

    /** Sparks that circle a point, each on its own path. */
    public EffectPart motes(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.MOTES, new double[] { x, y, z }, null, color, radius, 0.06), radius + 0.5);
    }

    /** Sparks that drift up inside a round column. A negative height makes them fall. */
    public EffectPart rise(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.RISE, new double[] { x, y, z }, new double[] { x, y + height, z },
                color, radius, 0.07), radius + 0.5);
    }

    /** A turning magic circle with a star in it. */
    public EffectPart sigil(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.SIGIL, new double[] { x, y, z }, null, color, radius, 0.035), radius + 0.5);
    }

    /** The edges of a tumbling cube. */
    public EffectPart cube(double x, double y, double z, double size, int color) {
        return add(new EffectPart(EffectPart.Kind.CUBE, new double[] { x, y, z }, null, color, size, 0.035), size);
    }

    /** A cut crystal that floats and turns. */
    public EffectPart gem(double x, double y, double z, double size, int color) {
        return add(new EffectPart(EffectPart.Kind.GEM, new double[] { x, y, z }, null, color, size, 0.03), size);
    }

    /** Rings that spread outwards over and over. */
    public EffectPart ripple(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.RIPPLE, new double[] { x, y, z }, null, color, radius, 0.05), radius + 0.5);
    }

    /** A bar of light between two points that sweeps back and forth by the last three numbers. */
    public EffectPart sweep(double x1, double y1, double z1, double x2, double y2, double z2,
                            double dx, double dy, double dz, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.SWEEP, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, 0, 0.05);
        part.move = new double[] { dx, dy, dz };
        return add(part, 0.5 + Math.max(Math.abs(dx), Math.max(Math.abs(dy), Math.abs(dz))));
    }

    /** Spikes of light around a point. */
    public EffectPart rays(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.RAYS, new double[] { x, y, z }, null, color, radius, 0.1), radius + 0.5);
    }

    /** A square frame around a box-shaped machine, {@code wide} by {@code deep}, that slides up and down over {@code height}. */
    public EffectPart frame(double x, double y, double z, double wide, double deep, double height, int color) {
        return box(EffectPart.Kind.FRAME, x, y + height / 2, z, wide, height, deep, color, 0.05);
    }

    /** Lightning that jumps off the faces of a box and strikes back into it. */
    public EffectPart zaps(double x, double y, double z, double wide, double height, double deep, int color) {
        return box(EffectPart.Kind.ZAPS, x, y, z, wide, height, deep, color, 0.045);
    }

    /** Lights that run along the edges of a box, or around the outline of a flat one with a side of 0. */
    public EffectPart trace(double x, double y, double z, double wide, double height, double deep, int color) {
        return box(EffectPart.Kind.TRACE, x, y, z, wide, height, deep, color, 0.05);
    }

    private EffectPart box(EffectPart.Kind kind, double x, double y, double z, double wide, double height, double deep,
                           int color, double width) {
        EffectPart part = new EffectPart(kind, new double[] { x, y, z }, null, color, 0, width);
        part.move = new double[] { wide / 2, height / 2, deep / 2 };
        return add(part, Math.max(wide, Math.max(height, deep)) / 2 + 1);
    }

    /** Letters standing in a turning circle. */
    public EffectPart runes(double x, double y, double z, double radius, String text, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.RUNES, new double[] { x, y, z }, null, color, radius, 0.5);
        part.text = text == null ? "" : text;
        return add(part, radius + 1);
    }

    /**
     * A rocket that lifts off when a recipe starts, stays away while it runs, and is back on the pad when it ends.
     *
     * @param y      the surface it stands on
     * @param radius of its body
     * @param tall   its height
     * @param band   colour of its stripes and fins, see {@link EffectPart#look}
     */
    public EffectPart rocket(double x, double y, double z, double radius, double tall, int band) {
        EffectPart part = new EffectPart(EffectPart.Kind.ROCKET, new double[] { x, y, z },
                new double[] { x, y + RocketFlight.CEILING, z }, band, radius, tall);
        part.second = new float[] { 1, 0.62f, 0.2f };
        return add(part, radius * 3);
    }

    /**
     * A small plant that grows with the recipe and is picked when it finishes. It is whatever the recipe grows: crops
     * go through their own stages, saplings become little trees, and anything that is not a plant grows a fern.
     *
     * @param y      the ground it stands on
     * @param height how tall it gets, in blocks
     * @param color  colour of the seeds that fly off when it is picked
     */
    public EffectPart plant(double x, double y, double z, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.PLANT, new double[] { x, y, z }, null, color, height, 0.05), height * 1.2);
    }

    /** Vines made of small copies of a block that climb around the line from the first point to the second. */
    public EffectPart vine(double x1, double y1, double z1, double x2, double y2, double z2, double radius, String block) {
        EffectPart part = new EffectPart(EffectPart.Kind.VINE, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                0x5CE06A, radius, 0.05);
        part.text = block == null ? "" : block;
        return add(part, radius + 0.5);
    }

    /** Steam that drifts up out of a round opening. It is made of the game's own smoke, and count is how many puffs a second. */
    public EffectPart steam(double x, double y, double z, double radius, double speed) {
        return add(new EffectPart(EffectPart.Kind.STEAM, new double[] { x, y, z }, null, 0xE0E8F0, radius, 0.1), radius).speed(speed);
    }

    /** A burst when a recipe finishes. */
    public EffectPart flash(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.FLASH, new double[] { x, y, z }, null, color, radius, 0), radius);
    }

    /** Light over the blocks of the machine with this name, wherever they are open to the air. */
    public EffectPart blocks(String block, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.BLOCKS, controller, null, color, 0, 0);
        part.block = block;
        return add(part, 0.5);
    }

    /** Heat coming off the machine's coils, coloured by how hot those coils get. */
    public EffectPart coils() {
        EffectPart part = new EffectPart(EffectPart.Kind.COILS, controller, null, 0xFF8A3C, 0, 0);
        part.block = "@coil";
        return add(part, 0.5);
    }

    /** Pulses of light that run along a line through these points. */
    public EffectPart pulse(int color, double... path) {
        return path(EffectPart.Kind.PULSE, 0, color, 0.05, path);
    }

    /** A tube of light along a line through these points. */
    public EffectPart tunnel(double radius, int color, double... path) {
        return path(EffectPart.Kind.TUNNEL, radius, color, 0, path);
    }

    /**
     * Two beams that race around a flat ring in opposite directions, and a shower of tracks at each of these points
     * on the ring when they meet there. {@code taper} adds a smaller ring in the middle and {@code spread} is how far the tracks fly.
     * The points have to be a quarter of the ring apart, starting from an axis.
     */
    public EffectPart collide(double x, double y, double z, double radius, int color, double... points) {
        if (points.length % 3 != 0) throw new IllegalArgumentException("Needs three numbers for each point");
        double[][] at = new double[points.length / 3][];
        for (int i = 0; i < at.length; i++) at[i] = new double[] { points[i * 3], points[i * 3 + 1], points[i * 3 + 2] };
        EffectPart part = new EffectPart(EffectPart.Kind.COLLIDE, new double[] { x, y, z }, null, color, radius, 0.13);
        part.path = at;
        return add(part, radius + 1);
    }

    private EffectPart path(EffectPart.Kind kind, double radius, int color, double width, double[] path) {
        if (path.length < 6 || path.length % 3 != 0) throw new IllegalArgumentException("Needs at least two points of three numbers each");
        double[][] points = new double[path.length / 3][];
        for (int i = 0; i < points.length; i++) points[i] = new double[] { path[i * 3], path[i * 3 + 1], path[i * 3 + 2] };
        EffectPart part = new EffectPart(kind, points[0], null, color, radius, width);
        part.path = points;
        return add(part, radius + 0.5);
    }

    /** A wave that runs from the first point to the second. {@code radius} is how high it swings. */
    public EffectPart wave(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.WAVE, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0.035), Math.abs(radius) + 0.5);
    }

    /** Field lines that bulge out between two points. */
    public EffectPart field(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.FIELD, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0.03), Math.abs(radius) + 0.5);
    }

    /** A swarm of specks that flies from the first point and gathers around the second. */
    public EffectPart swarm(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.SWARM, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0.05), Math.abs(radius) + 0.5);
    }

    /** A jet out of a nozzle at the first point. */
    public EffectPart jet(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.JET, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0), Math.abs(radius) + 0.5);
    }

    /** A cone of light from a lens at the first point onto a spot at the second. */
    public EffectPart expose(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.EXPOSE, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0), Math.abs(radius) + 0.5);
    }

    /** A coil gun that charges up and fires from the first point to the second. */
    public EffectPart launch(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.LAUNCH, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 },
                color, radius, 0), Math.abs(radius) + 0.5);
    }

    /** Streaks that shoot out of a point. */
    public EffectPart burst(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.BURST, new double[] { x, y, z }, null, color, radius, 0.05), radius + 0.5);
    }

    /** Specks that are drawn into a point. */
    public EffectPart absorb(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.ABSORB, new double[] { x, y, z }, null, color, radius, 0.06), radius + 1);
    }

    /** A black hole that shrinks as the recipe goes on. */
    public EffectPart hole(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.HOLE, new double[] { x, y, z }, null, color, radius, 0.04), radius * 2 + 0.5);
    }

    /** A flickering halo around a round body. */
    public EffectPart corona(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.CORONA, new double[] { x, y, z }, null, color, radius, 0), radius * 1.6);
    }

    /** A floating ball of water. */
    public EffectPart globe(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.GLOBE, new double[] { x, y, z }, null, color, radius, 0), radius + 0.5);
    }

    /** Ones and zeros that are drawn into a point. */
    public EffectPart digits(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.DIGITS, new double[] { x, y, z }, null, color, radius, 1), radius + 0.5);
    }

    /** A globe of light with a route drawn over it. */
    public EffectPart holo(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.HOLO, new double[] { x, y, z }, null, color, radius, 0), radius * 1.5);
    }

    /** A pit without a floor. */
    public EffectPart voidpit(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.VOIDPIT, new double[] { x, y, z }, null, color, radius, 0), radius + 0.5);
    }

    /** A brain. */
    public EffectPart brain(double x, double y, double z, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.BRAIN, new double[] { x, y, z }, null, color, radius, 0), radius * 1.4);
    }

    /** Clouds that are pulled down and around into an opening. */
    public EffectPart cloud(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.CLOUD, new double[] { x, y, z }, null, color, radius, height), radius + height);
    }

    /** Mist that rises off something. */
    public EffectPart mist(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.MIST, new double[] { x, y, z }, null, color, radius, height), radius * 1.5 + height);
    }

    /**
     * A disk of hot matter around a black hole, from the first radius to the second. The far side of it is bent over the hole.
     * {@code stretch} is the size of the hole itself, {@code spread} how far its middle is above the disk. With the mode 'out' it
     * is a white hole: a ball of light that matter streams away from.
     */
    public EffectPart disk(double x, double y, double z, double radius, double outer, int color) {
        return add(new EffectPart(EffectPart.Kind.DISK, new double[] { x, y, z }, null, color, radius, outer), outer * 1.1 + 1);
    }

    /** Gas that is squeezed together and let go again. */
    public EffectPart gas(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.GAS, new double[] { x, y, z }, null, color, radius, height / 2), radius + height / 2);
    }

    /** A turning rotor with blades. */
    public EffectPart rotor(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.ROTOR, new double[] { x, y, z }, null, color, radius, height), radius + height);
    }

    /** A capsule that is cut open and unloaded. */
    public EffectPart capsule(double x, double y, double z, double radius, double height, int color) {
        return add(new EffectPart(EffectPart.Kind.CAPSULE, new double[] { x, y, z }, null, color, radius, height), radius * 2 + height);
    }

    /** A drone that takes off, flies away and comes back with a load. {@code yaw} is the way it leaves, in degrees. */
    public EffectPart drone(double x, double y, double z, double radius, double yaw, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.DRONE, new double[] { x, y, z }, null, color, radius, 7);
        part.yaw = yaw;
        return add(part, 16);
    }

    /** A hammer that strikes this point. {@code yaw} is where its handle is, in degrees. */
    public EffectPart hammer(double x, double y, double z, double radius, double yaw, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.HAMMER, new double[] { x, y, z }, null, color, radius, 0);
        part.yaw = yaw;
        return add(part, radius * 2);
    }

    /** A body of liquid with bubbles in it. {@code count} is how many bubbles. */
    public EffectPart liquid(double x, double y, double z, double wide, double height, double deep, int color) {
        return box(EffectPart.Kind.LIQUID, x, y, z, wide, height, deep, color, 0.09);
    }

    /** Small bursts of sparks inside a box. */
    public EffectPart sparks(double x, double y, double z, double wide, double height, double deep, int color) {
        return box(EffectPart.Kind.SPARKS, x, y, z, wide, height, deep, color, 0.03);
    }

    /** Flakes that sink and stick together. */
    public EffectPart flocs(double x, double y, double z, double wide, double height, double deep, int color) {
        return box(EffectPart.Kind.FLOCS, x, y, z, wide, height, deep, color, 0.12);
    }

    /** Bees that fly around inside a box. {@code taper} keeps them out of its middle. */
    public EffectPart bees(double x, double y, double z, double wide, double height, double deep) {
        return box(EffectPart.Kind.BEES, x, y, z, wide, height, deep, 0xFFC42E, 0.13);
    }

    /** Letters of code on a flat screen that faces the front. */
    public EffectPart bits(double x, double y, double z, double wide, double height, int color) {
        return box(EffectPart.Kind.BITS, x, y, z, wide, height, 0, color, 0);
    }

    /** A dark screen that thinks for a while and then has the answer. */
    public EffectPart answer(double x, double y, double z, double wide, double height, int color) {
        return box(EffectPart.Kind.ANSWER, x, y, z, wide, height, 0, color, 0);
    }

    /** A solid block that moves by the three numbers before its colour, and back. */
    public EffectPart slab(double x, double y, double z, double wide, double height, double deep, double dx, double dy, double dz, int color) {
        EffectPart part = box(EffectPart.Kind.SLAB, x, y, z, wide, height, deep, color, 0);
        part.push = new double[] { dx, dy, dz };
        return part;
    }

    /** A round steel rod that slides from the first point to the second and back. {@code width} is the length of its head and {@code taper} how thick that is. */
    public EffectPart piston(double x1, double y1, double z1, double x2, double y2, double z2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.PISTON, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 }, color, radius, 0.2), radius * 1.5);
    }

    /** Whether a machine's effects bring their own working sound. */
    public static boolean strikes(ResourceLocation id) {
        MachineEffects effects = get(id);
        if (effects == null) return false;
        for (EffectPart part : effects.parts()) if (part.strikes()) return true;
        return false;
    }

    /** Rubble that falls by {@code height}. A negative height makes it float up. */
    public EffectPart debris(double x, double y, double z, double wide, double deep, double height, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.DEBRIS, new double[] { x, y, z }, new double[] { x, y - height, z }, color, 0, 0.16);
        part.move = new double[] { wide / 2, height, deep / 2 };
        return add(part, Math.max(wide, deep) / 2 + 1);
    }

    /** Honeycombs in a spinning drum. */
    public EffectPart drum(double x, double y, double z, double radius, double wide, double height, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.DRUM, new double[] { x, y, z }, null, color, radius, 0);
        part.move = new double[] { wide / 2, height / 2, 0 };
        return add(part, radius + wide + height);
    }

    /** Wafers that move from the first point to the second, one step at a time. */
    public EffectPart wafers(double x1, double y1, double z1, double x2, double y2, double z2, double radius, double step, double ticks, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.WAFERS, new double[] { x1, y1, z1 }, new double[] { x2, y2, z2 }, color, radius, 0);
        part.stretch = step;
        part.period = ticks;
        return add(part, radius + 0.5);
    }

    /** Drops that fall by {@code height} from the line between two points. */
    public EffectPart fall(double x1, double y, double z1, double x2, double z2, double height, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.FALL, new double[] { x1, y, z1 }, new double[] { x2, y, z2 }, color, height, 0.03);
        part.spread = 0.1;
        return add(part, height + 3);
    }

    /** Something that is put together out of small pieces while the recipe runs. */
    public EffectPart build(double x, double y, double z, double size) {
        return add(new EffectPart(EffectPart.Kind.BUILD, new double[] { x, y, z }, null, 0xFFFFFF, size, 0), size * 2);
    }

    /** Logs that turn into charcoal. */
    public EffectPart logs(double x1, double y, double z, double x2, double radius, int color) {
        return add(new EffectPart(EffectPart.Kind.LOGS, new double[] { x1, y, z }, new double[] { x2, y, z }, color, radius, 0), radius * 6);
    }

    /** Cones of light that particles leave in a tank of water. */
    public EffectPart cherenkov(double x, double y, double z, double radius, double height, int color) {
        EffectPart part = new EffectPart(EffectPart.Kind.CHERENKOV, new double[] { x, y, z }, null, color, radius, 0);
        part.move = new double[] { radius, height / 2, radius };
        return add(part, Math.max(radius * 2.6, height));
    }

    private EffectPart add(EffectPart part, double room) {
        parts.add(part);
        double[] a = low.clone(), b = high.clone();
        List<double[]> points = new java.util.ArrayList<>(java.util.Arrays.asList(part.from, part.to));
        if (part.path != null) points.addAll(java.util.Arrays.asList(part.path));
        for (double[] point : points) {
            if (point == null) continue;
            for (int i = 0; i < 3; i++) {
                a[i] = Math.min(a[i], point[i] - room);
                b[i] = Math.max(b[i], point[i] + room);
            }
        }
        low = a;
        high = b;
        return part;
    }

    ResourceLocation machine() {
        return machine;
    }

    List<EffectPart> parts() {
        return parts;
    }

    /** Whether some of the effects sit on the blocks of the machine, wherever those are. */
    boolean whole() {
        for (EffectPart part : parts) if (part.block != null || part.on != null) return true;
        return false;
    }

    double[] controller() {
        return controller;
    }

    double[] low() {
        return low;
    }

    double[] high() {
        return high;
    }
}
