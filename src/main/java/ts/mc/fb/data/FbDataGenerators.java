package ts.mc.fb.data;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import ts.mc.fb.FloatingBase;

/**
 * Hooks the data generators into `./gradlew runData`, which writes src/generated/resources.
 * Recipes and advancements are data-pack registry entries in 26.3; models and translations are regular providers.
 */
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public final class FbDataGenerators {

    private FbDataGenerators() {
    }

    @SubscribeEvent
    static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
        // Recipes are in the items' namespace (ts) and advancements in the mod's (floatingbase): generate both.
        event.gatherFor(FloatingBase.MODID, FloatingBase.ITEM_NAMESPACE)
                .recipe(FbRecipeProvider::new)
                .advancement(FbAdvancements::new);
    }

    @SubscribeEvent
    static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(FbModelProvider::new);
        event.createProvider(FbLanguageProvider::new);
    }
}
