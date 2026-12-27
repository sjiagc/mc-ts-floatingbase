package ts.mc.fb.data;

import java.util.stream.Stream;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.core.Holder;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.setup.FbItems;

/** Flat item models for the ts: items, each using assets/ts/textures/item/&lt;item name&gt;.png. */
public class FbModelProvider extends ModelProvider {

    public FbModelProvider(PackOutput output) {
        super(output, FloatingBase.ITEM_NAMESPACE);
    }

    /** Only this mod's items: other mods (ts-common's TS tab icon) also register items in the ts namespace. */
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return FbItems.ITEMS.getEntries().stream();
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        itemModels.generateFlatItem(FbItems.FB.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FbItems.FUEL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FbItems.SHRINK_RAY.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FbItems.TICKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FbItems.ROCKET.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(FbItems.SIGHT.get(), ModelTemplates.FLAT_ITEM);
    }
}
