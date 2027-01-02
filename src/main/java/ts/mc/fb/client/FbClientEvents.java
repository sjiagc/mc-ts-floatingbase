package ts.mc.fb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.network.chat.Component;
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

    // A press of Sneak this long sinks the base. Only a shorter one, a tap, gets the driver off.
    private static final int HOLD_TICKS = 10;
    // How long after sinking or landing a tap doesn't get the driver off yet.
    private static final int LOCK_TICKS = 40;

    // True while the driver's current Sneak press is being used to sink, until Sneak is let go.
    private static boolean sneakSinking;
    // Ticks the driver has held Sneak where they could get off, without sinking yet.
    private static int holdTicks;
    // Ticks until a tap gets the driver off again.
    private static int lockTicks;
    // What lockTicks was when the driver pressed Sneak.
    private static int lockTicksAtPress;

    /**
     * Sneak on a base.
     * - The driver holds it to sink: at once in the air, under water or in lava, and after half a second at the water
     *   surface. On the ground, holding it does nothing.
     * - The driver taps it to get off, on the ground or at the water surface, but not within 2 seconds of sinking or
     *   landing: short presses on the way down would otherwise throw them off as soon as the base has landed.
     * - Passengers get off as usual, where it's safe. Elsewhere Sneak does nothing for them.
     */
    @SubscribeEvent
    static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        if (!(event.getEntity().getRootVehicle() instanceof FbEntity base)) {
            sneakSinking = false;
            holdTicks = 0;
            lockTicks = 0;
            return;
        }
        ClientInput input = event.getInput();
        Input keys = input.keyPresses;
        boolean driver = base.getControllingPassenger() == event.getEntity();
        boolean safe = base.isSafeToDismount();
        if (!safe || sneakSinking && !base.isResting())
            lockTicks = LOCK_TICKS;
        else if (lockTicks > 0)
            --lockTicks;

        if (!driver || !keys.shift()) {
            // The press itself was held back, so getting off is sent as a request.
            if (driver && safe && holdTicks > 0 && !sneakSinking && Minecraft.getInstance().gui.screen() == null)
                getOff();
            sneakSinking = false;
            holdTicks = 0;
        } else if (!safe) {
            sneakSinking = true;
        } else if (!sneakSinking) {
            if (holdTicks == 0)
                lockTicksAtPress = lockTicks;
            if (++holdTicks >= HOLD_TICKS) {
                sneakSinking = true;
                if (base.isResting())
                    showMessage(Component.translatable("message.ts_floatingbase.get_off.tap"));
            }
        }
        if (driver)
            base.setSinking(sneakSinking);
        if (keys.shift() && (driver || !safe))
            input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, keys.sprint());
    }

    private static void getOff() {
        if (lockTicksAtPress > 0)
            showMessage(Component.translatable("message.ts_floatingbase.get_off.wait"));
        else
            ClientPacketDistributor.sendToServer(new FbNetwork.GetOff());
    }

    private static void showMessage(Component message) {
        Minecraft.getInstance().player.sendOverlayMessage(message);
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
