package com.gtextras.gt.fx;

import com.gregtechceu.gtceu.common.block.CoilBlock;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.joml.Matrix4f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/** The newer shapes of one machine: which blocks they belong to, and the faces they were made of a moment ago. */
final class Scene {

    enum Layer { SOLID, GLOW, OVER, BODY, AURA, TINT }

    private static final Set<EffectPart.Kind> SOLID = EnumSet.of(EffectPart.Kind.LOGS, EffectPart.Kind.BUILD, EffectPart.Kind.ROTOR, EffectPart.Kind.BRAIN,
            EffectPart.Kind.LAUNCH, EffectPart.Kind.CAPSULE, EffectPart.Kind.BEES, EffectPart.Kind.DRONE, EffectPart.Kind.HAMMER, EffectPart.Kind.SLAB,
            EffectPart.Kind.DEBRIS, EffectPart.Kind.FLOCS, EffectPart.Kind.DRUM, EffectPart.Kind.WAFERS, EffectPart.Kind.PISTON);
    private static final Set<EffectPart.Kind> OVER = EnumSet.of(EffectPart.Kind.ANSWER, EffectPart.Kind.COILS, EffectPart.Kind.LIQUID, EffectPart.Kind.FALL,
            EffectPart.Kind.GLOBE, EffectPart.Kind.CLOUD, EffectPart.Kind.MIST, EffectPart.Kind.VOIDPIT, EffectPart.Kind.HOLE);
    private static final Set<EffectPart.Kind> GLOW = EnumSet.range(EffectPart.Kind.BLOCKS, EffectPart.Kind.LAUNCH);
    private static final float COAT = 0.65f;
    /** Ticks after which the machine's blocks are looked at again, for coils that were swapped or chunks that loaded late. */
    private static final double RECHECK = 100;
    /** A shape on this many blocks skips some of the rest. */
    private static final int MOST_CELLS = 700;
    private static final int[][] SIDES = { { 0, 1 }, { 0, -1 }, { 1, 1 }, { 2, 1 }, { 2, -1 }, { 1, -1 } };

    static {
        GLOW.removeAll(EnumSet.of(EffectPart.Kind.BEES, EffectPart.Kind.DRONE, EffectPart.Kind.HAMMER, EffectPart.Kind.SLAB, EffectPart.Kind.DEBRIS,
                EffectPart.Kind.DRUM, EffectPart.Kind.WAFERS, EffectPart.Kind.FALL, EffectPart.Kind.LIQUID, EffectPart.Kind.FLOCS, EffectPart.Kind.BUILD,
                EffectPart.Kind.LOGS, EffectPart.Kind.ANSWER, EffectPart.Kind.BRAIN, EffectPart.Kind.ROTOR, EffectPart.Kind.GLOBE, EffectPart.Kind.CLOUD,
                EffectPart.Kind.MIST, EffectPart.Kind.DISK));
    }

    static boolean draws(EffectPart.Kind kind) {
        return kind.compareTo(EffectPart.Kind.BLOCKS) >= 0;
    }

    private final MachineEffects effects;
    private final List<SceneShape> shapes = new ArrayList<>();
    private final Mesh[] meshes = { new Mesh(), new Mesh(), new Mesh(), new Mesh(), new Mesh(), new Mesh() };
    private double bound = Double.NaN, built = Double.NaN;

    Scene(MachineEffects effects) {
        this.effects = effects;
    }

    boolean of(MachineEffects other) {
        return effects == other;
    }

    boolean isEmpty() {
        return shapes.isEmpty() && !Double.isNaN(bound);
    }

    List<SceneShape> shapes() {
        return shapes;
    }

    /** Finds the blocks of the machine that its shapes belong to. */
    void bind(Level level, BlockPos controller, EffectDrawing.Frame frame, Supplier<int[]> pattern, double time) {
        if (!Double.isNaN(bound) && Math.abs(time - bound) < RECHECK) return;
        boolean first = Double.isNaN(bound);
        bound = time;
        boolean needed = false;
        for (EffectPart part : effects.parts()) needed |= draws(part.kind) && (part.block != null || part.on != null);
        if (!first && !needed) return;
        int[] size = needed ? pattern.get() : new int[3];
        shapes.clear();
        for (EffectPart part : effects.parts()) {
            if (!draws(part.kind)) continue;
            if (part.on == null) {
                SceneShape shape = new SceneShape(part);
                if (part.block != null) attach(shape, part, level, controller, frame, size);
                shapes.add(shape);
                continue;
            }
            for (SceneShape.Cell cell : cells(part.on, level, controller, frame, size)) {
                shapes.add(new SceneShape(part, new double[] { cell.x + part.from[0], cell.y + part.from[1], cell.z + part.from[2] }));
            }
        }
    }

    private void attach(SceneShape shape, EffectPart part, Level level, BlockPos controller, EffectDrawing.Frame frame, int[] size) {
        List<SceneShape.Cell> cells = cells(part.block, level, controller, frame, size);
        if (part.start != null) follow(cells, part.start);
        cells.removeIf(cell -> cell.open.isEmpty() || part.start != null && cell.steps == 999);
        if (cells.size() > MOST_CELLS) {
            int every = (cells.size() + MOST_CELLS - 1) / MOST_CELLS;
            List<SceneShape.Cell> some = new ArrayList<>();
            for (int i = 0; i < cells.size(); i += every) some.add(cells.get(i));
            cells = some;
        }
        shape.cells = cells;
        shape.heat = 1800;
        if (part.kind == EffectPart.Kind.COILS) {
            for (SceneShape.Cell cell : cells) {
                if (level.getBlockState(world(controller, frame, cell.x, cell.y, cell.z)).getBlock() instanceof CoilBlock coil) {
                    shape.heat = coil.coilType.getCoilTemperature();
                    break;
                }
            }
        }
        if (part.towards == null || cells.isEmpty()) return;
        shape.low = Double.MAX_VALUE;
        shape.high = -Double.MAX_VALUE;
        for (SceneShape.Cell cell : cells) {
            cell.along = Vecs.dot(cell.p, part.towards);
            shape.low = Math.min(shape.low, cell.along);
            shape.high = Math.max(shape.high, cell.along);
        }
    }

    private static List<SceneShape.Cell> cells(String name, Level level, BlockPos controller, EffectDrawing.Frame frame, int[] size) {
        List<SceneShape.Cell> found = new ArrayList<>();
        for (int z = 0; z < size[0]; z++) {
            for (int y = 0; y < size[1]; y++) {
                for (int x = 0; x < size[2]; x++) {
                    if (!matches(level.getBlockState(world(controller, frame, x, y, z)), name)) continue;
                    SceneShape.Cell cell = new SceneShape.Cell(x, y, z);
                    for (int[] side : SIDES) {
                        BlockPos next = world(controller, frame, x + (side[0] == 0 ? side[1] : 0), y + (side[0] == 1 ? side[1] : 0), z + (side[0] == 2 ? side[1] : 0));
                        if (!level.getBlockState(next).isSolidRender(level, next)) cell.open.add(side);
                    }
                    found.add(cell);
                }
            }
        }
        return found;
    }

    private static boolean matches(BlockState state, String name) {
        Block block = state.getBlock();
        if (name.equals("@coil")) return block instanceof CoilBlock;
        return !state.isAir() && block.builtInRegistryHolder().key().location().getPath().equals(name);
    }

    static BlockPos world(BlockPos controller, EffectDrawing.Frame frame, int x, int y, int z) {
        Vec3 at = frame.at(new double[] { x, y, z });
        return controller.offset((int) Math.round(at.x), (int) Math.round(at.y), (int) Math.round(at.z));
    }

    /** Counts how many blocks each one is from the one closest to the start. */
    private static void follow(List<SceneShape.Cell> cells, double[] start) {
        Map<Long, SceneShape.Cell> by = new HashMap<>();
        SceneShape.Cell nearest = null;
        double best = Double.MAX_VALUE;
        for (SceneShape.Cell cell : cells) {
            by.put(BlockPos.asLong(cell.x, cell.y, cell.z), cell);
            double distance = Math.abs(cell.x - start[0]) + Math.abs(cell.y - start[1]) + Math.abs(cell.z - start[2]);
            if (distance < best) {
                best = distance;
                nearest = cell;
            }
        }
        if (nearest == null) return;
        nearest.steps = 0;
        ArrayDeque<SceneShape.Cell> queue = new ArrayDeque<>(List.of(nearest));
        while (!queue.isEmpty()) {
            SceneShape.Cell cell = queue.poll();
            for (int[] side : SIDES) {
                SceneShape.Cell next = by.get(BlockPos.asLong(cell.x + (side[0] == 0 ? side[1] : 0), cell.y + (side[0] == 1 ? side[1] : 0), cell.z + (side[0] == 2 ? side[1] : 0)));
                if (next == null || next.steps != 999) continue;
                next.steps = cell.steps + 1;
                queue.add(next);
            }
        }
    }

    /**
     * Makes the faces for this moment, unless they were made less than {@code pause} ticks ago. Drawing the same faces
     * again is far cheaper than making them.
     *
     * @param eye where the player looks from, in the coordinates of the pattern
     * @param up  which way is up for the player, in the same coordinates
     */
    void build(SceneState state, double[] eye, double[] up, boolean mirrored, double pause) {
        double age = state.time() - built;
        if (age >= 0 && age < pause) return;
        built = state.time();
        for (Mesh mesh : meshes) mesh.start(eye, up, mirrored);
        SceneSolid solid = new SceneSolid(meshes[0], state);
        SceneGlow glow = new SceneGlow(meshes[1], state);
        SceneOver over = new SceneOver(meshes[2], state);
        SceneSolid body = new SceneSolid(meshes[3], state);
        SceneGlow aura = new SceneGlow(meshes[4], state);
        SceneGlow tint = new SceneGlow(meshes[5], state);
        for (SceneShape shape : shapes) {
            double lit = state.lit(shape.part), power = shape.part.always ? 1 : state.power(), moment = state.moment(shape.part);
            if (lit <= 0 || power <= 0 || moment <= 0) continue;
            if (shape.kind == EffectPart.Kind.DISK) {
                body.draw(shape, lit * power);
                aura.draw(shape, lit, shape.a * power * moment);
                continue;
            }
            if (shape.kind == EffectPart.Kind.BLOCKS) {
                tint.draw(shape, lit, shape.a * power * moment);
                continue;
            }
            if (SOLID.contains(shape.kind)) solid.draw(shape, lit * power);
            if (GLOW.contains(shape.kind)) glow.draw(shape, lit, shape.a * power * moment);
            if (OVER.contains(shape.kind)) over.draw(shape, lit * power * moment);
        }
    }

    int faces(Layer layer) {
        return meshes[layer.ordinal()].count / (4 * Mesh.STEP);
    }

    /** Solid faces that take the light of the world. */
    void lit(Layer layer, VertexConsumer out, Matrix4f pose, int light) {
        meshes[layer.ordinal()].lit(out, pose, light, 1);
    }

    /** The same faces in black, for light to be added to. */
    void black(Layer layer, VertexConsumer out, Matrix4f pose) {
        meshes[layer.ordinal()].lit(out, pose, 0, 0);
    }

    /** Coloured faces, or with {@code black} only the shade they cast on what is behind them. */
    void plain(Layer layer, VertexConsumer out, Matrix4f pose, boolean black) {
        meshes[layer.ordinal()].plain(out, pose, black ? 0 : 1);
    }

    /** Light on top of what is there, bright enough for daylight. */
    void light(Layer layer, VertexConsumer out, Matrix4f pose) {
        meshes[layer.ordinal()].light(out, pose, 2, 1);
    }

    /** A thin coat of light, so the texture of a glowing block stays visible. */
    void coat(Layer layer, VertexConsumer out, Matrix4f pose) {
        meshes[layer.ordinal()].light(out, pose, 1, COAT);
    }

    /** The colour of faces whose shade was drawn before. */
    void fill(Layer layer, VertexConsumer out, Matrix4f pose) {
        meshes[layer.ordinal()].fill(out, pose);
    }

    /** Faces kept as plain numbers: place, colour and strength of every corner. */
    static final class Mesh extends EffectPen {

        static final int STEP = 7;
        private static final int MOST = 26000 * 4 * STEP;

        float[] data = new float[4096];
        int count;
        private double[] up = Vecs.U;

        void start(double[] eye, double[] up, boolean mirrored) {
            this.eye = eye;
            this.up = up;
            this.mirrored = mirrored;
            this.count = 0;
        }

        @Override
        void face(double[] at) {
            double[] towards = Vecs.norm(Vecs.sub(eye, at));
            if (Vecs.len(towards) < .5) return;
            double[] right = Vecs.norm(Vecs.cross(up, towards));
            if (Vecs.len(right) < .5) right = Vecs.across(towards);
            cam = new double[][] { mirrored ? Vecs.sc(right, -1) : right, Vecs.norm(Vecs.cross(towards, right)), towards };
        }

        @Override
        void patch(double[] p1, double[] c1, double[] p2, double[] c2, double[] p3, double[] c3, double[] p4, double[] c4) {
            if (full()) return;
            corner(c1, p1, 1);
            corner(c2, p2, 1);
            corner(c3, p3, 1);
            corner(c4, p4, 1);
        }

        private boolean full() {
            if (count + 4 * STEP <= data.length) return false;
            if (data.length >= MOST) return true;
            data = Arrays.copyOf(data, data.length * 2);
            return false;
        }

        @Override
        void quad(double[] c, double[] d, double[] p1, double a1, double[] p2, double a2, double[] p3, double a3, double[] p4, double a4) {
            if (full()) return;
            corner(c, p1, a1);
            corner(c, p2, a2);
            corner(d, p3, a3);
            corner(d, p4, a4);
        }

        private void corner(double[] c, double[] p, double a) {
            int i = count;
            data[i] = (float) p[0];
            data[i + 1] = (float) p[1];
            data[i + 2] = (float) p[2];
            data[i + 3] = one(c[0]);
            data[i + 4] = one(c[1]);
            data[i + 5] = one(c[2]);
            data[i + 6] = one(a);
            count = i + STEP;
        }

        private static float one(double v) {
            return v <= 0 ? 0 : v >= 1 ? 1 : (float) v;
        }

        void lit(VertexConsumer out, Matrix4f pose, int light, float k) {
            for (int i = 0; i < count; i += STEP) {
                out.vertex(pose, data[i], data[i + 1], data[i + 2]).color(data[i + 3] * k, data[i + 4] * k, data[i + 5] * k, data[i + 6]).uv(0.5f, 0.5f)
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
            }
        }

        void plain(VertexConsumer out, Matrix4f pose, float k) {
            for (int i = 0; i < count; i += STEP) {
                out.vertex(pose, data[i], data[i + 1], data[i + 2]).color(data[i + 3] * k, data[i + 4] * k, data[i + 5] * k, data[i + 6]).endVertex();
            }
        }

        void light(VertexConsumer out, Matrix4f pose, int times, float strength) {
            for (int i = 0; i < count; i += 4 * STEP) {
                for (int n = 0; n < 4 * times; n++) {
                    int at = i + n % 4 * STEP;
                    float k = data[at + 6] * strength;
                    EffectTypes.corner(out, pose, data[at], data[at + 1], data[at + 2], data[at + 3] * k, data[at + 4] * k, data[at + 5] * k, 1);
                }
            }
        }

        void fill(VertexConsumer out, Matrix4f pose) {
            for (int i = 0; i < count; i += STEP) {
                EffectTypes.corner(out, pose, data[i], data[i + 1], data[i + 2], deep(data[i + 3]), deep(data[i + 4]), deep(data[i + 5]), data[i + 6]);
            }
        }

        /** Shader packs brighten light, which turns orange yellow; this keeps the colour as it was asked for. */
        private static float deep(float v) {
            return (float) Math.pow(v, 1.47);
        }
    }

    static int bright() {
        return LightTexture.FULL_BRIGHT;
    }
}
