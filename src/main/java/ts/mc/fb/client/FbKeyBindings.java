package ts.mc.fb.client;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.network.FbNetwork;
import ts.mc.fb.entity.FbEntity;

/**
 * Floating base controls, listed under "Floating Base" in Options > Controls > Key Binds:
 * Space rises, C sinks, Ctrl+I toggles immersive view, Ctrl+P opens the control panel.
 */
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbKeyBindings {
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "fb"));

    private static final List<KeyAction> KEY_ACTIONS = List.of(
            new KeyAction(new KeyMapping("key.floatingbase.rise", KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_SPACE, CATEGORY),
                    isDown -> withRiddenBase(base -> base.setRising(isDown))),
            new KeyAction(new KeyMapping("key.floatingbase.sink", KeyConflictContext.IN_GAME,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_C, CATEGORY),
                    isDown -> withRiddenBase(base -> base.setSinking(isDown))),
            new KeyAction(new KeyMapping("key.floatingbase.immersive", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_I, CATEGORY),
                    isDown -> {
                        if (isDown && FbClientState.isPlayerRidingFb())
                            FbClientState.setImmersive(!FbClientState.isImmersive());
                    }),
            new KeyAction(new KeyMapping("key.floatingbase.panel", KeyConflictContext.IN_GAME, KeyModifier.CONTROL,
                    InputConstants.Type.KEYBOARD, InputConstants.KEY_P, CATEGORY),
                    isDown -> {
                        if (isDown && FbClientState.isPlayerRidingFb())
                            ClientPacketDistributor.sendToServer(new FbNetwork.OpenPanel());
                    }));

    private FbKeyBindings() {
    }

    @SubscribeEvent
    static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        KEY_ACTIONS.forEach(action -> event.register(action.keyMapping));
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null)
            return;
        KEY_ACTIONS.forEach(KeyAction::update);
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
