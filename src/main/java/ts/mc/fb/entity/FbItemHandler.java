package ts.mc.fb.entity;

import java.util.List;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbItems;

/**
 * The base's own chests, the rocket, fuel and misc chests in that order, as one item handler for hoppers, droppers and pipe mods
 * (NeoForge's item capabilities). The rocket chest only takes FB Rockets, the fuel chest only FB Fuel, and the
 * misc chest the other items it allows. Chests 1 to 9 belong to each player (see {@link FbPlayerChests}), so automation can't reach them.
 */
public class FbItemHandler extends CombinedResourceHandler<ItemResource> {
    private static final int FUEL_START = FbPanelMenu.CHEST_SLOT_COUNT;
    private static final int MISC_START = 2 * FbPanelMenu.CHEST_SLOT_COUNT;

    FbItemHandler(FbEntity base) {
        super(List.of(VanillaContainerWrapper.of(base.getChest(FbPanelMenu.ROCKET_CHEST)),
                VanillaContainerWrapper.of(base.getChest(FbPanelMenu.FUEL_CHEST)),
                VanillaContainerWrapper.of(base.getChest(FbPanelMenu.MISC_CHEST))));
    }

    /**
     * Whether a slot may take this item: rocket slots only FB Rockets, fuel slots only FB Fuel, and misc slots what the
     * misc chest allows except those two, so that they wait when their own chest is full instead of spilling over.
     */
    private static boolean accepts(int index, ItemResource resource) {
        ItemStack stack = resource.toStack();
        if (index >= MISC_START)
            return !stack.is(FbItems.FUEL.get()) && !stack.is(FbItems.ROCKET.get()) && FbPanelMenu.accepts(FbPanelMenu.MISC_CHEST, stack);
        return FbPanelMenu.accepts(index >= FUEL_START ? FbPanelMenu.FUEL_CHEST : FbPanelMenu.ROCKET_CHEST, stack);
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return accepts(index, resource) && super.isValid(index, resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (!accepts(index, resource))
            return 0;
        return super.insert(index, resource, amount, transaction);
    }

    /**
     * Hoppers insert without a slot. The combined handler would then fill whichever chest has room first, so this
     * goes slot by slot through {@link #insert(int, ItemResource, int, TransactionContext)} instead.
     */
    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        int inserted = 0;
        for (int index = 0; index < size() && inserted < amount; ++index)
            inserted += insert(index, resource, amount - inserted, transaction);
        return inserted;
    }
}
