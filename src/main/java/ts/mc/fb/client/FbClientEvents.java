package ts.mc.fb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.network.FbNetwork;

@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbClientEvents {

    private FbClientEvents() {
    }

    // How long the driver must hold Sneak at the water surface to dive; a shorter tap gets them off.
    private static final int DIVE_HOLD_TICKS = 10;

    // True while the driver's current Sneak press is being used to sink, until Sneak is let go.
    private static boolean sneakSinking;
    // Ticks the driver has held Sneak at the water surface without diving yet.
    private static int surfaceHoldTicks;

    /**
     * Sneak on a base.
     * - On the ground, Sneak gets the player off as usual.
     * - At the water surface, passengers get off as usual. The driver taps Sneak to get off, or holds it for half a
     *   second to dive.
     * - In the air, under water or in lava, Sneak never gets anyone off; for the driver, holding it sinks the base.
     * A Sneak press used for sinking doesn't get the driver off when the base lands; they let go and press it again.
     */
    @SubscribeEvent
    static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        if (!(event.getEntity().getRootVehicle() instanceof FbEntity base)) {
            sneakSinking = false;
            surfaceHoldTicks = 0;
            return;
        }
        ClientInput input = event.getInput();
        Input keys = input.keyPresses;
        boolean driver = base.getControllingPassenger() == event.getEntity();
        boolean safe = base.isSafeToDismount();
        boolean atSurface = driver && safe && !base.isResting();
        if (!keys.shift()) {
            // A short tap at the surface: get off. Sent as a request, since the Sneak press itself was held back.
            if (surfaceHoldTicks > 0 && !sneakSinking)
                ClientPacketDistributor.sendToServer(new FbNetwork.GetOff());
            sneakSinking = false;
            surfaceHoldTicks = 0;
        } else if (driver && !safe) {
            sneakSinking = true;
        } else if (atSurface && !sneakSinking && ++surfaceHoldTicks >= DIVE_HOLD_TICKS) {
            sneakSinking = true;
        }
        if (driver)
            base.setSinking(sneakSinking);
        if (keys.shift() && (sneakSinking || !safe || atSurface))
            input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, keys.sprint());
    }

    /** Hides the air bubbles on a base: they would always be full, since passengers don't run out of air. */
    @SubscribeEvent
    static void onRenderGuiLayer(RenderGuiLayerEvent.Pre event) {
        if (event.getName().equals(VanillaGuiLayers.AIR_LEVEL) && FbClientState.isPlayerRidingFb())
            event.setCanceled(true);
    }

    /**
     * Clear view under water on a base: moves the water fog, which otherwise ends 24 to 96 blocks away, out to where
     * the render distance's own fog is.
     */
    @SubscribeEvent
    static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getType() != FogType.WATER || !FbClientState.isPlayerRidingFb())
            return;
        FogData fog = event.getFogData();
        fog.environmentalStart = fog.renderDistanceStart;
        fog.environmentalEnd = fog.renderDistanceEnd;
        fog.skyEnd = fog.renderDistanceEnd;
        fog.cloudEnd = fog.renderDistanceEnd;
    }

    /** Leaving a base turns immersive view off. */
    @SubscribeEvent
    static void onMount(EntityMountEvent event) {
        if (!event.getLevel().isClientSide())
            return;
        if (event.isDismounting() && event.getEntityMounting() == Minecraft.getInstance().player)
            FbClientState.setImmersive(false);
    }
}
