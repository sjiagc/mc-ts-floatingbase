package ts.mc.fb.setup;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.item.FbItem;
import ts.mc.fb.item.FbTicketItem;

/**
 * The mod's items, registered in the {@link FloatingBase#ITEM_NAMESPACE} namespace (ts:fb, ts:fb_fuel,
 * ts:fb_shrink_ray, ts:fb_ticket) rather than the mod ID. Their models and textures are therefore under assets/ts/.
 */
public final class FbItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FloatingBase.ITEM_NAMESPACE);

    // Places a floating base. Stacks to 1 because each item can carry a base's stored fuel and chests.
    public static final DeferredItem<FbItem> FB = ITEMS.registerItem("fb", FbItem::new, p -> p.stacksTo(1));
    // Burned by a floating base to produce electricity.
    public static final DeferredItem<Item> FUEL = ITEMS.registerSimpleItem("fb_fuel", p -> p.stacksTo(64));
    // Holding this in the main hand is the only way to break a floating base back into its item.
    public static final DeferredItem<Item> SHRINK_RAY = ITEMS.registerSimpleItem("fb_shrink_ray");
    // Right-click a mob to load it onto the nearest floating base, or to let it off. Each uses up one ticket.
    public static final DeferredItem<FbTicketItem> TICKET = ITEMS.registerItem("fb_ticket", FbTicketItem::new, p -> p.stacksTo(64));

    static {
        // Items saved under the IDs used before the move to ts: still load in existing worlds.
        alias("fb", FB.getId());
        alias("fuel", FUEL.getId());
        alias("shrink_ray", SHRINK_RAY.getId());
    }

    private static void alias(String oldPath, Identifier newId) {
        ITEMS.addAlias(Identifier.fromNamespaceAndPath(FloatingBase.MODID, oldPath), newId);
    }

    private FbItems() {
    }
}
