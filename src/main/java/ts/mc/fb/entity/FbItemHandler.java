package ts.mc.fb.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbItems;

/**
 * All 12 chests of a base as one item handler, for hoppers, droppers and pipe mods (NeoForge's item capabilities).
 * Slots are ordered chests 1 to 10, then the TNT chest, then the fuel chest last, so pulling items out empties the
 * cargo chests before touching the TNT or the fuel. Putting items in sends Floating Base Fuel to the fuel chest and
 * TNT to the TNT chest first; those two chests never accept anything else.
 */
public class FbItemHandler extends CombinedResourceHandler<ItemResource> {
    private final int tntStart;
    private final int fuelStart;

    FbItemHandler(FbEntity base) {
        super(handlers(base));
        tntStart = FbEntity.INVENTORY_COUNT * FbPanelMenu.CHEST_SLOT_COUNT;
        fuelStart = tntStart + FbPanelMenu.CHEST_SLOT_COUNT;
    }

    private static List<ResourceHandler<ItemResource>> handlers(FbEntity base) {
        List<ResourceHandler<ItemResource>> handlers = new ArrayList<>();
        for (int chest = 1; chest <= FbEntity.INVENTORY_COUNT; ++chest)
            handlers.add(wrap(base.getChest(chest)));
        handlers.add(wrap(base.getChest(FbPanelMenu.TNT_CHEST)));
        handlers.add(wrap(base.getChest(FbPanelMenu.FUEL_CHEST)));
        return handlers;
    }

    private static ResourceHandler<ItemResource> wrap(SimpleContainer container) {
        return VanillaContainerWrapper.of(container);
    }

    private static boolean isFuel(ItemResource resource) {
        return resource.is(FbItems.FUEL.get());
    }

    private static boolean isTnt(ItemResource resource) {
        return resource.is(Items.TNT);
    }

    /** Whether a slot may take this item: the TNT and fuel chests only take their own item, the others anything. */
    private boolean accepts(int index, ItemResource resource) {
        if (index >= fuelStart)
            return isFuel(resource);
        if (index >= tntStart)
            return isTnt(resource);
        return true;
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

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        int inserted = 0;
        int ownStart = isFuel(resource) ? fuelStart : (isTnt(resource) ? tntStart : -1);
        if (ownStart >= 0) {
            for (int index = ownStart; index < ownStart + FbPanelMenu.CHEST_SLOT_COUNT && inserted < amount; ++index)
                inserted += insert(index, resource, amount - inserted, transaction);
        }
        if (inserted < amount)
            inserted += super.insert(resource, amount - inserted, transaction);
        return inserted;
    }
}
