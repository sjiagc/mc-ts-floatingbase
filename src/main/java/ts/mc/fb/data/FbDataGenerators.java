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
        // Recipes and advancements are in the ts namespace, not the mod ID's: the generator only writes entries in
        // the namespaces it's given.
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
