package ts.mc.fb.menu;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.setup.FbMenus;

/**
 * The control panel menu: one 54-slot chest grid that shows the fuel chest, the TNT chest or one of the 10 on-board chests,
 * plus the player's inventory. The client switches chests with menu button clicks (see {@link #clickMenuButton}).
 * The fuel count and the selected chest are synced to the client as data slots; electricity comes from the entity.
 */
public class FbPanelMenu extends AbstractContainerMenu {
    /** Selected-chest value for the fuel chest. Values 1 to {@link FbEntity#INVENTORY_COUNT} are the on-board chests. */
    public static final int FUEL_CHEST = 0;
    /** Selected-chest value for the TNT chest, which Ctrl + left click throws TNT from (see {@link FbEntity#dropTnt}). */
    public static final int TNT_CHEST = FbEntity.INVENTORY_COUNT + 1;
    public static final int CHEST_SLOT_COUNT = 54;
    // Where the chest grid and inventory sit in the screen (GUI pixels from the panel's top-left corner).
    public static final int GRID_LEFT = 72;
    public static final int GRID_TOP = 34;
    public static final int INVENTORY_TOP = GRID_TOP + 6 * 18 + 13;

    private final @Nullable FbEntity base;
    private final SwitchableContainer grid;
    private final DataSlot selected;
    private final DataSlot fuelCount;

    /** Server side: shows the base's chests. */
    public FbPanelMenu(int containerId, Inventory playerInventory, FbEntity base, int initialChest) {
        this(containerId, playerInventory, base, new SwitchableContainer(base));
        grid.select(initialChest);
        selected.set(grid.selected());
    }

    /** Client side: slot contents, the selected chest and the fuel count all arrive from the server. */
    public static FbPanelMenu forClient(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        Entity entity = playerInventory.player.level().getEntity(data.readVarInt());
        FbEntity base = entity instanceof FbEntity fb ? fb : null;
        return new FbPanelMenu(containerId, playerInventory, base, new SwitchableContainer(null));
    }

    private FbPanelMenu(int containerId, Inventory playerInventory, @Nullable FbEntity base, SwitchableContainer grid) {
        super(FbMenus.PANEL.get(), containerId);
        this.base = base;
        this.grid = grid;
        for (int row = 0; row < 6; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlot(new Slot(grid, col + row * 9, GRID_LEFT + col * 18, GRID_TOP + row * 18));
            }
        }
        addStandardInventorySlots(playerInventory, GRID_LEFT, INVENTORY_TOP);

        selected = addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return grid.selected();
            }

            @Override
            public void set(int value) {
                grid.select(value);
            }
        });
        fuelCount = addDataSlot(grid.isServerSide() ? new DataSlot() {
            @Override
            public int get() {
                return base.countFuel();
            }

            @Override
            public void set(int value) {
            }
        } : DataSlot.standalone());
    }

    /** The base this panel belongs to, or null on a client that hasn't loaded it. */
    public @Nullable FbEntity getBase() {
        return base;
    }

    /** {@link #FUEL_CHEST}, {@link #TNT_CHEST}, or 1 to 10 for an on-board chest. */
    public int getSelectedChest() {
        return selected.get();
    }

    public int getFuelCount() {
        return fuelCount.get();
    }

    /** Button id = the chest to show: 0 is the fuel chest, 1 to 10 the on-board chests, 11 the TNT chest. */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < FUEL_CHEST || buttonId > TNT_CHEST)
            return false;
        grid.select(buttonId);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return grid.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        ItemStack moved = ItemStack.EMPTY;
        Slot slot = slots.get(slotIndex);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            moved = stack.copy();
            if (slotIndex < CHEST_SLOT_COUNT) {
                if (!moveItemStackTo(stack, CHEST_SLOT_COUNT, slots.size(), true))
                    return ItemStack.EMPTY;
            } else if (!moveItemStackTo(stack, 0, CHEST_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty())
                slot.setByPlayer(ItemStack.EMPTY);
            else
                slot.setChanged();
        }
        return moved;
    }

    /**
     * A 54-slot container that forwards to whichever of the base's chests is selected. On the client there is no
     * base to forward to, so it holds the slot contents the server sends.
     */
    private static final class SwitchableContainer implements Container {
        private final @Nullable FbEntity base;
        private final SimpleContainer clientItems = new SimpleContainer(CHEST_SLOT_COUNT);
        private int selected = FUEL_CHEST;

        SwitchableContainer(@Nullable FbEntity base) {
            this.base = base;
        }

        boolean isServerSide() {
            return base != null;
        }

        int selected() {
            return selected;
        }

        void select(int chest) {
            selected = Math.clamp(chest, FUEL_CHEST, TNT_CHEST);
        }

        private Container target() {
            return base == null ? clientItems : base.getChest(selected);
        }

        @Override
        public int getContainerSize() {
            return CHEST_SLOT_COUNT;
        }

        @Override
        public boolean isEmpty() {
            return target().isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return target().getItem(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            return target().removeItem(slot, count);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return target().removeItemNoUpdate(slot);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            target().setItem(slot, stack);
        }

        @Override
        public void setChanged() {
            target().setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return target().stillValid(player);
        }

        @Override
        public void clearContent() {
            target().clearContent();
        }
    }
}
