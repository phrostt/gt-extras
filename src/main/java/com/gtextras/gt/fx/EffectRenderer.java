package com.gtextras.gt.fx;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.config.ConfigHolder;
import com.gregtechceu.gtceu.api.machine.feature.IMufflableMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.Content;

import com.gtextras.CoilConfig;
import com.gtextras.GTExtras;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.LevelEvent;

import org.joml.Matrix4f;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/** Draws the {@link MachineEffects} of every multiblock near the player. */
public final class EffectRenderer {

    private static final ResourceLocation TEXTURE = new ResourceLocation("gtextras", "textures/misc/beam.png");
    private static final RenderType LIGHT = EffectTypes.light(TEXTURE), SOLID = RenderType.entityCutoutNoCull(TEXTURE);
    private static final ResourceLocation ROCKET = new ResourceLocation("gtextras", "textures/misc/rocket.png");
    private static final ResourceLocation ALT = new ResourceLocation("minecraft", "alt");
    /** Recipes shorter than this many ticks grow plants on their own clock. */
    private static final float QUICK = 100;
    /** Recipes shorter than this many ticks play their scene on its own clock. */
    private static final float SLOW = 120;
    /** Ticks from the first beam to all of them, to fade out, and that a flash lasts. */
    private static final float SPOOL = 40, FADE = 14, FLASH = EffectDrawing.FLASH;
    private static final Map<MultiblockControllerMachine, State> STATES = new WeakHashMap<>();

    private EffectRenderer() {}

    private static final class State extends EffectDrawing.State {
        double last = Double.NaN;
        float sinceFlash = 100;
        int progress;
        float elapsed;
        long puffed;
        GTRecipe source;
        ItemStack item = ItemStack.EMPTY;
        PlantShape.Species species;
        Scene scene;
        AABB whole;
        /** Runs the shapes of machines whose recipes are too quick to follow. */
        double pace;
        /** How many blows a striking piston had landed when it was last looked at. */
        double blows = Double.NaN;
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(EffectRenderer::onRender);
        MinecraftForge.EVENT_BUS.addListener(EffectRenderer::onUnload);
        MinecraftForge.EVENT_BUS.addListener(EffectRenderer::onCommands);
    }

    private static void onCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("gtextras_effects").executes(context -> {
            CoilConfig config = CoilConfig.get();
            config.machineEffects = !config.machineEffects;
            CoilConfig.save("machineEffects", config.machineEffects);
            boolean on = config.machineEffects;
            context.getSource().sendSuccess(() -> Component.translatable(on ? "gtextras.effects.on" : "gtextras.effects.off"), false);
            return 1;
        }));
    }

    private static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level && level.isClientSide) EffectField.clear(level);
    }

    private static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || MachineEffects.isEmpty()) return;
        CoilConfig config = CoilConfig.get();
        Minecraft mc = Minecraft.getInstance();
        if (!config.machineEffects || mc.level == null) return;
        Vec3 camera = event.getCamera().getPosition();
        double time = mc.level.getGameTime() + (double) event.getPartialTick();
        double view = config.machineEffectsDistance;
        for (MultiblockControllerMachine machine : EffectField.in(mc.level)) {
            MachineEffects effects = MachineEffects.get(machine.getDefinition().getId());
            if (effects == null) continue;
            if (machine.isInValid() || !machine.isFormed()) {
                STATES.remove(machine);
                continue;
            }
            Vec3 origin = Vec3.atCenterOf(machine.getPos());
            EffectDrawing.Frame frame = frame(machine, effects);
            AABB box = new AABB(frame.at(effects.low()), frame.at(effects.high())).move(origin).inflate(0.5);
            if (box.distanceToSqr(camera) > view * view) {
                STATES.remove(machine);
                continue;
            }
            if (EffectSwitch.off(machine)) {
                STATES.remove(machine);
                continue;
            }
            State state = STATES.computeIfAbsent(machine, m -> new State());
            update(machine, state, time);
            fly(mc, machine, effects, state, frame, origin, (float) (time % 72000));
            if (effects.whole()) box = box.minmax(whole(machine, state, frame, origin));
            if (!event.getFrustum().isVisible(box)) continue;
            PoseStack pose = event.getPoseStack();
            pose.pushPose();
            pose.translate(origin.x - camera.x, origin.y - camera.y, origin.z - camera.z);
            draw(mc, machine, effects, state, frame, origin, camera, pose, time % 72000);
            pose.popPose();
        }
    }

    private static EffectDrawing.Frame frame(MultiblockControllerMachine machine, MachineEffects effects) {
        Direction front = machine.getFrontFacing(), up = machine.getUpwardsFacing();
        boolean flipped = machine.isFlipped();
        return new EffectDrawing.Frame(vector(RelativeDirection.LEFT.getRelative(front, up, flipped)),
                vector(RelativeDirection.UP.getRelative(front, up, flipped)),
                vector(RelativeDirection.FRONT.getRelative(front, up, flipped)), effects.controller());
    }

    private static Vec3 vector(Direction direction) {
        return Vec3.atLowerCornerOf(direction.getNormal());
    }

    private static void update(MultiblockControllerMachine machine, State state, double time) {
        boolean first = Double.isNaN(state.last);
        float step = first ? 0 : (float) Mth.clamp(time - state.last, 0, 20);
        state.last = time;
        RecipeLogic logic = machine instanceof IRecipeLogicMachine worker ? worker.getRecipeLogic() : null;
        boolean working = logic != null && logic.isWorking();
        state.sinceFlash += step;
        state.flash = Math.min(FLASH, state.flash + step);
        if (working) {
            GTRecipe recipe = logic.getLastRecipe();
            if (recipe != state.source) {
                state.source = recipe;
                state.recipe = recipe == null || recipe.getId() == null ? "" : recipe.getId().toString();
                state.item = product(recipe);
                state.cargo = cargo(recipe);
                state.species = null;
            }
        }
        int progress = logic == null ? 0 : logic.getProgress();
        int duration = logic == null ? 0 : logic.getDuration();
        boolean finished = progress < state.progress && duration > 0 && state.progress >= duration * 0.75f;
        if (finished && !first && state.sinceFlash > 20) {
            state.flash = 0;
            state.sinceFlash = 0;
        }
        state.progress = progress;
        state.elapsed = Math.abs(state.elapsed + step - progress) > 8 || !working ? progress : state.elapsed + step;
        state.flight.update(step, first, working, state.elapsed, duration, state.cargo);
        grow(state, step, first, working, finished, progress, duration);
        state.shown = duration <= 0 ? 0 : Mth.clamp(progress / (float) duration, 0, 1);
        state.pace = duration >= SLOW ? Mth.clamp(state.elapsed / duration, 0, 1) : (state.pace + step / SLOW) % 1;
        if (working) {
            state.power = first ? 1 : Math.min(1, state.power + step / 6);
            state.spool = first ? 1 : Math.min(1, state.spool + step / SPOOL);
        } else {
            state.power = Math.max(0, state.power - step / FADE);
            if (state.power == 0) state.spool = 0;
        }
    }

    /** Plants follow the recipe, but take at least five seconds, so a machine with quick recipes does not flicker. */
    private static void grow(State state, float step, boolean first, boolean working, boolean finished, int progress, int duration) {
        state.picked = Math.min(100, state.picked + step);
        if (!working) {
            if (state.power == 0) {
                state.grown = 0;
                state.climbed = 0;
            }
            return;
        }
        state.climbed = first ? 1 : Math.min(1, state.climbed + step / (QUICK * 2));
        boolean quick = duration < QUICK;
        float target = quick ? 1 : Mth.clamp(progress / (duration * 0.9f), 0, 1);
        if (first) {
            state.grown = quick ? 0 : target;
            return;
        }
        if (quick ? state.grown >= 1 : finished) {
            state.grown = 0;
            state.picked = 0;
            return;
        }
        state.grown = Math.min(target, state.grown + step / QUICK * (quick ? 1 : 2));
    }

    /** The id of a recipe followed by those of its item inputs. */
    private static String cargo(GTRecipe recipe) {
        if (recipe == null) return "";
        StringBuilder text = new StringBuilder().append(recipe.getId());
        List<Content> inputs = recipe.getInputContents(ItemRecipeCapability.CAP);
        if (inputs == null) return text.toString();
        for (Content input : inputs) {
            if (!(input.content instanceof Ingredient ingredient)) continue;
            ItemStack[] items = ingredient.getItems();
            if (items.length > 0) text.append(' ').append(BuiltInRegistries.ITEM.getKey(items[0].getItem()));
        }
        return text.toString();
    }

    /** Steam, and the sound and smoke of a rocket. */
    private static void fly(Minecraft mc, MultiblockControllerMachine machine, MachineEffects effects, State state,
                            EffectDrawing.Frame frame, Vec3 origin, float time) {
        RocketFlight flight = state.flight;
        long tick = mc.level.getGameTime();
        for (EffectPart part : effects.parts()) {
            if (part.kind == EffectPart.Kind.STEAM && tick != state.puffed && !mc.isPaused()) {
                float lit = EffectDrawing.lit(part, state, 0) * (part.always ? 1 : state.power);
                if (lit > 0) RocketSmoke.steam(mc, part, frame, origin, lit);
            }
            if (part.strikes()) strike(mc, machine, part, state, origin.add(frame.at(part.to)), time);
            if (part.kind != EffectPart.Kind.ROCKET) continue;
            boolean silent = machine instanceof IMufflableMachine mufflable && mufflable.isMuffled();
            if (!silent && flight.launched) sound(mc, part.sound, origin.add(frame.at(part.from)));
            if (!silent && flight.landing) sound(mc, part.landingSound, origin.add(frame.at(part.from)));
            if (tick != state.puffed && !mc.isPaused() && flight.visible()) {
                RocketSmoke.puff(mc, part, frame, flight, origin, EffectDrawing.rocketBase(part, frame, state, time).add(origin));
            }
        }
        state.puffed = tick;
    }

    /** The clang of a striking piston, at the moment it lands. */
    private static void strike(Minecraft mc, MultiblockControllerMachine machine, EffectPart part, State state, Vec3 at, float time) {
        double blows = Math.floor(time * .02 * part.speed + part.phase - SceneSolid.STRIKE);
        boolean landed = !Double.isNaN(state.blows) && blows > state.blows;
        state.blows = blows;
        boolean silent = !ConfigHolder.INSTANCE.machines.machineSounds || machine instanceof IMufflableMachine mufflable && mufflable.isMuffled();
        if (landed && !silent && state.power > .5f) sound(mc, part.sound, at, .35f, .82f + mc.level.random.nextFloat() * .08f);
    }

    private static void sound(Minecraft mc, String id, Vec3 at) {
        sound(mc, id, at, 5, 1);
    }

    private static void sound(Minecraft mc, String id, Vec3 at, float volume, float pitch) {
        ResourceLocation name = id == null || id.isEmpty() ? null : ResourceLocation.tryParse(id);
        SoundEvent sound = name == null ? null : BuiltInRegistries.SOUND_EVENT.get(name);
        if (sound != null) mc.level.playLocalSound(at.x, at.y, at.z, sound, SoundSource.BLOCKS, volume, pitch, false);
    }

    private static void rocket(Minecraft mc, MultiBufferSource.BufferSource buffers, EffectPart part, EffectDrawing.Frame frame,
                               State state, Vec3 origin, PoseStack pose, float time) {
        RocketFlight flight = state.flight;
        BlockPos pad = BlockPos.containing(origin.add(frame.at(part.from)).add(frame.up().scale(3)));
        int light = LevelRenderer.getLightColor(mc.level, pad);
        int block = Math.max(LightTexture.block(light), (int) (flight.thrust() * 9));
        int sky = Math.max(LightTexture.sky(light), flight.height() > 20 ? 15 : 0);
        RenderType type = RenderType.entityCutoutNoCull(ROCKET);
        double grown = flight.grown();
        new RocketShape(buffers.getBuffer(type), new Matrix4f(pose.last().pose()), pose.last().normal(), frame, flight.roll(),
                LightTexture.pack(block, sky)).draw(EffectDrawing.rocketBase(part, frame, state, time), part.radius * grown,
                        part.width * grown, part.lookFor(flight.cargo));
        buffers.endBatch(type);
    }

    private static ItemStack product(GTRecipe recipe) {
        if (recipe == null) return ItemStack.EMPTY;
        List<Content> outputs = recipe.getOutputContents(ItemRecipeCapability.CAP);
        if (outputs == null || outputs.isEmpty()) return ItemStack.EMPTY;
        if (!(outputs.get(0).content instanceof Ingredient ingredient)) return ItemStack.EMPTY;
        ItemStack[] items = ingredient.getItems();
        return items.length == 0 ? ItemStack.EMPTY : items[0].copyWithCount(1);
    }

    private static void draw(Minecraft mc, MultiblockControllerMachine machine, MachineEffects effects, State state, EffectDrawing.Frame frame, Vec3 origin,
                             Vec3 camera, PoseStack pose, double clock) {
        float time = (float) clock;
        boolean shaders = Shaders.inUse();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        List<EffectPart> parts = effects.parts();
        Matrix4f matrix = new Matrix4f(pose.last().pose());
        for (EffectPart part : parts) {
            if (part.kind == EffectPart.Kind.ROCKET && state.flight.visible()) rocket(mc, buffers, part, frame, state, origin, pose, time);
        }
        Matrix4f pattern = scene(mc, machine, effects, state, frame, origin, camera, matrix, clock);
        Scene scene = state.power > 0 ? state.scene : null;
        if (scene != null) {
            int light = light(mc, origin.add(frame.up().scale(2)));
            faces(buffers, scene, Scene.Layer.SOLID, SOLID, out -> scene.lit(Scene.Layer.SOLID, out, pattern, light));
            if (shaders) {
                faces(buffers, scene, Scene.Layer.BODY, SOLID, out -> scene.black(Scene.Layer.BODY, out, pattern));
                faces(buffers, scene, Scene.Layer.BODY, LIGHT, out -> scene.light(Scene.Layer.BODY, out, pattern));
            } else {
                faces(buffers, scene, Scene.Layer.BODY, EffectTypes.SHINE, out -> scene.plain(Scene.Layer.BODY, out, pattern, false));
            }
            stones(mc, buffers, scene, state, frame, origin, pose, clock);
            if (shaders) {
                faces(buffers, scene, Scene.Layer.AURA, LIGHT, out -> scene.light(Scene.Layer.AURA, out, pattern));
                faces(buffers, scene, Scene.Layer.TINT, LIGHT, out -> scene.coat(Scene.Layer.TINT, out, pattern));
            } else {
                faces(buffers, scene, Scene.Layer.AURA, EffectTypes.GLOW, out -> scene.plain(Scene.Layer.AURA, out, pattern, false));
                faces(buffers, scene, Scene.Layer.TINT, EffectTypes.GLOW, out -> scene.plain(Scene.Layer.TINT, out, pattern, false));
            }
        }
        EffectDrawing drawing = new EffectDrawing(frame, state, time, parts);
        RenderType bright = shaders ? LIGHT : EffectTypes.GLOW;
        drawing.draw(new EffectShapes(buffers.getBuffer(bright), matrix, shaders), false);
        buffers.endBatch(bright);
        if (scene != null) {
            faces(buffers, scene, Scene.Layer.GLOW, bright, out -> {
                if (shaders) scene.light(Scene.Layer.GLOW, out, pattern);
                else scene.plain(Scene.Layer.GLOW, out, pattern, false);
            });
        }
        if (drawing.hasDark()) {
            drawing.draw(new EffectShapes(buffers.getBuffer(EffectTypes.SHADE), matrix, false), true);
            buffers.endBatch(EffectTypes.SHADE);
        }
        if (scene != null) {
            faces(buffers, scene, Scene.Layer.OVER, EffectTypes.SHADE, out -> scene.plain(Scene.Layer.OVER, out, pattern, shaders));
            if (shaders) faces(buffers, scene, Scene.Layer.OVER, LIGHT, out -> scene.fill(Scene.Layer.OVER, out, pattern));
        }
        if (state.power <= 0) return;
        plants(mc, buffers, parts, frame, state, origin, pose, time);
        for (EffectPart part : parts) {
            if (part.kind == EffectPart.Kind.ITEM && !state.item.isEmpty()) item(mc, buffers, part, frame, state, pose, time);
            if (part.kind == EffectPart.Kind.RUNES) runes(mc, buffers, part, frame, state, pose, time);
        }
    }

    private static void faces(MultiBufferSource.BufferSource buffers, Scene scene, Scene.Layer layer, RenderType type, Consumer<VertexConsumer> shapes) {
        if (scene.faces(layer) == 0) return;
        shapes.accept(buffers.getBuffer(type));
        buffers.endBatch(type);
    }

    /** Brings the scene of a machine up to date, and returns what turns places in its pattern into places on the screen. */
    private static Matrix4f scene(Minecraft mc, MultiblockControllerMachine machine, MachineEffects effects, State state, EffectDrawing.Frame frame,
                                  Vec3 origin, Vec3 camera, Matrix4f pose, double clock) {
        if (state.scene == null || !state.scene.of(effects)) state.scene = new Scene(effects);
        state.scene.bind(mc.level, machine.getPos(), frame, () -> size(machine), state.last);
        Vec3 left = frame.left(), up = frame.up(), front = frame.front();
        Vec3 corner = frame.at(new double[] { -0.5, -0.5, -0.5 });
        if (state.power <= 0 || state.scene.isEmpty()) return pose;
        Vec3 eye = camera.subtract(origin).subtract(corner);
        org.joml.Vector3f top = mc.gameRenderer.getMainCamera().getUpVector();
        Vec3 high = new Vec3(top.x(), top.y(), top.z());
        double far = eye.length();
        double pause = far > 40 ? 1 : far > 24 ? 0.6 : 0.3;
        state.scene.build(new SceneState(clock, state.spool, state.power, state.pace), new double[] { eye.dot(left), eye.dot(up), eye.dot(front) },
                new double[] { high.dot(left), high.dot(up), high.dot(front) }, left.cross(up).dot(front) < 0, pause);
        return new Matrix4f(pose).mul(new Matrix4f((float) left.x, (float) left.y, (float) left.z, 0, (float) up.x, (float) up.y, (float) up.z, 0,
                (float) front.x, (float) front.y, (float) front.z, 0, (float) corner.x, (float) corner.y, (float) corner.z, 1));
    }

    /** The space of the whole multiblock, for effects that sit on its blocks. */
    private static AABB whole(MultiblockControllerMachine machine, State state, EffectDrawing.Frame frame, Vec3 origin) {
        if (state.whole == null) {
            int[] size = size(machine);
            state.whole = new AABB(frame.at(new double[] { -1, -1, -1 }), frame.at(new double[] { size[2], size[1] + 1, size[0] }));
        }
        return state.whole.move(origin);
    }

    /** Aisles, strings and characters of the machine's pattern. */
    private static int[] size(MultiblockControllerMachine machine) {
        return machine.getDefinition().getPatternFactory().get().getDimensions();
    }

    /** Rubble made of real blocks. */
    private static void stones(Minecraft mc, MultiBufferSource.BufferSource buffers, Scene scene, State state, EffectDrawing.Frame frame, Vec3 origin,
                               PoseStack pose, double time) {
        boolean drawn = false;
        for (SceneShape shape : scene.shapes()) {
            String[] names = shape.part.stones;
            if (shape.kind != EffectPart.Kind.DEBRIS || names == null || names.length == 0 || EffectDrawing.lit(shape.part, state, 0) <= 0) continue;
            for (int i = 0; i < shape.amount(14); i++) {
                BlockState block = stone(names[i % names.length]);
                if (block == null) continue;
                double[] q = SceneSolid.fall(shape, i, time);
                double k = q[5], size = shape.w * 2 * Math.min(1, Math.min(k, 1 - k) * 10) * state.power;
                Vec3 at = frame.at(new double[] { q[0] - 0.5, q[1] - 0.5, q[2] - 0.5 });
                pose.pushPose();
                pose.translate(at.x, at.y, at.z);
                pose.mulPose(Axis.YP.rotation((float) (q[3] * 0.35)));
                pose.mulPose(Axis.XP.rotation(0.35f * Mth.sin((float) q[3] * 0.3f)));
                block(mc, buffers, block, pose, 0, -size / 2, 0, size, size, light(mc, origin.add(at)));
                pose.popPose();
                drawn = true;
            }
        }
        if (drawn) buffers.endBatch();
    }

    private static BlockState stone(String name) {
        ResourceLocation id = ResourceLocation.tryParse(name);
        return id == null || !BuiltInRegistries.BLOCK.containsKey(id) ? null : BuiltInRegistries.BLOCK.get(id).defaultBlockState();
    }

    private static void plants(Minecraft mc, MultiBufferSource.BufferSource buffers, List<EffectPart> parts, EffectDrawing.Frame frame,
                               State state, Vec3 origin, PoseStack pose, float time) {
        boolean drawn = false;
        for (EffectPart part : parts) {
            if (part.kind != EffectPart.Kind.PLANT && part.kind != EffectPart.Kind.VINE) continue;
            if (EffectDrawing.lit(part, state, 0) <= 0) continue;
            if (part.kind == EffectPart.Kind.PLANT) plant(mc, buffers, part, frame, state, origin, pose, time);
            else vine(mc, buffers, part, frame, state, origin, pose, time);
            drawn = true;
        }
        if (drawn) buffers.endBatch();
    }

    private static void plant(Minecraft mc, MultiBufferSource.BufferSource buffers, EffectPart part, EffectDrawing.Frame frame,
                              State state, Vec3 origin, PoseStack pose, float time) {
        if (state.species == null) state.species = PlantShape.of(state.source);
        PlantShape.Species species = state.species;
        int seed = EffectDrawing.seed(part);
        float grown = PlantShape.own(state.grown, seed), power = state.power;
        Vec3 at = frame.at(part.from);
        int light = light(mc, origin.add(at).add(0, 0.5, 0));
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(Axis.YP.rotationDegrees(EffectDrawing.hash(seed + 2) * 360));
        pose.mulPose(Axis.ZP.rotationDegrees(2.5f * grown * Mth.sin(time * 0.05f * (float) part.speed + seed)));
        pose.scale(power, power, power);
        try {
            for (PlantShape.Piece piece : PlantShape.pieces(species.tree(), species.tall(), part.radius, grown, seed)) {
                block(mc, buffers, species.state(piece, grown), pose, piece.x(), piece.y(), piece.z(), piece.wide(), piece.tall(), light);
            }
        } catch (RuntimeException e) {
            GTExtras.LOGGER.warn("[{}] cannot draw {} as a plant, using a fern", GTExtras.MOD_ID, species.main(), e);
            state.species = PlantShape.Species.FERN;
        } finally {
            pose.popPose();
        }
    }

    private static void vine(Minecraft mc, MultiBufferSource.BufferSource buffers, EffectPart part, EffectDrawing.Frame frame,
                             State state, Vec3 origin, PoseStack pose, float time) {
        ResourceLocation id = ResourceLocation.tryParse(part.text);
        if (id == null || !BuiltInRegistries.BLOCK.containsKey(id)) return;
        BlockState leaf = BuiltInRegistries.BLOCK.get(id).defaultBlockState();
        Vec3 from = frame.at(part.from), along = frame.at(part.to).subtract(from);
        int light = light(mc, origin.add(from).add(along.scale(0.5)).add(frame.around(part.axis, 0).scale(part.radius + 0.4)));
        for (double[] step : PlantShape.climb(part, along.length(), state.climbed)) {
            double size = step[2] * state.power, sway = 0.02 * Mth.sin(time * 0.06f + (float) step[0] * 9);
            Vec3 at = from.add(along.scale(step[0])).add(frame.around(part.axis, step[1]).scale(part.radius + sway));
            block(mc, buffers, leaf, pose, at.x, at.y - size / 2, at.z, size, size, light);
        }
    }

    /** Draws a block standing on a point, scaled. */
    private static void block(Minecraft mc, MultiBufferSource buffers, BlockState state, PoseStack pose, double x, double y, double z,
                              double wide, double tall, int light) {
        if (wide < 0.005 || tall < 0.005 || state.getRenderShape() != RenderShape.MODEL) return;
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale((float) wide, (float) tall, (float) wide);
        pose.translate(-0.5, 0, -0.5);
        try {
            mc.getBlockRenderer().renderSingleBlock(state, pose, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        } finally {
            pose.popPose();
        }
    }

    private static int light(Minecraft mc, Vec3 at) {
        int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at));
        return LightTexture.pack(Math.max(10, LightTexture.block(light)), LightTexture.sky(light));
    }

    private static void item(Minecraft mc, MultiBufferSource.BufferSource buffers, EffectPart part, EffectDrawing.Frame frame,
                             State state, PoseStack pose, float time) {
        float lit = EffectDrawing.lit(part, state, 0);
        if (lit <= 0) return;
        Vec3 at = EffectDrawing.place(part, frame, time);
        float grown = 0.25f + 0.75f * state.shown;
        if ("melt".equals(part.mode)) grown = (float) (1 - 0.92 * Vecs.ease(Vecs.pm(time * 0.008 * part.speed + part.phase, 1)));
        float size = (float) part.radius * state.power * lit * grown;
        pose.pushPose();
        pose.translate(at.x, at.y + 0.06 * Mth.sin(time * 0.1f), at.z);
        pose.mulPose(Axis.YP.rotationDegrees(time * 3 * (float) part.speed % 360));
        pose.scale(size, size, size);
        mc.getItemRenderer().renderStatic(state.item, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
        pose.popPose();
        buffers.endBatch();
    }

    private static void runes(Minecraft mc, MultiBufferSource.BufferSource buffers, EffectPart part, EffectDrawing.Frame frame,
                              State state, PoseStack pose, float time) {
        int letters = part.text.codePointCount(0, part.text.length());
        if (letters == 0 || EffectDrawing.lit(part, state, 0) <= 0) return;
        Vec3 middle = frame.at(part.from);
        Font font = mc.font;
        float size = (float) part.width / 9f * state.power;
        int color = 0xFF000000 | rgb(EffectDrawing.color(part, time));
        Style style = part.alt ? Style.EMPTY.withFont(ALT) : Style.EMPTY;
        int[] codes = part.text.codePoints().toArray();
        for (int i = 0; i < letters; i++) {
            if (Character.isWhitespace(codes[i])) continue;
            Component letter = Component.literal(Character.toString(codes[i])).withStyle(style);
            float angle = Mth.TWO_PI * i / letters - time * 0.02f * (float) part.speed;
            float half = font.width(letter) / 2f;
            for (int side = 0; side < 2; side++) {
                pose.pushPose();
                pose.translate(middle.x + Mth.sin(angle) * part.radius,
                        middle.y + 0.05 * Mth.sin(time * 0.08f + i), middle.z + Mth.cos(angle) * part.radius);
                pose.mulPose(Axis.YP.rotation(angle + (side == 0 ? 0 : Mth.PI)));
                pose.scale(size, -size, size);
                font.drawInBatch(letter, -half, -4, color, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL,
                        0, LightTexture.FULL_BRIGHT);
                pose.popPose();
            }
        }
        buffers.endBatch();
    }

    private static int rgb(float[] c) {
        return (int) (c[0] * 255) << 16 | (int) (c[1] * 255) << 8 | (int) (c[2] * 255);
    }
}
