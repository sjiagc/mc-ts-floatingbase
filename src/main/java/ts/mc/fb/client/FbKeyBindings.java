package ts.mc.fb.client;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.network.FbNetwork;
import ts.mc.fb.entity.FbEntity;

/**
 * Floating base controls, listed under "Floating Base" in Options > Controls > Key Binds:
 * Space rises, Ctrl+L starts or stops auto-landing, Ctrl+I toggles immersive view, Ctrl+P opens the control panel,
 * Ctrl + left click fires a rocket, Ctrl + right button held zooms in (see FbAiming). Sinking is on the vanilla Sneak key (see FbClientEvents).
 */
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbKeyBindings {
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "fb"));

    /**
     * Only active on a base with an FB Sight in the main hand. Ctrl is also vanilla's Sprint key, so a Ctrl + click binding
     * that's active everywhere would take the clicks of players sprinting on foot.
     */
    private static final IKeyConflictContext WITH_SIGHT = new IKeyConflictContext() {
        @Override
        public boolean isActive() {
            return KeyConflictContext.IN_GAME.isActive() && FbClientState.canFireRockets();
        }

        @Override
        public boolean conflicts(IKeyConflictContext other) {
            return other == this || other == KeyConflictContext.IN_GAME;
        }
    };

    private static final List<KeyAction> KEY_ACTIONS = List.of(
            new KeyAction(new KeyMapping("key.ts_floatingbase.rise", KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_SPACE, CATEGORY),
                    isDown -> withRiddenBase(base -> base.setRising(isDown))),
            new KeyAction(new KeyMapping("key.ts_floatingbase.immersive", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_I, CATEGORY),
                    isDown -> {
                        if (isDown && FbClientState.isPlayerRidingFb())
                            FbClientState.setImmersive(!FbClientState.isImmersive());
                    }),
            new KeyAction(new KeyMapping("key.ts_floatingbase.panel", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_P, CATEGORY),
                    isDown -> {
                        if (isDown && FbClientState.isPlayerRidingFb())
                            ClientPacketDistributor.sendToServer(new FbNetwork.OpenPanel());
                    }),
            // With Ctrl held, NeoForge gives the L press only to this binding, so it doesn't also open Advancements (L).
            new KeyAction(new KeyMapping("key.ts_floatingbase.auto_landing", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_L, CATEGORY),
                    isDown -> withDrivenBase(base -> {
                        if (isDown) {
                            base.setAutoLanding(!base.isAutoLanding());
                            wasAutoLanding = base.isAutoLanding();
                            Minecraft.getInstance().player.sendOverlayMessage(Component.translatable(
                                    base.isAutoLanding() ? "message.ts_floatingbase.auto_land.start" : "message.ts_floatingbase.auto_land.cancelled"));
                        }
                    })));

    /**
     * Ctrl + left click fires a rocket. With Ctrl held, NeoForge gives the click only to this binding, not to vanilla's
     * attack, so it doesn't also hit or break what you're looking at. Clicks are counted rather than polled, so a
     * click shorter than a tick still counts.
     */
    private static final KeyMapping FIRE_ROCKET = new KeyMapping("key.ts_floatingbase.fire_rocket", WITH_SIGHT,
            KeyModifier.CONTROL, InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_LEFT, CATEGORY);

    /** Held to zoom in while aiming. Like the left click, vanilla doesn't get the right click while Ctrl is held. */
    private static final KeyMapping ZOOM = new KeyMapping("key.ts_floatingbase.zoom", WITH_SIGHT,
            KeyModifier.CONTROL, InputConstants.Type.MOUSE, InputConstants.MOUSE_BUTTON_RIGHT, CATEGORY);

    // The driven base's auto-landing state last tick, to report when it finishes by itself.
    private static boolean wasAutoLanding;

    private FbKeyBindings() {
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        KEY_ACTIONS.forEach(action -> event.register(action.keyMapping));
        event.register(FIRE_ROCKET);
        event.register(ZOOM);
    }

    static boolean isZoomDown() {
        return ZOOM.isDown();
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null)
            return;
        KEY_ACTIONS.forEach(KeyAction::update);
        // Off the base or without the sight, the binding is inactive and misses the button's release, so it would still be
        // down the next time it's active.
        if (!FbClientState.canFireRockets())
            ZOOM.setDown(false);
        while (FIRE_ROCKET.consumeClick()) {
            if (FbClientState.canFireRockets())
                ClientPacketDistributor.sendToServer(new FbNetwork.FireRocket());
        }
        FbEntity base = FbClientState.getRiddenBase();
        boolean autoLanding = base != null && base.isAutoLanding();
        if (wasAutoLanding && !autoLanding && base != null)
            mc.player.sendOverlayMessage(Component.translatable(base.didAutoLandingTouchDown()
                    ? "message.ts_floatingbase.auto_land.done" : "message.ts_floatingbase.auto_land.cancelled"));
        wasAutoLanding = autoLanding;
    }

    /** Runs the action on the base the local player is driving (not just riding). */
    private static void withDrivenBase(java.util.function.Consumer<FbEntity> action) {
        FbEntity base = FbClientState.getRiddenBase();
        if (base != null && base.getControllingPassenger() == Minecraft.getInstance().player)
            action.accept(base);
    }

    private static void withRiddenBase(java.util.function.Consumer<FbEntity> action) {
        FbEntity base = FbClientState.getRiddenBase();
        if (base != null)
            action.accept(base);
    }

    /** Calls its handler whenever the key goes down or comes up. */
    private static final class KeyAction {
        private final KeyMapping keyMapping;
        private final java.util.function.Consumer<Boolean> onChanged;
        private boolean wasDown;

        KeyAction(KeyMapping keyMapping, java.util.function.Consumer<Boolean> onChanged) {
            this.keyMapping = keyMapping;
            this.onChanged = onChanged;
        }

        void update() {
            boolean isDown = keyMapping.isDown();
            if (isDown != wasDown) {
                wasDown = isDown;
                onChanged.accept(isDown);
            }
        }
    }
}
