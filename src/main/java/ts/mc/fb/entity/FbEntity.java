package ts.mc.fb.entity;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LinearInterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidType;
import ts.mc.fb.FbConfig;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbDataComponents;
import ts.mc.fb.setup.FbItems;

/**
 * The floating base: a double-decker cat bus for up to 5 players (upper deck) and 4 other mobs (lower deck). It
 * floats on and dives under water, flies on electricity made from fuel in its fuel chest, and carries 10 extra chests.
 */
public class FbEntity extends Entity {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String NBT_KEY_ELECTRICITY = "electricity";
    private static final String NBT_KEY_FUEL_INVENTORY = "fuelInventory";
    public static final String NBT_KEY_ROCKET_INVENTORY = "rocketInventory";

    private static final double MOMENTUM = 0.05F;
    /** How many chests of their own each player has (see {@link FbPlayerChests}), shown as tabs 1 to 9 in the panel. */
    public static final int INVENTORY_COUNT = 9;
    // Client-side smoothing for bases this client doesn't drive, in ticks (the old Forge mod used 10).
    private static final int INTERPOLATION_STEPS = 10;
    // Where passengers' feet go, relative to the base, before rotating by the base's yaw.
    // x is towards the front, z to the side. These match the seats in FbModel (tools/catbus/gen_catbus.py).
    // Players sit on the upper deck: the driver (first player aboard) in front, the others in a 2 x 2 square,
    // each facing the side window next to them (see seatFacing).
    private static final Vec3[] PASSENGER_PLAYER_OFFSETS = {
            new Vec3(1.25, 2.2, 0.0),
            new Vec3(0.0, 2.2, -1.0),
            new Vec3(0.0, 2.2, 1.0),
            new Vec3(-1.5, 2.2, -1.0),
            new Vec3(-1.5, 2.2, 1.0)
    };
    // Mobs stand on carpets on the lower deck, a whole deck below the players: two side by side at the front facing
    // forwards, two at the back facing backwards (see positionRider).
    private static final Vec3[] PASSENGER_OTHER_OFFSETS = {
            new Vec3(1.0, 0.5625, -0.875),
            new Vec3(1.0, 0.5625, 0.875),
            new Vec3(-1.0, 0.5625, -0.875),
            new Vec3(-1.0, 0.5625, 0.875)
    };
    private static final int FORWARD_FACING_MOBS = 2;
    private static final int CHASER_CHECK_INTERVAL = 10;
    // Night Vision for players on board: refreshed every 10 seconds, lasting 30 seconds.
    private static final int NIGHT_VISION_REFRESH_INTERVAL = 200;
    private static final int NIGHT_VISION_DURATION = 600;
    // Auto-landing comes down at sinking speed, then slows to this (blocks per tick) for the last stretch.
    private static final float AUTO_LAND_FINAL_SPEED = 0.15F;
    private static final double AUTO_LAND_SLOWDOWN_DISTANCE = 1.5;
    // The centre of the cat's grin on the front of the bus, in the same frame as the passenger offsets
    // (x forward, y up from the base's bottom, z sideways): the face's front at model z = -38, and the middle of
    // the grin at model y = 6.1 (see face_lower in tools/catbus/gen_catbus.py).
    private static final Vec3 MOUTH_OFFSET = new Vec3(38.0 / 16.0, (24.0 - 6.1) / 16.0, 0.0);
    // A base fires at most one rocket every half second, however many passengers click.
    private static final int ROCKET_COOLDOWN = 10;
    // Electricity each rocket costs, however many are on board.
    private static final float ROCKET_ELECTRICITY = 20.0F;
    // Rockets are only fired with no solid block closer to the hitbox than this, except straight behind.
    private static final double ROCKET_CLEARANCE = 8.0;
    // Driving and turning speed in water (at the surface too) and in lava, relative to air and land. The electricity
    // cost per block and per degree goes up by the same factor (see chargeElectricityForMovement).
    private static final float WATER_SPEED_MULTIPLIER = 1.0F / 1.5F;
    private static final float LAVA_SPEED_MULTIPLIER = 1.0F / 2.0F;
    private static final double CHASER_CHECK_RADIUS = 48.0;
    // Mobs must fit the lower deck: it is 2 blocks high, less the carpets, and they have to be narrow enough that long mobs keep their heads inside. A
    // horse, 1.4 wide, would stick its muzzle out through the walls; at this width it just fits.
    private static final double MAX_MOB_HEIGHT = 1.9;
    private static final double MAX_MOB_WIDTH = 1.1;
    // Camels and sniffers are longer for their width, so they have to be narrower.
    private static final double MAX_LONG_MOB_WIDTH = 0.9;
    // Shrinks bigger mobs to that size while they're on board (see fitMob).
    private static final Identifier MOB_SCALE_MODIFIER = Identifier.fromNamespaceAndPath(FloatingBase.MODID, "fit_in_base");
    private static final int MOB_FIT_CHECK_INTERVAL = 20;

    private static final EntityDataAccessor<Float> DATA_ELECTRICITY =
            SynchedEntityData.defineId(FbEntity.class, EntityDataSerializers.FLOAT);

    private final FbFuelInventory fuelInventory;
    private final FbInventory rocketInventory;
    private final FbFuelWarning fuelWarning = new FbFuelWarning(this);
    // Driver input, set on the driving client by the key bindings.
    private boolean rising;
    private boolean sinking;
    // Driver's client only: auto-landing (Ctrl+L).
    private boolean autoLanding;
    private boolean autoLandingEndedByLanding;
    private boolean autoLandingStarting;
    private int heldForward;
    private int heldTurn;
    private float deltaRotation;
    // Server only: the game time of the last rocket fired, for the cooldown. Not saved. Game time starts at 0, so this
    // start value lets the first rocket through (Long.MIN_VALUE would overflow in the subtraction).
    private long lastRocketFired = -ROCKET_COOLDOWN;
    // Server only: where the base was when electricity was last charged for movement.
    private @Nullable Vec3 lastChargedPosition;
    private float lastChargedYRot;
    // Client only: which way the local player's window seat faced when their view was last turned with it, or null while
    // they're not in a window seat.
    private @Nullable Float lastWindowFacing;
    private @Nullable FbItemHandler itemHandler;

    public FbEntity(EntityType<? extends FbEntity> type, Level level) {
        super(type, level);
        fuelInventory = new FbFuelInventory(this);
        rocketInventory = new FbInventory(this);
    }

    // ---- Inventories -------------------------------------------------------------------------------------------

    /**
     * Opens the control panel showing {@code chest}: {@link FbPanelMenu#FUEL_CHEST}, {@link FbPanelMenu#ROCKET_CHEST}, or
     * one of the player's own chests ({@link FbPanelMenu#playerChest}).
     */
    public void openPanel(ServerPlayer player, int chest) {
        player.openMenu(new SimpleMenuProvider(
                        (containerId, playerInventory, p) -> new FbPanelMenu(containerId, playerInventory, this, chest),
                        Component.translatable("ui.ts_floatingbase.panel")),
                buf -> buf.writeVarInt(getId()));
    }

    /**
     * The base's own chests: the fuel chest for {@link FbPanelMenu#FUEL_CHEST} and the rocket chest for
     * {@link FbPanelMenu#ROCKET_CHEST}. Chests 1 to 9 belong to each player instead (see {@link FbPlayerChests}).
     */
    public SimpleContainer getChest(int chest) {
        if (chest == FbPanelMenu.FUEL_CHEST)
            return fuelInventory.getContainer();
        if (chest == FbPanelMenu.ROCKET_CHEST)
            return rocketInventory.getContainer();
        throw new IllegalArgumentException("Not one of the base's own chests: " + chest);
    }

    /** Total Floating Base Fuel items in the fuel chest. */
    public int countFuel() {
        return fuelInventory.countFuel();
    }

    /** All chests as one handler, for hoppers and pipe mods (see {@link FbItemHandler}). */
    public FbItemHandler getItemHandler() {
        if (itemHandler == null)
            itemHandler = new FbItemHandler(this);
        return itemHandler;
    }

    // ---- Firing rockets ----------------------------------------------------------------------------------------

    /** Whether a player may aim, zoom and fire rockets: on a base, with an FB Sight in the main hand. */
    public static boolean canFireRockets(Player player) {
        return player.getVehicle() instanceof FbEntity && player.getMainHandItem().is(FbItems.SIGHT.get());
    }

    /**
     * Ctrl + left click from a player on board: fires one FB Rocket from the rocket chest. It leaves the cat's mouth
     * straight ahead and ends up flying along that player's line of sight at this moment (see {@link FbRocketEntity}).
     * Costs {@link #ROCKET_ELECTRICITY} electricity. Without that, without a rocket, or with a block closer than
     * {@link #ROCKET_CLEARANCE}, the player gets a message instead.
     * Clicks within {@link #ROCKET_COOLDOWN} ticks of the last rocket are ignored, and so are clicks without an FB Sight
     * (see {@link #canFireRockets}), which the client doesn't normally send.
     */
    public void fireRocket(ServerPlayer player) {
        if (!canFireRockets(player))
            return;
        long now = level().getGameTime();
        if (now - lastRocketFired < ROCKET_COOLDOWN)
            return;
        SimpleContainer chest = rocketInventory.getContainer();
        int slot = -1;
        for (int i = 0; i < chest.getContainerSize() && slot < 0; ++i) {
            if (chest.getItem(i).is(FbItems.ROCKET.get()))
                slot = i;
        }
        if (slot < 0) {
            player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.fire_rocket.no_rocket"));
            return;
        }
        if (getElectricity() < ROCKET_ELECTRICITY) {
            player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.fire_rocket.no_power",
                    Math.round(ROCKET_ELECTRICITY), (int) getElectricity()));
            return;
        }
        double clearance = distanceToNearestBlock(ROCKET_CLEARANCE);
        if (clearance < ROCKET_CLEARANCE) {
            // Rounded down, so that it never shows the needed distance itself.
            player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.fire_rocket.too_close",
                    String.format(Locale.ROOT, "%.1f", Math.floor(clearance * 10.0) / 10.0), Math.round(ROCKET_CLEARANCE)));
            return;
        }
        chest.removeItem(slot, 1);
        setElectricity(getElectricity() - ROCKET_ELECTRICITY);
        lastRocketFired = now;

        Vec3 mouth = position().add(MOUTH_OFFSET.yRot(-getYRot() * Mth.DEG_TO_RAD - Mth.HALF_PI));
        FbRocketEntity.launch(player.level(), player, mouth, Vec3.directionFromRotation(0.0F, getYRot()),
                player.getEyePosition(), player.getLookAngle());
    }

    /**
     * How far the hitbox is from the nearest block that a rocket would hit: blocks with a collision shape, so not water,
     * lava or plants. Skips blocks straight behind the base (see {@link #isBehind}). Returns {@code maxDistance} when there's none
     * closer.
     */
    private double distanceToNearestBlock(double maxDistance) {
        AABB box = getBoundingBox();
        double nearestSqr = maxDistance * maxDistance;
        Vec3 forward = Vec3.directionFromRotation(0.0F, getYRot());
        for (VoxelShape shape : level().getBlockCollisions(this, box.inflate(maxDistance))) {
            AABB block = shape.bounds();
            double distanceSqr = box.distanceToSqr(block);
            if (distanceSqr < nearestSqr && !isBehind(block, forward))
                nearestSqr = distanceSqr;
        }
        return Math.sqrt(nearestSqr);
    }

    /**
     * Whether a block is straight behind the base: all of it past the back end, and no part of it past either side.
     * {@code forward} is the way the base faces. The ends and sides are the hitbox's, turned to face that way.
     */
    private boolean isBehind(AABB block, Vec3 forward) {
        // From the base's middle to the block's, along the base and across it.
        double dx = (block.minX + block.maxX) / 2.0 - getX();
        double dz = (block.minZ + block.maxZ) / 2.0 - getZ();
        double along = forward.x * dx + forward.z * dz;
        double across = forward.x * dz - forward.z * dx;
        // How far the block reaches from its middle in those two directions.
        double halfX = block.getXsize() / 2.0;
        double halfZ = block.getZsize() / 2.0;
        double reachAlong = Math.abs(forward.x) * halfX + Math.abs(forward.z) * halfZ;
        double reachAcross = Math.abs(forward.x) * halfZ + Math.abs(forward.z) * halfX;
        double halfWidth = getBbWidth() / 2.0;
        // The margin is for rounding, for blocks exactly in line with an end or a side.
        return along + reachAlong <= -halfWidth + 1.0E-3 && Math.abs(across) + reachAcross <= halfWidth + 1.0E-3;
    }

    // ---- Electricity -------------------------------------------------------------------------------------------

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_ELECTRICITY, 0.0F);
    }

    public float getElectricity() {
        return entityData.get(DATA_ELECTRICITY);
    }

    private void setElectricity(float electricity) {
        entityData.set(DATA_ELECTRICITY, electricity);
    }

    /** Burns fuel whenever the stored electricity drops below the recharge level. */
    private void updateElectricity() {
        if (getElectricity() >= FbConfig.RECHARGE_BELOW.getAsInt())
            return;
        int batch = FbConfig.FUEL_BURN_BATCH.getAsInt();
        int consumed = batch - fuelInventory.deductFuel(batch);
        if (consumed > 0) {
            setElectricity(getElectricity() + consumed * FbConfig.FUEL_ELECTRICITY.getAsInt());
            fuelWarning.onFuelBurned();
        }
    }

    /**
     * Movement and turning cost electricity, multiplied by the number of passengers and divided by the
     * {@link #speedMultiplier}, so slower driving in water or lava costs more for the same distance. Teleports are
     * free: they reset the starting point (see {@link #teleportSetPosition} and
     * {@link #teleportTo(double, double, double)}).
     */
    private void chargeElectricityForMovement() {
        Vec3 position = position();
        float yRot = getYRot();
        if (lastChargedPosition != null) {
            double moved = position.distanceTo(lastChargedPosition) + Mth.degreesDifferenceAbs(lastChargedYRot, yRot) / 5.0;
            if (!isSmallAbsValue(moved)) {
                float deduct = (float) (getPassengers().size() * moved / speedMultiplier());
                setElectricity(Math.max(0.0F, getElectricity() - deduct));
            }
        }
        lastChargedPosition = position;
        lastChargedYRot = yRot;
    }

    /** How fast the base drives and turns here, relative to air and land. Touching both water and lava counts as lava. */
    private float speedMultiplier() {
        if (isInLava())
            return LAVA_SPEED_MULTIPLIER;
        return isInWater() ? WATER_SPEED_MULTIPLIER : 1.0F;
    }

    // ---- Ticking and movement ----------------------------------------------------------------------------------

    @Override
    public void tick() {
        setXRot(0.0F);
        super.tick();
        if (isLocalInstanceAuthoritative()) {
            updateMotion();
            if (level().isClientSide())
                drive();
            move(MoverType.SELF, getDeltaMovement());
        } else {
            setDeltaMovement(Vec3.ZERO);
        }

        if (lastWindowFacing != null && getPassengers().stream().noneMatch(FbEntity::isLocalPlayer))
            lastWindowFacing = null;

        if (level() instanceof ServerLevel) {
            updateElectricity();
            chargeElectricityForMovement();
            fuelWarning.tick();
            if (tickCount % CHASER_CHECK_INTERVAL == 0)
                makeChasersGiveUp();
            if (tickCount % NIGHT_VISION_REFRESH_INTERVAL == 0)
                giveNightVision();
            // Mobs can change size on board, for example when a baby grows up.
            if (tickCount % MOB_FIT_CHECK_INTERVAL == 0) {
                for (Entity passenger : getPassengers()) {
                    if (passenger instanceof LivingEntity mob && !(mob instanceof Player))
                        fitMob(mob);
                }
            }
        }

        applyEffectsFromBlocks();
        List<Entity> entities = level().getEntities(this, getBoundingBox().inflate(0.2F, -0.01F, 0.2F), EntitySelector.pushableBy(this));
        // Mobs only board with an FB Ticket (see FbTicketItem); bumping into the base just pushes them.
        for (Entity entity : entities) {
            if (!entity.hasPassenger(this))
                push(entity);
        }
    }

    /**
     * Whether a kind of mob may ride on the lower deck: not players, water mobs, bosses, or mobs vanilla keeps out
     * of boats (the cannot_be_pushed_onto_boats entity type tag). Mobs too big for the deck are shrunk (see {@link #fitMob}).
     */
    public static boolean isAllowedPassengerMob(Entity entity) {
        return entity instanceof LivingEntity
                && !(entity instanceof WaterAnimal)
                && !(entity instanceof Player)
                && !entity.is(Tags.EntityTypes.BOSSES)
                && !entity.is(EntityTypeTags.CANNOT_BE_PUSHED_ONTO_BOATS);
    }

    /**
     * Shrinks a mob on board just enough to fit its place on the lower deck, with a modifier on vanilla's scale attribute,
     * which also changes its hitbox and is sent to clients. The modifier isn't saved: a mob loaded with its base boards it
     * again, and one that's no longer on a base is back to its own size.
     */
    private static void fitMob(LivingEntity mob) {
        AttributeInstance scale = mob.getAttribute(Attributes.SCALE);
        if (scale == null)
            return;
        AttributeModifier current = scale.getModifier(MOB_SCALE_MODIFIER);
        double currentFactor = current == null ? 1.0 : 1.0 + current.amount();
        // Standing, because some mobs, like camels, are lower while they sit.
        EntityDimensions size = mob.getDimensions(Pose.STANDING);
        double maxWidth = mob instanceof Camel || mob instanceof Sniffer ? MAX_LONG_MOB_WIDTH : MAX_MOB_WIDTH;
        double factor = Math.min(1.0, currentFactor * Math.min(maxWidth / size.width(), MAX_MOB_HEIGHT / size.height()));
        if (Math.abs(factor - currentFactor) < 1.0E-3)
            return;
        if (factor < 1.0)
            scale.addOrUpdateTransientModifier(new AttributeModifier(MOB_SCALE_MODIFIER, factor - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        else
            scale.removeModifier(MOB_SCALE_MODIFIER);
        mob.refreshDimensions();
    }

    /** Gives a mob leaving the base its own size back. */
    private static void restoreMobSize(LivingEntity mob) {
        AttributeInstance scale = mob.getAttribute(Attributes.SCALE);
        if (scale != null && scale.removeModifier(MOB_SCALE_MODIFIER))
            mob.refreshDimensions();
    }

    /**
     * Whether this mob can board this base right now: an allowed kind, not riding anything, not carrying a rider
     * (who would stick up through the upper deck), and a free mob seat.
     */
    public boolean canBoard(Entity entity) {
        return isAllowedPassengerMob(entity) && !entity.isPassenger() && !entity.isVehicle() && canAddPassenger(entity);
    }

    /**
     * Players on board see in the dark. The effect is refreshed every 10 seconds with 30 seconds' worth, so it
     * stays well clear of its last 10 seconds, when it flickers, even if the server lags. It is hidden (no particles,
     * no icon) and marked ambient, which potions never are, so removePassenger can tell it apart from a Night Vision potion the player drank.
     */
    private void giveNightVision() {
        for (Entity passenger : getPassengers()) {
            if (passenger instanceof Player player)
                giveNightVision(player);
        }
    }

    private static void giveNightVision(Player player) {
        // A potion that lasts longer already does the job; refreshing would hide its icon (vanilla copies the newer
        // effect's display flags onto the existing one).
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        if (current != null && !current.isAmbient() && current.getDuration() > NIGHT_VISION_DURATION)
            return;
        player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0, true, false, false));
    }

    /** A player boarding gets Night Vision straight away, instead of at the next 10-second refresh. */
    @Override
    protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (!level().isClientSide() && passenger instanceof Player player) {
            giveNightVision(player);
            fuelWarning.onPlayerBoarded(player);
        } else if (!level().isClientSide() && passenger instanceof LivingEntity mob) {
            fitMob(mob);
        }
    }

    /** A player leaving the base (getting off, teleporting, dying) loses the base's Night Vision, but not a potion's. */
    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide() && passenger instanceof Player player) {
            MobEffectInstance effect = player.getEffect(MobEffects.NIGHT_VISION);
            if (effect != null && effect.isAmbient() && effect.getDuration() <= NIGHT_VISION_DURATION)
                player.removeEffect(MobEffects.NIGHT_VISION);
        } else if (!level().isClientSide() && passenger instanceof LivingEntity mob) {
            // Before vanilla looks for a spot to put it, which has to have room for its own size.
            restoreMobSize(mob);
        }
    }

    /** Mobs that were already chasing a passenger before it boarded lose interest (passengers are hidden from mobs). */
    private void makeChasersGiveUp() {
        if (getPassengers().isEmpty())
            return;
        for (Mob mob : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(CHASER_CHECK_RADIUS))) {
            LivingEntity target = mob.getTarget();
            if (target != null && target.getVehicle() == this) {
                mob.setTarget(null);
                if (mob instanceof NeutralMob neutral)
                    neutral.stopBeingAngry();
            }
        }
    }

    /** Applies momentum, and floats the base to the surface (or lets it sink on land) when nobody is driving. */
    private void updateMotion() {
        double vertical = 0.0;
        if (!(getControllingPassenger() instanceof Player)) {
            vertical = 0.2 * (isAboveWater() ? 0 : (isInWater() ? 1 : -1));
        } else if (onGround()) {
            vertical = -0.2;
        }
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(preventSmallAbsValue(motion.x * MOMENTUM),
                preventSmallAbsValue(motion.y * MOMENTUM + vertical),
                preventSmallAbsValue(motion.z * MOMENTUM));
        deltaRotation *= (float) MOMENTUM;
    }

    /** Runs on the driving client: turns the driver's input into movement. */
    private void drive() {
        if (!(getControllingPassenger() instanceof Player driver))
            return;
        float forward = driver.zza;
        float turnSpeed = (float) FbConfig.TURN_SPEED.getAsDouble();
        float turn = driver.xxa > 0 ? -turnSpeed : (driver.xxa < 0 ? turnSpeed : 0.0F);
        updateAutoLanding((int) Math.signum(forward), (int) Math.signum(turn));
        float upward = rising ? 1.0F : (sinking ? -1.0F : 0.0F);
        if (autoLanding && !rising && !sinking)
            upward = isNearLandingSurface() ? -AUTO_LAND_FINAL_SPEED : -1.0F;

        if (getElectricity() <= 0) {
            // Out of power: no driving or turning; it can only float up in water or sink on land.
            forward = 0.0F;
            turn = 0.0F;
            upward = isInWater() ? Math.max(upward, 0.0F) : Math.min(upward, 0.0F);
        }
        if (isAboveWater())
            upward /= 25;

        float speed = speedMultiplier();
        forward *= speed;
        turn *= speed;
        upward *= speed;

        deltaRotation += turn;
        setYRot(getYRot() + deltaRotation);
        float yRotRad = getYRot() * Mth.DEG_TO_RAD;
        setDeltaMovement(getDeltaMovement().add(Mth.sin(-yRotRad) * forward, upward, Mth.cos(yRotRad) * forward));
    }

    /** Auto-landing: descend at sinking speed until the base touches ground, water or lava (see hasLanded). */
    public void setAutoLanding(boolean autoLanding) {
        this.autoLanding = autoLanding;
        autoLandingStarting = autoLanding;
    }

    /**
     * Ends auto-landing when the base touches down, or when the driver presses Rise, Sink, or a driving or turning key
     * that wasn't already held when auto-landing started. A key held at the start counts again once it's let go.
     */
    private void updateAutoLanding(int forward, int turn) {
        if (!autoLanding)
            return;
        if (autoLandingStarting) {
            heldForward = forward;
            heldTurn = turn;
            autoLandingStarting = false;
        }
        if (forward == 0)
            heldForward = 0;
        if (turn == 0)
            heldTurn = 0;
        boolean steered = (forward != 0 && forward != heldForward) || (turn != 0 && turn != heldTurn);
        if (rising || sinking || steered || hasLanded()) {
            autoLanding = false;
            autoLandingEndedByLanding = !rising && !sinking && !steered;
        }
    }

    public boolean isAutoLanding() {
        return autoLanding;
    }

    /** Whether the last auto-landing ended by touching down (rather than by Rise or Sink). */
    public boolean didAutoLandingTouchDown() {
        return autoLandingEndedByLanding;
    }

    /**
     * Something to land on within {@link #AUTO_LAND_SLOWDOWN_DISTANCE} blocks below: solid ground or another solid
     * entity, or water or lava under the base's middle. Auto-landing slows down for the last stretch so it doesn't
     * plunge into water.
     */
    private boolean isNearLandingSurface() {
        if (!level().noCollision(this, getBoundingBox().move(0.0, -AUTO_LAND_SLOWDOWN_DISTANCE, 0.0)))
            return true;
        for (double d = 0.25; d <= AUTO_LAND_SLOWDOWN_DISTANCE; d += 0.25) {
            if (!level().getFluidState(BlockPos.containing(getX(), getY() - d, getZ())).isEmpty())
                return true;
        }
        return false;
    }

    /** The base touches something that isn't air below or around it: solid ground, water or lava. */
    private boolean hasLanded() {
        return isResting() || isInWater() || isInLava();
    }

    public void setRising(boolean rising) {
        this.rising = rising;
    }

    public void setSinking(boolean sinking) {
        this.sinking = sinking;
    }

    /**
     * Whether a player may get off by sneaking: the base rests on the ground or floats at the water surface, and it is
     * neither in lava nor under water. On the bottom of a lake or a lava pool a passenger would otherwise be put out
     * into the water or lava, where they're no longer protected.
     */
    public boolean isSafeToDismount() {
        if (isInLava() || isWaterAbove())
            return false;
        return isResting() || isAboveWater();
    }

    /**
     * Standing on the ground (or another solid entity). Checks directly below the base instead of only trusting
     * onGround(), which isn't updated until the base moves; a freshly placed base would otherwise not count.
     */
    public boolean isResting() {
        return onGround() || !level().noCollision(this, getBoundingBox().move(0.0, -0.05, 0.0));
    }

    /** Water 1.5 blocks above the base's bottom: it is resting under water rather than at the surface. */
    private boolean isWaterAbove() {
        return level().getFluidState(BlockPos.containing(position().add(0, 1.5, 0))).is(FluidTags.WATER);
    }

    /** Floating at the surface: water (including waterlogged blocks) at the base, and open space without water above. */
    private boolean isAboveWater() {
        Vec3 pos = position();
        BlockPos at = BlockPos.containing(pos);
        BlockPos above = BlockPos.containing(pos.add(0, 1.5, 0));
        return level().getFluidState(at).is(FluidTags.WATER)
                && !level().getFluidState(above).is(FluidTags.WATER)
                && level().getBlockState(above).getCollisionShape(level(), above).isEmpty();
    }

    @Override
    protected InterpolationHandler createInterpolationHandler() {
        return LinearInterpolationHandler.create(this, INTERPOLATION_STEPS);
    }

    // Same-dimension teleports (commands, portals within a dimension) don't cost electricity.
    @Override
    public void teleportSetPosition(PositionMoveRotation currentValues, PositionMoveRotation destination, Set<Relative> relatives) {
        super.teleportSetPosition(currentValues, destination, relatives);
        lastChargedPosition = null;
    }

    @Override
    public void teleportTo(double x, double y, double z) {
        super.teleportTo(x, y, z);
        lastChargedPosition = null;
    }

    // Keeps the server from kicking the driver for "floating a vehicle too long".
    @Override
    public boolean isFlyingVehicle() {
        return true;
    }

    @Override
    public float maxUpStep() {
        return 0.9999F;
    }

    // ---- Passengers --------------------------------------------------------------------------------------------

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (passenger.getVehicle() == this)
            return false;
        boolean isPlayer = passenger instanceof Player;
        long sameKind = getPassengers().stream().filter(p -> (p instanceof Player) == isPlayer).count();
        int capacity = isPlayer ? FbConfig.MAX_PLAYER_PASSENGERS.getAsInt() : FbConfig.MAX_OTHER_PASSENGERS.getAsInt();
        return sameKind < capacity;
    }

    /** The passenger's seat number among passengers of its kind (players or other mobs), in boarding order. */
    private int seatIndex(Entity passenger) {
        boolean isPlayer = passenger instanceof Player;
        int index = 0;
        for (Entity other : getPassengers()) {
            if (other == passenger)
                break;
            if ((other instanceof Player) == isPlayer)
                ++index;
        }
        return index;
    }

    /**
     * The way a passenger's seat faces, in degrees: the driver's seat forwards, the other players' seats towards the
     * side window next to them, and the mobs' places along the bus, the front pair forwards and the back pair backwards.
     */
    private float seatFacing(Entity passenger) {
        int index = seatIndex(passenger);
        if (!(passenger instanceof Player))
            return getYRot() + (index < FORWARD_FACING_MOBS ? 0.0F : 180.0F);
        double side = index < PASSENGER_PLAYER_OFFSETS.length ? PASSENGER_PLAYER_OFFSETS[index].z : 0.0;
        return getYRot() + 90.0F * (float) Math.signum(side);
    }

    private static boolean isLocalPlayer(Entity entity) {
        return entity instanceof Player player && player.isLocalPlayer();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, net.minecraft.world.entity.EntityDimensions dimensions, float scale) {
        Vec3[] offsets = passenger instanceof Player ? PASSENGER_PLAYER_OFFSETS : PASSENGER_OTHER_OFFSETS;
        int index = seatIndex(passenger);
        Vec3 feet = index < offsets.length ? offsets[index] : new Vec3(0.0, getBbHeight(), 0.0);
        // The game subtracts the passenger's own attachment point, so add it back to place the passenger's feet at `feet`.
        double y = feet.y + passenger.getVehicleAttachmentPoint(this).y;
        return new Vec3(feet.x, y, feet.z).yRot(-getYRot() * Mth.DEG_TO_RAD - Mth.HALF_PI);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction moveFunction) {
        super.positionRider(passenger, moveFunction);
        // Passengers don't drown in water or keep burning in lava (fire damage is blocked in FbCommonEvents).
        if (isInWater())
            passenger.setAirSupply(passenger.getMaxAirSupply());
        if (passenger.isOnFire())
            passenger.clearFire();
        if (!(passenger instanceof Player)) {
            float facing = seatFacing(passenger);
            passenger.setYRot(facing);
            passenger.setYHeadRot(facing);
            passenger.setYBodyRot(facing);
            return;
        }
        if (seatIndex(passenger) == 0) {
            passenger.setYRot(passenger.getYRot() + deltaRotation);
            passenger.setYHeadRot(passenger.getYHeadRot() + deltaRotation);
            if (isLocalPlayer(passenger))
                lastWindowFacing = null;
        } else if (isLocalPlayer(passenger)) {
            turnViewWithWindow(passenger);
        }
        clampRotation(passenger);
    }

    /**
     * Turns the local player's view to the window when they sit down next to it, then along with the window whenever the
     * base turns or they move to another window seat. Each player's own client decides where they look, so this only
     * runs there. It compares with the last facing rather than reacting to boarding, because the client removes and
     * re-adds all passengers whenever anyone gets on or off.
     */
    private void turnViewWithWindow(Entity passenger) {
        float facing = seatFacing(passenger);
        if (lastWindowFacing == null) {
            passenger.setYRot(facing);
            passenger.yRotO = facing;
        } else {
            passenger.setYRot(passenger.getYRot() + Mth.wrapDegrees(facing - lastWindowFacing));
        }
        lastWindowFacing = facing;
    }

    @Override
    public void onPassengerTurned(Entity passenger) {
        if (passenger instanceof Player)
            clampRotation(passenger);
    }

    /** Keeps players facing roughly the way their seat faces, like a boat does. */
    private void clampRotation(Entity passenger) {
        float facing = seatFacing(passenger);
        passenger.setYBodyRot(facing);
        float delta = Mth.wrapDegrees(passenger.getYRot() - facing);
        float clamped = Mth.clamp(delta, -105.0F, 105.0F);
        passenger.yRotO += clamped - delta;
        passenger.setYRot(passenger.getYRot() + clamped - delta);
        passenger.setYHeadRot(passenger.getYRot());
    }

    /**
     * Where a passenger is put when getting off: the first safe spot just outside the base. It looks at the base's
     * bottom level all around first, then one block lower, then higher up to the base's top. At each level it tries
     * the passenger's right and left sides first, then the corners, behind and ahead (vanilla's order). A safe spot has room for the
     * passenger, a floor to stand on, and nothing dangerous such as lava or fire. If the base floats on open water,
     * the passenger is put in the water beside it instead. If nothing fits, the passenger goes on top of the base,
     * or stays where it is when even that is blocked.
     */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        AABB box = getBoundingBox();
        // Far enough from the centre that the passenger's box is just clear of the base's box.
        double distance = (getBbWidth() + passenger.getBbWidth()) / 2.0 + 0.05;
        int bottom = Mth.floor(box.minY);
        int top = Mth.floor(box.maxY);
        int[][] offsets = DismountHelper.offsetsForDirection(passenger.getDirection());

        // Ground level in every direction first, then one block lower, then climbing up to the base's top.
        List<Integer> heights = new java.util.ArrayList<>(List.of(bottom, bottom - 1));
        for (int y = bottom + 1; y <= top; ++y)
            heights.add(y);
        for (int y : heights) {
            for (int[] offset : offsets) {
                double x = getX() + offset[0] * distance;
                double z = getZ() + offset[1] * distance;
                Vec3 spot = findDismountSpot(passenger, BlockPos.containing(x, y, z), x, z);
                if (spot != null)
                    return spot;
            }
        }

        // Floating on open water with no floor anywhere nearby: swim off beside the base.
        for (int[] offset : offsets) {
            Vec3 spot = new Vec3(getX() + offset[0] * distance, box.minY, getZ() + offset[1] * distance);
            if (level().getFluidState(BlockPos.containing(spot)).is(FluidTags.WATER) && fitsAt(passenger, spot))
                return spot;
        }

        // Nowhere beside the base: on top of it if there's room, otherwise stay put rather than end up inside blocks.
        Vec3 onTop = super.getDismountLocationForPassenger(passenger);
        return fitsAt(passenger, onTop) ? onTop : passenger.position();
    }

    private @Nullable Vec3 findDismountSpot(LivingEntity passenger, BlockPos pos, double x, double z) {
        Vec3 floor = DismountHelper.findSafeDismountLocation(passenger.getType(), level(), pos, true);
        if (floor == null)
            return null;
        Vec3 spot = new Vec3(x, floor.y, z);
        return fitsAt(passenger, spot) ? spot : null;
    }

    /** True if the passenger fits at {@code spot} in one of its dismount poses; sets that pose. */
    private boolean fitsAt(LivingEntity passenger, Vec3 spot) {
        for (Pose pose : passenger.getDismountPoses()) {
            if (DismountHelper.canDismountTo(level(), spot, passenger, pose)) {
                passenger.setPose(pose);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canBeRiddenUnderFluidType(FluidType type, Entity rider) {
        return true;
    }

    // ---- Interaction and damage --------------------------------------------------------------------------------

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        if (player.isSecondaryUseActive()) {
            // Sneak + use opens the control panel on the fuel chest.
            if (player instanceof ServerPlayer serverPlayer)
                openPanel(serverPlayer, FbPanelMenu.FUEL_CHEST);
            return InteractionResult.SUCCESS;
        }
        if (!level().isClientSide())
            return player.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.FAIL;
        return player.getRootVehicle() == getRootVehicle() ? InteractionResult.FAIL : InteractionResult.SUCCESS;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (isRemoved() || !canBeShrunkBy(source))
            return false;
        // Anyone on board would be dropped where they are, perhaps high up or in lava.
        if (isVehicle()) {
            if (source.getEntity() instanceof Player player)
                player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.shrink.occupied"));
            return false;
        }
        if (level.getGameRules().get(GameRules.ENTITY_DROPS))
            dropAsItem(level);
        discard();
        return true;
    }

    /** Only a player who isn't on board, holding a shrink ray in the main hand, can break a base, and only an empty one. */
    private boolean canBeShrunkBy(DamageSource source) {
        if (!(source.getEntity() instanceof Player player))
            return false;
        if (player.isPassengerOfSameVehicle(this))
            return false;
        return player.getMainHandItem().is(FbItems.SHRINK_RAY.get());
    }

    private void dropAsItem(ServerLevel level) {
        ItemStack stack = new ItemStack(FbItems.FB.get());
        stack.set(FbDataComponents.STORED_BASE.get(), CustomData.of(saveContents()));
        spawnAtLocation(level, stack);
    }

    @Override
    public void push(Entity entity) {
        if (entity instanceof FbEntity) {
            if (entity.getBoundingBox().minY < getBoundingBox().maxY)
                super.push(entity);
        } else if (entity.getBoundingBox().minY <= getBoundingBox().minY) {
            super.push(entity);
        }
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return true;
    }

    /** Explosions don't push or damage a base, so its own rockets can go off close by. */
    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource damageSource) {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(FbItems.FB.get());
    }

    // ---- Saving ------------------------------------------------------------------------------------------------

    /** Restores electricity and chest contents saved in an item dropped by a broken base. */
    public void initFromItemStack(ItemStack stack) {
        CustomData data = stack.get(FbDataComponents.STORED_BASE.get());
        if (data != null)
            loadContents(data.copyTag());
    }

    private CompoundTag saveContents() {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, registryAccess());
            addAdditionalSaveData(output);
            return output.buildResult();
        }
    }

    private void loadContents(CompoundTag tag) {
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(problemPath(), LOGGER)) {
            readAdditionalSaveData(TagValueInput.create(reporter, registryAccess(), tag));
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        setElectricity(input.getFloatOr(NBT_KEY_ELECTRICITY, 0.0F));
        fuelInventory.load(input.childOrEmpty(NBT_KEY_FUEL_INVENTORY));
        rocketInventory.load(input.childOrEmpty(NBT_KEY_ROCKET_INVENTORY));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putFloat(NBT_KEY_ELECTRICITY, getElectricity());
        fuelInventory.save(output.child(NBT_KEY_FUEL_INVENTORY));
        rocketInventory.save(output.child(NBT_KEY_ROCKET_INVENTORY));
    }

    // ---- Helpers -----------------------------------------------------------------------------------------------

    private static double preventSmallAbsValue(double value) {
        return isSmallAbsValue(value) ? 0.0 : value;
    }

    private static boolean isSmallAbsValue(double value) {
        return Math.abs(value) <= 1e-6;
    }
}
