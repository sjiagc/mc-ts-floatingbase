package ts.mc.fb.entity;

import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import ts.mc.fb.menu.FbPanelMenu;
import ts.mc.fb.setup.FbAttachments;

/**
 * A player's own chests 1 to {@link FbEntity#INVENTORY_COUNT}, 54 slots each. Like an ender chest they belong to the
 * player, not to a base: the player sees the same items from the control panel of any base. Saved on the player as
 * the {@link FbAttachments#PLAYER_CHESTS} attachment, and kept on death.
 */
public class FbPlayerChests implements ValueIOSerializable {
    private static final String KEY_PATTERN = "chest_%02d";

    private final SimpleContainer[] chests = new SimpleContainer[FbEntity.INVENTORY_COUNT];

    public FbPlayerChests() {
        for (int i = 0; i < chests.length; ++i)
            chests[i] = new SimpleContainer(FbPanelMenu.CHEST_SLOT_COUNT);
    }

    /** The player's chests (created empty the first time). Server side: the client has no copy. */
    public static FbPlayerChests of(Player player) {
        return player.getData(FbAttachments.PLAYER_CHESTS);
    }

    /** Chest 1 to {@link FbEntity#INVENTORY_COUNT}. */
    public SimpleContainer getChest(int chest) {
        return chests[chest - 1];
    }

    @Override
    public void serialize(ValueOutput output) {
        for (int i = 0; i < chests.length; ++i)
            ContainerHelper.saveAllItems(output.child(String.format(KEY_PATTERN, i)), chests[i].getItems());
    }

    @Override
    public void deserialize(ValueInput input) {
        for (int i = 0; i < chests.length; ++i) {
            chests[i].clearContent();
            ContainerHelper.loadAllItems(input.childOrEmpty(String.format(KEY_PATTERN, i)), chests[i].getItems());
        }
    }
}
