package ts.mc.fb.entity;

import java.util.List;

import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbItems;

/**
 * The base's own chests, the TNT chest then the fuel chest, as one item handler for hoppers, droppers and pipe mods
 * (NeoForge's item capabilities). The TNT chest only takes TNT and the fuel chest only FB Fuel. Chests 1 to 9 belong
 * to each player (see {@link FbPlayerChests}), so automation can't reach them.
 */
public class FbItemHandler extends CombinedResourceHandler<ItemResource> {
    private static final int FUEL_START = FbPanelMenu.CHEST_SLOT_COUNT;

    FbItemHandler(FbEntity base) {
        super(List.of(VanillaContainerWrapper.of(base.getChest(FbPanelMenu.TNT_CHEST)),
                VanillaContainerWrapper.of(base.getChest(FbPanelMenu.FUEL_CHEST))));
    }

    /** Whether a slot may take this item: TNT slots only TNT, fuel slots only FB Fuel. */
    private static boolean accepts(int index, ItemResource resource) {
        return index >= FUEL_START ? resource.is(FbItems.FUEL.get()) : resource.is(Items.TNT);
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
