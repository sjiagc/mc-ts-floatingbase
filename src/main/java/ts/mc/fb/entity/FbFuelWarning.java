package ts.mc.fb.entity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Warns above the hotbar when a base has {@link #LOW_FUEL} FB Fuel or fewer: a player who becomes its driver, by boarding or
 * by moving up when the driver leaves, and everyone on board each time it burns fuel. Everyone on board is also warned when it
 * has no fuel and electricity falls to {@link #LOW_ELECTRICITY}, and every {@link #REPEAT_TICKS} while it's using electricity.
 * Server only, one per base, not saved.
 */
final class FbFuelWarning {
    static final int LOW_FUEL = 10;
    /** With no fuel left, the warning turns red at this much electricity or less. */
    static final float LOW_ELECTRICITY = 500.0F;
    /** 10 seconds. */
    private static final int REPEAT_TICKS = 10 * 20;
    // Vanilla shows "Press Shift to dismount" in the same place for 3 seconds after boarding.
    private static final int BOARDING_DELAY_TICKS = 3 * 20;

    private final FbEntity base;
    private @Nullable Player driver;
    // When to warn the driver, or -1.
    private long warnDriverAt = -1;
    // Players who boarded within the boarding delay, and when that delay ends for each.
    private final Map<UUID, Long> boarding = new HashMap<>();
    private boolean wasRunningOut;
    private float lastElectricity;
    private long lastWarnedAt;

    FbFuelWarning(FbEntity base) {
        this.base = base;
    }

    void onPlayerBoarded(Player player) {
        boarding.put(player.getUUID(), base.level().getGameTime() + BOARDING_DELAY_TICKS);
    }

    /** The base has just burned fuel. */
    void onFuelBurned() {
        warnEveryone();
    }

    private void warnEveryone() {
        for (Entity passenger : base.getPassengers()) {
            if (passenger instanceof Player player)
                warnIfLow(player);
        }
    }

    private boolean isRunningOut() {
        return base.getElectricity() <= LOW_ELECTRICITY && base.countFuel() == 0;
    }

    /** Looks for a new driver, for the base starting to run out of power, and for a repeat that's due. */
    void tick() {
        long now = base.level().getGameTime();
        boarding.values().removeIf(end -> now >= end);
        Player current = base.getControllingPassenger() instanceof Player player ? player : null;
        if (current != driver) {
            driver = current;
            // Right after boarding, the message would be hidden behind vanilla's.
            warnDriverAt = current == null ? -1 : boarding.getOrDefault(current.getUUID(), now);
        }
        if (driver != null && warnDriverAt >= 0 && now >= warnDriverAt) {
            warnDriverAt = -1;
            warnIfLow(driver);
        }
        boolean runningOut = isRunningOut();
        boolean usingElectricity = base.getElectricity() < lastElectricity;
        // While the driver's own warning is waiting, a repeat would only be hidden, or shown twice in a row.
        boolean repeat = usingElectricity && now - lastWarnedAt >= REPEAT_TICKS && warnDriverAt < 0;
        if (runningOut && !wasRunningOut || repeat)
            warnEveryone();
        wasRunningOut = runningOut;
        lastElectricity = base.getElectricity();
    }

    private void warnIfLow(Player player) {
        int fuel = base.countFuel();
        if (fuel > LOW_FUEL)
            return;
        lastWarnedAt = base.level().getGameTime();
        player.sendOverlayMessage(isRunningOut()
                ? Component.translatable("message.ts_floatingbase.fuel.empty", (int) base.getElectricity())
                        .withStyle(ChatFormatting.RED)
                : Component.translatable("message.ts_floatingbase.fuel.low", fuel).withStyle(ChatFormatting.YELLOW));
    }
}
