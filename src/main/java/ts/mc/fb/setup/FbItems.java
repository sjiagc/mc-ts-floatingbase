package ts.mc.fb.setup;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.item.FbItem;

public final class FbItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FloatingBase.MODID);

    // Places a floating base. Stacks to 1 because each item can carry a base's stored fuel and chests.
    public static final DeferredItem<FbItem> FB = ITEMS.registerItem("fb", FbItem::new, p -> p.stacksTo(1));
    // Burned by a floating base to produce electricity.
    public static final DeferredItem<Item> FUEL = ITEMS.registerSimpleItem("fuel", p -> p.stacksTo(64));
    // Holding this in the main hand is the only way to break a floating base back into its item.
    public static final DeferredItem<Item> SHRINK_RAY = ITEMS.registerSimpleItem("shrink_ray");

    private FbItems() {
    }
}
