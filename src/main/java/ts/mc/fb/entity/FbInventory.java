package ts.mc.fb.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * One on-board chest of a floating base: a six-row (54 slot) chest that opens with the vanilla large-chest screen.
 */
public class FbInventory implements MenuProvider {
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

    @Override
    public Component getDisplayName() {
        return Component.translatable("ui.floatingbase.fb_chest");
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return ChestMenu.sixRows(containerId, playerInventory, container);
    }

    void save(ValueOutput output) {
        ContainerHelper.saveAllItems(output, container.getItems());
    }

    void load(ValueInput input) {
        container.clearContent();
        ContainerHelper.loadAllItems(input, container.getItems());
    }

    protected SimpleContainer getContainer() {
        return container;
    }
}
