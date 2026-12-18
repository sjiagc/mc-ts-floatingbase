package ts.mc.fb.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.world.entity.player.Input;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;

@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbClientEvents {

    private FbClientEvents() {
    }

    /** Blocks sneaking off the base while it is in the air or under water. */
    @SubscribeEvent
    static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        if (!(event.getEntity().getRootVehicle() instanceof FbEntity base) || base.isSafeToDismount())
            return;
        ClientInput input = event.getInput();
        Input keys = input.keyPresses;
        if (keys.shift())
            input.keyPresses = new Input(keys.forward(), keys.backward(), keys.left(), keys.right(), keys.jump(), false, keys.sprint());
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
