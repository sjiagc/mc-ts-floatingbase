package ts.mc.fb.setup;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;

/** The green explosion of an FB Rocket. Drawn by {@link ts.mc.fb.client.render.FbRocketExplosionParticles}. */
public final class FbParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, FloatingBase.ITEM_NAMESPACE);

    // Both are shown even far away and with few particles turned on, like vanilla's explosions.
    /** One puff. Its textures are listed in assets/ts/particles/fb_rocket_explosion.json. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ROCKET_EXPLOSION =
            PARTICLE_TYPES.register("fb_rocket_explosion", () -> new SimpleParticleType(true));
    /** Invisible; makes the puffs of a whole explosion. */
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> ROCKET_EXPLOSION_EMITTER =
            PARTICLE_TYPES.register("fb_rocket_explosion_emitter", () -> new SimpleParticleType(true));

    private FbParticles() {
    }
}
