package ts.mc.fb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import ts.mc.fb.FloatingBase;

/**
 * Aiming rockets: while a player on a base with an FB Sight in the main hand holds Ctrl in first person, the crosshair changes, and holding the zoom button
 * (right mouse button) as well magnifies the view.
 */
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbAiming {
    /** How many times larger things look when zoomed in. */
    private static final double ZOOM = 4.0;
    private static final Identifier CROSSHAIR = Identifier.fromNamespaceAndPath(FloatingBase.ITEM_NAMESPACE, "hud/aim_crosshair");
    // Odd, like vanilla's 15, so that both have their middle on the same pixel.
    private static final int CROSSHAIR_SIZE = 21;

    private FbAiming() {
    }

    public static boolean isAiming() {
        Minecraft mc = Minecraft.getInstance();
        return mc.hasControlDown() && mc.gui.screen() == null && mc.options.getCameraType().isFirstPerson()
                && FbClientState.canFireRockets();
    }

    public static boolean isZooming() {
        return FbKeyBindings.isZoomDown() && isAiming();
    }

    @SubscribeEvent
    static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.wrapLayer(VanillaGuiLayers.CROSSHAIR, vanilla -> (graphics, deltaTracker) -> {
            if (!isAiming()) {
                vanilla.render(graphics, deltaTracker);
                return;
            }
            // Vanilla checks this in its own layer.
            if (Minecraft.getInstance().gui.hud.isHidden())
                return;
            graphics.nextStratum();
            // Like vanilla's crosshair, this inverts the colours behind it, so it shows on any background.
            graphics.blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR, (graphics.guiWidth() - CROSSHAIR_SIZE) / 2,
                    (graphics.guiHeight() - CROSSHAIR_SIZE) / 2, CROSSHAIR_SIZE, CROSSHAIR_SIZE);
        });
    }

    /**
     * Vanilla moves the field of view to this modifier over a few ticks, so zooming is smooth. It doesn't affect the held
     * item. Magnification goes by the tangent of half the angle, not by the angle itself.
     */
    @SubscribeEvent
    static void onComputeFovModifier(ComputeFovModifierEvent event) {
        if (event.getPlayer() != Minecraft.getInstance().player || !isZooming())
            return;
        double setting = Minecraft.getInstance().options.fov().get();
        double halfAngle = Math.toRadians(setting * event.getNewFovModifier() / 2.0);
        double zoomed = 2.0 * Math.toDegrees(Math.atan(Math.tan(halfAngle) / ZOOM));
        event.setNewFovModifier((float) (zoomed / setting));
    }

    /** Turns the view more slowly when zoomed in, by the same factor, so the mouse feels the same on the screen. */
    @SubscribeEvent
    static void onCalculatePlayerTurn(CalculatePlayerTurnEvent event) {
        if (!isZooming())
            return;
        // Vanilla turns by (sensitivity * 0.6 + 0.2) cubed.
        double factor = (event.getMouseSensitivity() * 0.6 + 0.2) / Math.cbrt(ZOOM);
        event.setMouseSensitivity((factor - 0.2) / 0.6);
    }
}
