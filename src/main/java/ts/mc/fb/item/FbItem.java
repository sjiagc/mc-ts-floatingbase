package ts.mc.fb.item;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbDataComponents;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbItems;

/**
 * Right-click on a block (or water) to place a floating base there, facing the way the player looks.
 * If the item came from a broken base, the new base gets that base's electricity and chest contents back.
 */
public class FbItem extends Item {

    public FbItem(Properties properties) {
        super(properties);
    }

    /** For an item from a shrunk base: its stored electricity, fuel, and how full its chests are. */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
            Consumer<Component> builder, TooltipFlag flag) {
        CustomData data = stack.get(FbDataComponents.STORED_BASE.get());
        if (data == null)
            return;
        CompoundTag tag = data.copyTag();
        int electricity = (int) tag.getFloatOr("electricity", 0.0F);
        int fuel = 0;
        for (CompoundTag item : tag.getCompoundOrEmpty("fuelInventory").getListOrEmpty("Items").compoundStream().toList()) {
            Item type = BuiltInRegistries.ITEM.getValue(Identifier.tryParse(item.getStringOr("id", "")));
            if (type == FbItems.FUEL.get())
                fuel += item.getIntOr("count", 1);
        }
        int tnt = 0;
        for (CompoundTag item : tag.getCompoundOrEmpty("tntInventory").getListOrEmpty("Items").compoundStream().toList()) {
            Item type = BuiltInRegistries.ITEM.getValue(Identifier.tryParse(item.getStringOr("id", "")));
            if (type == Items.TNT)
                tnt += item.getIntOr("count", 1);
        }
        CompoundTag chests = tag.getCompoundOrEmpty("inventories");
        int usedSlots = 0;
        for (String key : chests.keySet()) {
            if (key.startsWith("inventory_"))
                usedSlots += chests.getCompoundOrEmpty(key).getListOrEmpty("Items").size();
        }
        int totalSlots = FbEntity.INVENTORY_COUNT * FbPanelMenu.CHEST_SLOT_COUNT;

        builder.accept(Component.translatable("item.floatingbase.fb.stored_electricity", String.format(Locale.ROOT, "%,d", electricity))
                .withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("item.floatingbase.fb.stored_fuel", fuel).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("item.floatingbase.fb.stored_tnt", tnt).withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("item.floatingbase.fb.stored_cargo", usedSlots, totalSlots).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hitResult.getType() == HitResult.Type.MISS)
            return InteractionResult.PASS;

        // Don't place a base while the player's eyes are inside another entity.
        Vec3 view = player.getViewVector(1.0F);
        List<Entity> nearby = level.getEntities(player,
                player.getBoundingBox().expandTowards(view.scale(5.0)).inflate(1.0), EntitySelector.CAN_BE_PICKED);
        Vec3 eye = player.getEyePosition();
        for (Entity entity : nearby) {
            AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
            if (box.contains(eye))
                return InteractionResult.PASS;
        }

        if (hitResult.getType() != HitResult.Type.BLOCK)
            return InteractionResult.PASS;

        FbEntity base = new FbEntity(FbEntities.BASE.get(), level);
        base.initFromItemStack(stack);
        Vec3 location = hitResult.getLocation();
        base.setPos(location.x, location.y, location.z);
        base.setYRot(player.getYRot());
        base.yRotO = player.yRotO;
        Component customName = stack.get(DataComponents.CUSTOM_NAME);
        if (customName != null)
            base.setCustomName(customName);

        if (!level.noCollision(base, base.getBoundingBox().deflate(0.1)))
            return InteractionResult.FAIL;

        if (!level.isClientSide()) {
            level.addFreshEntity(base);
            level.gameEvent(player, GameEvent.ENTITY_PLACE, location);
            stack.consume(1, player);
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }
}
