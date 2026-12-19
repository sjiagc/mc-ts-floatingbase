package ts.mc.fb.item;

import java.util.Comparator;
import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
        if (!(event.getTarget() instanceof LivingEntity mob) || mob instanceof Player)
            return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!event.getLevel().isClientSide())
            useOn(event.getEntity(), mob, event.getItemStack());
    }

    private static void useOn(Player player, LivingEntity mob, ItemStack ticket) {
        Component name = mob.getDisplayName();
        if (mob.getVehicle() instanceof FbEntity) {
            mob.stopRiding();
            if (mob.getVehicle() == null) {
                ticket.consume(1, player);
                player.sendOverlayMessage(Component.translatable("message.floatingbase.ticket.got_off", name));
            }
            return;
        }
        if (!FbEntity.isAllowedPassengerMob(mob) || mob.isPassenger()) {
            player.sendOverlayMessage(Component.translatable("message.floatingbase.ticket.cannot_board", name));
            return;
        }
        Optional<FbEntity> base = mob.level()
                .getEntitiesOfClass(FbEntity.class, mob.getBoundingBox().inflate(SEARCH_RADIUS),
                        b -> b.isAlive() && b.distanceTo(mob) <= SEARCH_RADIUS && b.canBoard(mob))
                .stream()
                .min(Comparator.comparingDouble(b -> b.distanceToSqr(mob)));
        if (base.isEmpty()) {
            player.sendOverlayMessage(Component.translatable("message.floatingbase.ticket.no_base", name));
            return;
        }
        boolean boarded = mob.startRiding(base.get(), true, true);
        if (boarded)
            ticket.consume(1, player);
        player.sendOverlayMessage(Component.translatable(
                boarded ? "message.floatingbase.ticket.boarded" : "message.floatingbase.ticket.cannot_board", name));
    }
}
