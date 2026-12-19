package ts.mc.fb;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.setup.FbEntities;

@EventBusSubscriber(modid = FloatingBase.MODID)
public final class FbCommonEvents {

    /** Lets hoppers, droppers and pipe mods reach a base's chests. */
    @SubscribeEvent
    static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(Capabilities.Item.ENTITY, FbEntities.BASE.get(), (base, context) -> base.getItemHandler());
        event.registerEntity(Capabilities.Item.ENTITY_AUTOMATION, FbEntities.BASE.get(), (base, side) -> base.getItemHandler());
    }

    private FbCommonEvents() {
    }

    /**
     * On the server, refuses a player's request to sneak off a base that is in the air or under water.
     * Every other dismount still goes through: the base being removed, the player dying, teleporting or leaving.
     */
    @SubscribeEvent
    static void onMount(EntityMountEvent event) {
        if (event.getLevel().isClientSide() || !event.isDismounting())
            return;
        if (!(event.getEntityBeingMounted() instanceof FbEntity base) || !(event.getEntityMounting() instanceof Player player))
            return;
        if (base.isRemoved() || !player.isAlive() || player.isRemoved() || !player.isShiftKeyDown())
            return;
        if (!base.isSafeToDismount())
            event.setCanceled(true);
    }
}
