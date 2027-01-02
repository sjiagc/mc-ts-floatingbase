package ts.mc.fb;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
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

    private static boolean isPassengerOfBase(Entity entity) {
        return entity != null && entity.getVehicle() instanceof FbEntity;
    }

    /**
     * Passengers of a base, players and mobs alike, can't be hurt at all. Only damage that ignores invulnerability
     * still applies (falling into the void, /kill), so a passenger can always be rescued or removed.
     */
    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (isPassengerOfBase(event.getEntity()) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            event.setCanceled(true);
    }

    /**
     * Passengers, players and mobs alike, can't get harmful effects, such as a Warden's Darkness or an Elder
     * Guardian's Mining Fatigue. Effects they had before boarding stay. Server only: the client has to accept
     * whatever effects the server sends it.
     */
    @SubscribeEvent
    static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (!event.getEntity().level().isClientSide() && isPassengerOfBase(event.getEntity())
                && event.getEffectInstance().getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Mobs can't see passengers when looking for something to attack. */
    @SubscribeEvent
    static void onVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getLookingEntity() instanceof Mob && isPassengerOfBase(event.getEntity()))
            event.modifyVisibility(0.0);
    }

    /** Mobs can't pick a passenger as their target (see also FbEntity, which makes chasing mobs give up). */
    @SubscribeEvent
    static void onChangeTarget(LivingChangeTargetEvent event) {
        if (isPassengerOfBase(event.getNewAboutToBeSetTarget()))
            event.setCanceled(true);
    }

    /**
     * On the server, refuses a player's request to sneak off a base that is in the air or under water.
     * Every other dismount still goes through: the base being removed, the player dying, teleporting or leaving.
     */
    @SubscribeEvent
    static void onMount(EntityMountEvent event) {
        // Nobody may climb onto a mob riding the lower deck (for example a horse); they'd stick up through the upper deck.
        if (event.isMounting() && event.getEntityBeingMounted().getVehicle() instanceof FbEntity) {
            event.setCanceled(true);
            return;
        }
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
