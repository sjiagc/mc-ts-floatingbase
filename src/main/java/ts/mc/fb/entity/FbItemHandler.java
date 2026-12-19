package ts.mc.fb.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.SimpleContainer;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbItems;

/**
 * All 11 chests of a base as one item handler, for hoppers, droppers and pipe mods (NeoForge's item capabilities).
 * Slots are ordered chests 1 to 10, then the fuel chest last, so pulling items out empties the cargo chests before
 * touching the fuel. Putting items in sends Floating Base Fuel to the fuel chest first; the fuel chest never accepts
 * anything else.
 */
public class FbItemHandler extends CombinedResourceHandler<ItemResource> {
    private final int fuelStart;

    FbItemHandler(FbEntity base) {
        super(handlers(base));
        fuelStart = FbEntity.INVENTORY_COUNT * FbPanelMenu.CHEST_SLOT_COUNT;
    }

    private static List<ResourceHandler<ItemResource>> handlers(FbEntity base) {
        List<ResourceHandler<ItemResource>> handlers = new ArrayList<>();
        for (int chest = 1; chest <= FbEntity.INVENTORY_COUNT; ++chest)
            handlers.add(wrap(base.getChest(chest)));
        handlers.add(wrap(base.getChest(FbPanelMenu.FUEL_CHEST)));
        return handlers;
    }

    private static ResourceHandler<ItemResource> wrap(SimpleContainer container) {
        return VanillaContainerWrapper.of(container);
    }

    private boolean isFuelSlot(int index) {
        return index >= fuelStart;
    }

    private static boolean isFuel(ItemResource resource) {
        return resource.is(FbItems.FUEL.get());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return (!isFuelSlot(index) || isFuel(resource)) && super.isValid(index, resource);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (isFuelSlot(index) && !isFuel(resource))
            return 0;
        return super.insert(index, resource, amount, transaction);
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        int inserted = 0;
        if (isFuel(resource)) {
            for (int index = fuelStart; index < size() && inserted < amount; ++index)
                inserted += insert(index, resource, amount - inserted, transaction);
        }
        if (inserted < amount)
            inserted += super.insert(resource, amount - inserted, transaction);
        return inserted;
    }
}
