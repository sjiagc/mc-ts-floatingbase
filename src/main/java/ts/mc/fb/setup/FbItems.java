package ts.mc.fb.setup;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.item.FbItem;
import ts.mc.fb.item.FbTicketItem;

/**
 * The mod's items, registered in the {@link FloatingBase#ITEM_NAMESPACE} namespace (ts:fb, ts:fb_fuel,
 * ts:fb_shrink_ray, ts:fb_ticket, ts:fb_rocket, ts:fb_sight) rather than the mod ID. Their models and textures are therefore under assets/ts/.
 */
public final class FbItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FloatingBase.ITEM_NAMESPACE);

    // Places a floating base. Stacks to 1 because each item can carry a base's stored fuel and chests.
    public static final DeferredItem<FbItem> FB = ITEMS.registerItem("fb", FbItem::new, p -> p.stacksTo(1));
    // Burned by a floating base to produce electricity.
    public static final DeferredItem<Item> FUEL = ITEMS.registerSimpleItem("fb_fuel", p -> p.stacksTo(64));
    // Holding this in the main hand is the only way to break a floating base back into its item.
    public static final DeferredItem<Item> SHRINK_RAY = ITEMS.registerSimpleItem("fb_shrink_ray", p -> p.stacksTo(1));
    // Right-click a mob to load it onto the nearest floating base, or to let it off. Each uses up one ticket.
    public static final DeferredItem<FbTicketItem> TICKET = ITEMS.registerItem("fb_ticket", FbTicketItem::new, p -> p.stacksTo(64));

    // Ammunition: the item form of FbRocketEntity.
    public static final DeferredItem<Item> ROCKET = ITEMS.registerSimpleItem("fb_rocket", p -> p.stacksTo(64));
    // Players on a base need this in the main hand to aim, zoom and fire rockets (see FbEntity.canFireRockets).
    public static final DeferredItem<Item> SIGHT = ITEMS.registerSimpleItem("fb_sight", p -> p.stacksTo(1));

    private FbItems() {
    }
}
