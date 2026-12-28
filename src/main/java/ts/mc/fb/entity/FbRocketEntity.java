package ts.mc.fb.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbParticles;

/**
 * A cat's paw with a rocket motor, fired from a base's mouth. It flies to the firing line, the line its shooter was aiming
 * along, in three steps, without gravity or drag:
 * <ol>
 * <li>It leaves the way it was launched at {@link #LAUNCH_SPEED} and turns to the firing direction at that speed.
 * <li>Once it points in the firing direction, it speeds up to {@link #TOP_SPEED} and moves sideways onto the firing line.
 * <li>It flies along the firing line at top speed.
 * </ol>
 * It explodes like TNT on the first block or entity it hits, or in mid-air after {@link #LIFETIME} ticks. If it leaves the
 * area the server is simulating before then, it disappears without exploding.
 *
 * <p>It passes through its owner's vehicle and everyone else on board, so it can start inside a base and curve round it.
 * Server and clients steer it in the same way, from the synced firing line, so it needs no extra updates.
 *
 * <p>Its position is its centre, not its feet as for other entities. Vanilla checks for hits along the path of the
 * position, so this way it hits exactly what's on the firing line.
 */
public class FbRocketEntity extends Projectile {
    /** Top speed in blocks per tick: 90 blocks a second. */
    public static final double TOP_SPEED = 4.5;
    /** Speed when it leaves the mouth and until it has turned, and its sideways speed onto the firing line. */
    public static final double LAUNCH_SPEED = TOP_SPEED / 10.0;
    // Speeds up evenly from the launch speed to the top speed over half a second.
    private static final double ACCELERATION = (TOP_SPEED - LAUNCH_SPEED) / 10.0;
    // Movement is rounded slightly when it's sent to clients.
    private static final double SPEED_TOLERANCE = 1.0E-4;
    // How far it turns each tick: 180 degrees a second.
    private static final double TURN_PER_TICK = Math.toRadians(180.0 / 20.0);
    // 3 seconds.
    private static final int LIFETIME = 60;
    // Same as vanilla TNT.
    private static final float EXPLOSION_RADIUS = 4.0F;
    // Flying out from broken blocks: vanilla's smoke, and green flames instead of its white puffs.
    private static final WeightedList<ExplosionParticleInfo> EXPLOSION_BLOCK_PARTICLES = WeightedList.<ExplosionParticleInfo>builder()
            .add(new ExplosionParticleInfo(ParticleTypes.COPPER_FIRE_FLAME, 0.5F, 1.0F))
            .add(new ExplosionParticleInfo(ParticleTypes.SMOKE, 1.0F, 1.0F))
            .build();
    // How far the explosion is moved back from the point of impact, so that it isn't inside the block that was hit.
    private static final double IMPACT_BACKOFF = 0.1;
    // From the centre back to the end of the nozzle: 11 of the model's 21 pixels, which are drawn 1 block long.
    private static final double NOZZLE_DISTANCE = 11.0 / 21.0;
    // How far away it's drawn. Vanilla would stop at about 29 blocks for its size.
    private static final double RENDER_DISTANCE = 160.0;
    private static final String NBT_KEY_LIFE = "life";
    private static final String NBT_KEY_FIRING_DIRECTION = "firingDirection";
    private static final String NBT_KEY_FIRING_POINT = "firingPoint";

    // The direction of the firing line, of length 1, or zero to keep flying the way it's going.
    private static final EntityDataAccessor<Vector3fc> DATA_FIRING_DIRECTION =
            SynchedEntityData.defineId(FbRocketEntity.class, EntityDataSerializers.VECTOR3);
    // A point on the firing line, for clients. Floats are coarse far from the world's origin, so the server uses firingPoint.
    private static final EntityDataAccessor<Vector3fc> DATA_FIRING_POINT =
            SynchedEntityData.defineId(FbRocketEntity.class, EntityDataSerializers.VECTOR3);

    // Server only.
    private Vec3 firingPoint = Vec3.ZERO;
    private int life;
    // Client only: where the nozzle was a tick ago, for the trail, or null in the first tick.
    private @Nullable Vec3 lastNozzle;

    public FbRocketEntity(EntityType<? extends FbRocketEntity> type, Level level) {
        super(type, level);
    }

    /**
     * Launches a rocket with its centre at {@code centre}. It leaves towards {@code launchDirection} at
     * {@link #LAUNCH_SPEED} and ends up on the line from {@code firingPoint} in {@code firingDirection}. Kills count as the
     * owner's.
     */
    public static FbRocketEntity launch(ServerLevel level, @Nullable Entity owner, Vec3 centre, Vec3 launchDirection,
            Vec3 firingPoint, Vec3 firingDirection) {
        FbRocketEntity rocket = new FbRocketEntity(FbEntities.ROCKET.get(), level);
        rocket.setOwner(owner);
        rocket.setPos(centre);
        rocket.setFiringLine(firingPoint, firingDirection);
        rocket.shoot(launchDirection.x, launchDirection.y, launchDirection.z, (float) LAUNCH_SPEED, 0.0F);
        level.addFreshEntity(rocket);
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 3.0F, 0.8F);
        return rocket;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        entityData.define(DATA_FIRING_DIRECTION, new Vector3f());
        entityData.define(DATA_FIRING_POINT, new Vector3f());
    }

    private void setFiringLine(Vec3 point, Vec3 direction) {
        firingPoint = point;
        entityData.set(DATA_FIRING_POINT, point.toVector3f());
        entityData.set(DATA_FIRING_DIRECTION, direction.normalize().toVector3f());
    }

    /** Around its position, which is its centre. */
    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        return super.makeBoundingBox(position).move(0.0, -getBbHeight() / 2.0, 0.0);
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 movement = getDeltaMovement();
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (level() instanceof ServerLevel level) {
            if (hit.getType() != HitResult.Type.MISS && !EventHooks.onProjectileImpact(this, hit)) {
                hitTargetOrDeflectSelf(hit);
                if (isRemoved())
                    return;
                // Deflected (see onDeflection): carry on in the new direction from the next tick.
                if (!movement.equals(getDeltaMovement()))
                    return;
            }
            if (++life >= LIFETIME) {
                explode(level);
                return;
            }
            // Leaving the area the server is simulating: vanish. Otherwise it would hang there, saved with the chunk, and
            // fly on when a player came near.
            if (!level.isPositionEntityTicking(BlockPos.containing(position().add(movement)))) {
                discard();
                return;
            }
        } else {
            addTrail();
            if (hit.getType() != HitResult.Type.MISS) {
                // Wait at the point of impact for the server's explosion instead of flying on through the target.
                setPos(hit.getLocation());
                return;
            }
        }
        setPos(position().add(movement));
        applyEffectsFromBlocks();
        steer();
    }

    /** Sets the movement for the next tick: turning first, then speeding up and moving onto the firing line. */
    private void steer() {
        Vec3 movement = getDeltaMovement();
        // Normalized again, because floats leave it slightly off.
        Vec3 firingDirection = new Vec3(entityData.get(DATA_FIRING_DIRECTION)).normalize();
        if (movement.lengthSqr() < 1.0E-10 || firingDirection.lengthSqr() < 1.0E-10)
            return;
        double forward = movement.dot(firingDirection);
        Vec3 heading;
        // While it's turning, its speed along the firing direction is below the launch speed. From then on it never is.
        if (forward < LAUNCH_SPEED - SPEED_TOLERANCE) {
            heading = turnTowards(movement.normalize(), firingDirection);
            setDeltaMovement(heading.scale(LAUNCH_SPEED));
        } else {
            heading = firingDirection;
            Vec3 toPoint = (level().isClientSide() ? new Vec3(entityData.get(DATA_FIRING_POINT)) : firingPoint).subtract(position());
            // The shortest way to the firing line, at a right angle to it.
            Vec3 sideways = toPoint.subtract(firingDirection.scale(toPoint.dot(firingDirection)));
            double distance = sideways.length();
            if (distance > LAUNCH_SPEED)
                sideways = sideways.scale(LAUNCH_SPEED / distance);
            setDeltaMovement(firingDirection.scale(Math.min(TOP_SPEED, forward + ACCELERATION)).add(sideways));
        }
        // Point exactly along the heading, also while moving sideways. Vanilla's updateRotation would follow the movement,
        // and trails well behind in a turn this tight.
        setYRot((float) (Mth.atan2(heading.x, heading.z) * Mth.RAD_TO_DEG));
        setXRot((float) (Mth.atan2(heading.y, heading.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    /** {@code heading} turned by up to {@link #TURN_PER_TICK} the shortest way towards {@code target}. */
    private static Vec3 turnTowards(Vec3 heading, Vec3 target) {
        double angle = Math.acos(Mth.clamp(heading.dot(target), -1.0, 1.0));
        if (angle <= TURN_PER_TICK)
            return target;
        Vec3 axis = heading.cross(target);
        // Straight backwards, every way round is equally short: go round sideways, not into the ground.
        axis = axis.lengthSqr() < 1.0E-6 ? new Vec3(0.0, 1.0, 0.0) : axis.normalize();
        return heading.scale(Math.cos(TURN_PER_TICK)).add(axis.cross(heading).scale(Math.sin(TURN_PER_TICK))).normalize();
    }

    /** Never the base it was fired from, or anyone on it, even when it curves back past them. */
    @Override
    protected boolean canHitEntity(Entity entity) {
        Entity owner = getOwner();
        return super.canHitEntity(entity) && (owner == null || !owner.isPassengerOfSameVehicle(entity));
    }

    @Override
    protected void onDeflection(boolean byAttack) {
        super.onDeflection(byAttack);
        setFiringLine(position(), getDeltaMovement());
    }

    /**
     * Client only: green copper flame and smoke all along the path the nozzle covered in the last tick, since the rocket
     * moves several blocks a tick. Not this tick's path: the rocket is drawn moving along that during the tick, so the
     * flames would show up in front of it.
     */
    private void addTrail() {
        // The way it points, as set in steer().
        double pitch = getXRot() * Mth.DEG_TO_RAD;
        double yaw = getYRot() * Mth.DEG_TO_RAD;
        Vec3 heading = new Vec3(Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        Vec3 nozzle = position().subtract(heading.scale(NOZZLE_DISTANCE));
        Vec3 path = lastNozzle == null ? Vec3.ZERO : lastNozzle.subtract(nozzle);
        lastNozzle = nozzle;
        int steps = Math.max(1, (int) Math.ceil(path.length() * 2.0));
        for (int i = 0; i < steps; ++i) {
            Vec3 pos = nozzle.add(path.scale((double) i / steps));
            level().addParticle(i % 2 == 0 ? ParticleTypes.COPPER_FIRE_FLAME : ParticleTypes.SMOKE, pos.x, pos.y, pos.z, 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (level() instanceof ServerLevel level) {
            setPos(hit.getLocation().subtract(getDeltaMovement().normalize().scale(IMPACT_BACKOFF)));
            explode(level);
        }
    }

    /** Breaks blocks like TNT, but looks green. Like TNT, it doesn't explode when the tnt_explodes game rule is off. */
    private void explode(ServerLevel level) {
        discard();
        if (level.getGameRules().get(GameRules.TNT_EXPLODES))
            level.explode(this, Explosion.getDefaultDamageSource(level, this), null, getX(), getY(), getZ(), EXPLOSION_RADIUS, false,
                    Level.ExplosionInteraction.TNT, FbParticles.ROCKET_EXPLOSION.get(), FbParticles.ROCKET_EXPLOSION_EMITTER.get(),
                    EXPLOSION_BLOCK_PARTICLES, SoundEvents.GENERIC_EXPLODE);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < RENDER_DISTANCE * RENDER_DISTANCE;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(NBT_KEY_LIFE, life);
        output.store(NBT_KEY_FIRING_DIRECTION, Vec3.CODEC, new Vec3(entityData.get(DATA_FIRING_DIRECTION)));
        output.store(NBT_KEY_FIRING_POINT, Vec3.CODEC, firingPoint);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        life = input.getIntOr(NBT_KEY_LIFE, 0);
        setFiringLine(input.read(NBT_KEY_FIRING_POINT, Vec3.CODEC).orElse(position()),
                input.read(NBT_KEY_FIRING_DIRECTION, Vec3.CODEC).orElse(Vec3.ZERO));
    }
}
