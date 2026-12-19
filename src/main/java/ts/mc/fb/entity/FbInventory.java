package ts.mc.fb.entity;

import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * One chest of a floating base: 54 slots, shown in the base's control panel ({@link ts.mc.fb.menu.FbPanelMenu}).
 */
public class FbInventory {
    private static final int ROW_COUNT = 6;
    // Players further than this from the base's position have the chest screen closed.
    private static final double MAX_USE_DISTANCE = 12.0;

    private final SimpleContainer container;

    FbInventory(FbEntity owner) {
        container = new SimpleContainer(9 * ROW_COUNT) {
            @Override
            public boolean stillValid(Player player) {
                return owner.isAlive() && player.distanceTo(owner) <= MAX_USE_DISTANCE;
            }
        };
    }

    void save(ValueOutput output) {
        ContainerHelper.saveAllItems(output, container.getItems());
    }

    void load(ValueInput input) {
        container.clearContent();
        ContainerHelper.loadAllItems(input, container.getItems());
    }

    SimpleContainer getContainer() {
        return container;
    }
}
