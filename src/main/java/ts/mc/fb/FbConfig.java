package ts.mc.fb;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Gameplay settings, saved in config/ts_floatingbase-synced.toml. A copy in a world's syncedconfig folder overrides it
 * for that world. The server sends its values to players when they join. Also editable from Mods > TS Floating Base > Config.
 */
public final class FbConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue FUEL_ELECTRICITY = BUILDER
            .comment("Electricity produced by burning one Floating Base Fuel.")
            .defineInRange("fuelElectricity", 500, 1, 1_000_000);

    public static final ModConfigSpec.IntValue FUEL_BURN_BATCH = BUILDER
            .comment("Maximum number of fuel items burned at once when the base recharges.")
            .defineInRange("fuelBurnBatch", 4, 1, 64);

    public static final ModConfigSpec.IntValue RECHARGE_BELOW = BUILDER
            .comment("The base burns fuel whenever its electricity falls below this level.")
            .defineInRange("rechargeBelow", 100, 0, 1_000_000);

    public static final ModConfigSpec.DoubleValue TURN_SPEED = BUILDER
            .comment("How fast the base turns while A or D is held, in degrees per tick.")
            .defineInRange("turnSpeed", 3.0, 0.0, 45.0);

    public static final ModConfigSpec.IntValue MAX_PLAYER_PASSENGERS = BUILDER
            .comment("Maximum number of players on one base.")
            .defineInRange("maxPlayerPassengers", 5, 1, 5);

    public static final ModConfigSpec.IntValue MAX_OTHER_PASSENGERS = BUILDER
            .comment("Maximum number of non-player mobs on one base.")
            .defineInRange("maxOtherPassengers", 4, 0, 4);

    public static final ModConfigSpec.IntValue GAUGE_FULL = BUILDER
            .comment("Electricity shown as a full gauge on the control panel. More than this still shows as full.")
            .defineInRange("gaugeFull", 2000, 1, 1_000_000);

    public static final ModConfigSpec.IntValue ROCKET_CLEARANCE = BUILDER
            .comment("The base only fires rockets with no solid block closer than this many blocks on the side the player aims at. 0 turns this off.")
            .defineInRange("rocketClearance", 8, 0, 16);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FbConfig() {
    }
}
