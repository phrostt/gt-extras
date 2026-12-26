package com.gtextras.gt.fx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Smoke, steam and sparks of a rocket, and the steam of a machine, for one tick. These are the game's own particles, so shaders draw them properly. */
final class RocketSmoke {

    private RocketSmoke() {}

    /** A few puffs of steam out of a round opening. {@code count} is how many a second. */
    static void steam(Minecraft mc, EffectPart part, EffectDrawing.Frame frame, Vec3 origin, float strength) {
        RandomSource random = mc.level.random;
        Vec3 middle = origin.add(frame.at(part.from));
        for (int i = amount(random, part.amount(12) / 20f * strength * share(mc)); i > 0; i--) {
            Vec3 way = frame.around('y', random.nextDouble() * Math.PI * 2);
            Vec3 at = middle.add(way.scale(part.radius * Math.sqrt(random.nextDouble())));
            Vec3 speed = way.scale(0.004).add(frame.up().scale((0.03 + 0.03 * random.nextDouble()) * part.speed));
            if (!part.smoke) {
                add(mc, ParticleTypes.CAMPFIRE_COSY_SMOKE, at, speed);
                continue;
            }
            Particle puff = mc.particleEngine.createParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, speed.x, speed.y, speed.z);
            if (puff == null) continue;
            float shade = 0.9f + 0.4f * random.nextFloat();
            puff.setColor(Math.min(1, part.color[0] * shade), Math.min(1, part.color[1] * shade), Math.min(1, part.color[2] * shade));
            if (part.stretch > 0) puff.scale((float) part.stretch * 0.7f);
        }
    }

    private static float share(Minecraft mc) {
        ParticleStatus setting = mc.options.particles().get();
        return setting == ParticleStatus.ALL ? 1 : setting == ParticleStatus.DECREASED ? 0.5f : 0.2f;
    }

    static void puff(Minecraft mc, EffectPart part, EffectDrawing.Frame frame, RocketFlight flight, Vec3 origin, Vec3 base) {
        float share = share(mc);
        RandomSource random = mc.level.random;
        float thrust = flight.thrust(), height = flight.height();
        double r = part.radius, tall = part.width;
        if (flight.venting() && random.nextFloat() < 0.8f * share) {
            Vec3 way = frame.around('y', random.nextDouble() * Math.PI * 2);
            Vec3 at = base.add(way.scale(r * 1.1)).add(frame.up().scale(tall * (0.2 + 0.5 * random.nextDouble())));
            add(mc, ParticleTypes.CLOUD, at, way.scale(0.10).add(frame.up().scale(-0.04)));
        }
        if (thrust <= 0.05f) return;
        Vec3 pad = origin.add(frame.at(part.from)).add(frame.up().scale(0.3));
        if (height < 26) {
            float near = 1 - height / 26;
            for (int i = amount(random, 11 * thrust * near * share); i > 0; i--) {
                Vec3 way = frame.around('y', random.nextDouble() * Math.PI * 2);
                add(mc, ParticleTypes.CAMPFIRE_COSY_SMOKE, pad.add(way.scale(r * (0.8 + random.nextDouble()))),
                        way.scale(0.05 + 0.12 * random.nextDouble()).add(frame.up().scale(0.004 + 0.02 * random.nextDouble())));
            }
            for (int i = amount(random, 5 * thrust * near * share); i > 0; i--) {
                Vec3 way = frame.around('y', random.nextDouble() * Math.PI * 2);
                add(mc, random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, pad.add(way.scale(r)),
                        way.scale(0.10 + 0.2 * random.nextDouble()).add(frame.up().scale(0.05)));
            }
        }
        if (height > 3 && height < 230) {
            double behind = flight.phase == RocketFlight.Phase.LAUNCH ? 0.2 * Math.sqrt(height) : 0;
            for (int i = amount(random, (flight.phase == RocketFlight.Phase.LAUNCH ? 7 : 3) * share); i > 0; i--) {
                Vec3 way = frame.around('y', random.nextDouble() * Math.PI * 2);
                double low = Math.min(height, r * 6 + behind * random.nextDouble());
                add(mc, ParticleTypes.CAMPFIRE_COSY_SMOKE, base.add(way.scale(r * random.nextDouble() * 0.9)).subtract(frame.up().scale(low)),
                        way.scale(0.012 + 0.02 * random.nextDouble()).add(frame.up().scale(-0.02)));
            }
        }
    }

    private static int amount(RandomSource random, float wanted) {
        int whole = (int) wanted;
        return whole + (random.nextFloat() < wanted - whole ? 1 : 0);
    }

    private static void add(Minecraft mc, ParticleOptions kind, Vec3 at, Vec3 speed) {
        mc.level.addAlwaysVisibleParticle(kind, true, at.x, at.y, at.z, speed.x, speed.y, speed.z);
    }
}
