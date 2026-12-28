package ts.mc.fb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import ts.mc.fb.entity.FbEntity;

/**
 * Client-only state that isn't saved. Immersive view shows the base to its own passengers as a wireframe.
 */
public final class FbClientState {
    private static boolean immersive = false;

    private FbClientState() {
    }

    public static boolean isImmersive() {
        return immersive;
    }

    public static void setImmersive(boolean value) {
        immersive = value;
    }

    /** The base the local player is riding directly, or null. */
    public static FbEntity getRiddenBase() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof FbEntity base ? base : null;
    }

    public static boolean isPlayerRidingFb() {
        return getRiddenBase() != null;
    }

    /** Whether the local player may aim, zoom and fire (see {@link FbEntity#canFireRockets}). */
    public static boolean canFireRockets() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && FbEntity.canFireRockets(player);
    }
}
