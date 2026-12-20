package ts.mc.fb.item;

import java.util.Comparator;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;

/**
 * FB Ticket: right-click a mob to put it on the nearest floating base with a free mob seat (within
 * {@link #SEARCH_RADIUS} blocks), or right-click a mob that is on a base to let it off. Each load or unload uses up
 * one ticket, except in Creative mode; nothing is used up if it fails. The click is handled before the mob's own
 * interaction, so it also works on mobs like villagers.
 */
@EventBusSubscriber(modid = FloatingBase.MODID)
public class FbTicketItem extends Item {
    public static final double SEARCH_RADIUS = 16.0;

    public FbTicketItem(Properties properties) {
        super(properties);
    }

    @SubscribeEvent
    static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getItemStack().getItem() instanceof FbTicketItem))
            return;
        Player player = event.getEntity();
        if (event.getTarget() instanceof FbEntity base) {
            // Mobs on the lower deck stand inside the base's hitbox, so the click lands on the base. Find the mob the
            // player is actually pointing at, looking through the base.
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (!event.getLevel().isClientSide()) {
                LivingEntity mob = mobInSight(player, base);
                if (mob != null)
                    useOn(player, mob, event.getItemStack());
                else
                    player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.ticket.point_at_mob"));
            }
            return;
        }
        if (!(event.getTarget() instanceof LivingEntity mob) || mob instanceof Player)
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!event.getLevel().isClientSide())
            useOn(player, mob, event.getItemStack());
    }

    /** The mob riding {@code base} nearest along the player's line of sight, within reach plus the base's size. */
    private static @Nullable LivingEntity mobInSight(Player player, FbEntity base) {
        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getViewVector(1.0F).scale(player.entityInteractionRange() + base.getBbWidth()));
        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity passenger : base.getPassengers()) {
            if (!(passenger instanceof LivingEntity mob) || mob instanceof Player)
                continue;
            Optional<Vec3> hit = mob.getBoundingBox().inflate(0.1).clip(eye, end);
            if (hit.isPresent() && hit.get().distanceToSqr(eye) < nearestDistance) {
                nearest = mob;
                nearestDistance = hit.get().distanceToSqr(eye);
            }
        }
        return nearest;
    }

    private static void useOn(Player player, LivingEntity mob, ItemStack ticket) {
        Component name = mob.getDisplayName();
        if (mob.getVehicle() instanceof FbEntity) {
            mob.stopRiding();
            if (mob.getVehicle() == null) {
                ticket.consume(1, player);
                player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.ticket.got_off", name));
            }
            return;
        }
        if (!FbEntity.isAllowedPassengerMob(mob) || mob.isPassenger()) {
            player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.ticket.cannot_board", name));
            return;
        }
        Optional<FbEntity> base = mob.level()
                .getEntitiesOfClass(FbEntity.class, mob.getBoundingBox().inflate(SEARCH_RADIUS),
                        b -> b.isAlive() && b.distanceTo(mob) <= SEARCH_RADIUS && b.canBoard(mob))
                .stream()
                .min(Comparator.comparingDouble(b -> b.distanceToSqr(mob)));
        if (base.isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.ts_floatingbase.ticket.no_base", name));
            return;
        }
        boolean boarded = mob.startRiding(base.get(), true, true);
        if (boarded)
            ticket.consume(1, player);
        player.sendOverlayMessage(Component.translatable(
                boarded ? "message.ts_floatingbase.ticket.boarded" : "message.ts_floatingbase.ticket.cannot_board", name));
    }
}
