package ts.mc.fb.entity;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import ts.mc.fb.setup.FbItems;

/**
 * The chest a floating base burns fuel from. The control panel and hoppers only put FB Fuel in,
 * but chests saved before that rule can still hold other items, which are never burned.
 */
public class FbFuelInventory extends FbInventory {

    FbFuelInventory(FbEntity owner) {
        super(owner);
    }

    int countFuel() {
        int count = 0;
        for (ItemStack stack : getContainer().getItems()) {
            if (stack.is(FbItems.FUEL.get()))
                count += stack.getCount();
        }
        return count;
    }

    /**
     * Removes up to {@code amount} fuel items.
     *
     * @return how many of the requested items could not be removed because the chest ran out of fuel
     */
    int deductFuel(int amount) {
        SimpleContainer container = getContainer();
        for (int i = 0; amount > 0 && i < container.getContainerSize(); ++i) {
            ItemStack stack = container.getItem(i);
            if (!stack.is(FbItems.FUEL.get()))
                continue;
            int taken = Math.min(stack.getCount(), amount);
            stack.shrink(taken);
            amount -= taken;
        }
        container.setChanged();
        return amount;
    }
}
