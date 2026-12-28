package ts.mc.fb.client.render;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.NoRenderParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import ts.mc.fb.setup.FbParticles;

/** An FB Rocket's explosion: vanilla's, but in the greens of the copper torch's flame, like the rocket's trail. */
public final class FbRocketExplosionParticles {
    private FbRocketExplosionParticles() {
    }

    /** Vanilla's explosion puff, which is a random shade of grey, tinted a random shade of green. */
    public static ParticleProvider<SimpleParticleType> puff(SpriteSet sprites) {
        return (options, level, x, y, z, size, unusedY, unusedZ, random) -> {
            HugeExplosionParticle puff = new HugeExplosionParticle(level, x, y, z, size, sprites);
            // From the dark edge of the flame, #46824D, to its light middle, #99EB99.
            float shade = random.nextFloat();
            puff.setColor(Mth.lerp(shade, 0.27F, 0.6F), Mth.lerp(shade, 0.51F, 0.92F), Mth.lerp(shade, 0.3F, 0.6F));
            return puff;
        };
    }

    public static ParticleProvider<SimpleParticleType> emitter() {
        return (options, level, x, y, z, unusedX, unusedY, unusedZ, random) -> new Emitter(level, x, y, z);
    }

    /** Makes the same cloud as vanilla's explosion emitter: 6 puffs a tick for 8 ticks, up to 4 blocks away, getting smaller. */
    private static class Emitter extends NoRenderParticle {
        private static final int PUFFS_PER_TICK = 6;
        private static final double SPREAD = 4.0;

        Emitter(ClientLevel level, double x, double y, double z) {
            super(level, x, y, z);
            lifetime = 8;
        }

        @Override
        public void tick() {
            for (int i = 0; i < PUFFS_PER_TICK; ++i) {
                level.addParticle(FbParticles.ROCKET_EXPLOSION.get(), x + offset(), y + offset(), z + offset(),
                        (double) age / lifetime, 0.0, 0.0);
            }
            if (++age >= lifetime)
                remove();
        }

        /** Most often near 0. */
        private double offset() {
            return (random.nextDouble() - random.nextDouble()) * SPREAD;
        }
    }
}
