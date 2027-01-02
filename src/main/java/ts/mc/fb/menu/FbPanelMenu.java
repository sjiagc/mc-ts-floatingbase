package ts.mc.fb.menu;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.entity.FbPlayerChests;
import ts.mc.fb.setup.FbItems;
import ts.mc.fb.setup.FbMenus;

/**
 * The control panel menu: one 54-slot chest grid that shows the base's fuel, rocket or misc chest, or one of the
 * player's own chests 1 to 9 (see {@link FbPlayerChests}),
 * plus the player's inventory. The client switches chests with menu button clicks (see {@link #clickMenuButton}).
 * The fuel count and the selected chest are synced to the client as data slots; electricity comes from the entity.
 */
public class FbPanelMenu extends AbstractContainerMenu {
    /**
     * Chest IDs, used for the selected chest and as menu button IDs: the base's three chests first, then the player's
     * own chests 1 to {@link FbEntity#INVENTORY_COUNT} (see {@link #playerChest}).
     */
    public static final int FUEL_CHEST = 0;
    /** The rocket chest, which Ctrl + left click fires rockets from (see {@link FbEntity#fireRocket}). */
    public static final int ROCKET_CHEST = 1;
    /** The misc chest, for anything that can't hold other items (see {@link #accepts}). */
    public static final int MISC_CHEST = 2;
    private static final int FIRST_PLAYER_CHEST = 3;
    private static final int LAST_CHEST = FIRST_PLAYER_CHEST + FbEntity.INVENTORY_COUNT - 1;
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
        this(containerId, playerInventory, base, new SwitchableContainer(base, playerInventory.player));
        grid.select(initialChest);
        selected.set(grid.selected());
    }

    /** Client side: slot contents, the selected chest and the fuel count all arrive from the server. */
    public static FbPanelMenu forClient(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf data) {
        Entity entity = playerInventory.player.level().getEntity(data.readVarInt());
        FbEntity base = entity instanceof FbEntity fb ? fb : null;
        return new FbPanelMenu(containerId, playerInventory, base, new SwitchableContainer(null, null));
    }

    private FbPanelMenu(int containerId, Inventory playerInventory, @Nullable FbEntity base, SwitchableContainer grid) {
        super(FbMenus.PANEL.get(), containerId);
        this.base = base;
        this.grid = grid;
        for (int row = 0; row < 6; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlot(new Slot(grid, col + row * 9, GRID_LEFT + col * 18, GRID_TOP + row * 18) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return selectedChestAccepts(stack);
                    }
                });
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

    /** The chest ID of the player's own chest {@code number}, 1 to {@link FbEntity#INVENTORY_COUNT}. */
    public static int playerChest(int number) {
        return FIRST_PLAYER_CHEST + number - 1;
    }

    /** Which of the player's own chests, 1 to {@link FbEntity#INVENTORY_COUNT}, a chest ID is; 0 for the base's chests. */
    public static int playerChestNumber(int chest) {
        return chest >= FIRST_PLAYER_CHEST ? chest - FIRST_PLAYER_CHEST + 1 : 0;
    }

    /** The only item a chest takes: FB Fuel for the fuel chest, FB Rockets for the rocket chest, null (any) for the others. */
    public static @Nullable Item onlyItem(int chest) {
        return switch (chest) {
            case FUEL_CHEST -> FbItems.FUEL.get();
            case ROCKET_CHEST -> FbItems.ROCKET.get();
            default -> null;
        };
    }

    /**
     * Whether a chest takes this item. The misc chest's contents are stored in the item of a shrunk base, so it refuses
     * that item and whatever could hold one (shulker boxes, bundles): bases could be nested without limit otherwise.
     */
    public static boolean accepts(int chest, ItemStack stack) {
        if (chest == MISC_CHEST)
            return !stack.is(FbItems.FB.get()) && stack.canFitInsideContainerItems() && !stack.has(DataComponents.BUNDLE_CONTENTS);
        Item only = onlyItem(chest);
        return only == null || stack.is(only);
    }

    private boolean selectedChestAccepts(ItemStack stack) {
        return accepts(grid.selected(), stack);
    }

    /** {@link #FUEL_CHEST}, {@link #ROCKET_CHEST}, {@link #MISC_CHEST}, or one of the player's own chests (see {@link #playerChest}). */
    public int getSelectedChest() {
        return selected.get();
    }

    public int getFuelCount() {
        return fuelCount.get();
    }

    /** Button ID = the chest ID to show: 0 the fuel chest, 1 the rocket chest, 2 the misc chest, 3 to 11 the player's own chests 1 to 9. */
    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (buttonId < FUEL_CHEST || buttonId > LAST_CHEST)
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
                // Checked here too: moveItemStackTo tops up existing stacks without asking the slot, and the chest may still
                // hold other items from before it was restricted.
            } else if (!selectedChestAccepts(stack) || !moveItemStackTo(stack, 0, CHEST_SLOT_COUNT, false)) {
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
     * A 54-slot container that forwards to whichever chest is selected: the base's fuel, rocket or misc chest, or one of the
     * player's own chests. On the client there is nothing to forward to, so it holds the slot contents the server sends.
     */
    private static final class SwitchableContainer implements Container {
        private final @Nullable FbEntity base;
        private final @Nullable Player player;
        private final SimpleContainer clientItems = new SimpleContainer(CHEST_SLOT_COUNT);
        private int selected = FUEL_CHEST;

        SwitchableContainer(@Nullable FbEntity base, @Nullable Player player) {
            this.base = base;
            this.player = player;
        }

        boolean isServerSide() {
            return base != null;
        }

        int selected() {
            return selected;
        }

        void select(int chest) {
            selected = Math.clamp(chest, FUEL_CHEST, LAST_CHEST);
        }

        private Container target() {
            if (base == null || player == null)
                return clientItems;
            if (selected < FIRST_PLAYER_CHEST)
                return base.getChest(selected);
            return FbPlayerChests.of(player).getChest(playerChestNumber(selected));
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

        /** Open while the base is there and the player is near it, whichever chest is shown. */
        @Override
        public boolean stillValid(Player player) {
            return base == null ? clientItems.stillValid(player) : base.getChest(FUEL_CHEST).stillValid(player);
        }

        @Override
        public void clearContent() {
            target().clearContent();
        }
    }
}
