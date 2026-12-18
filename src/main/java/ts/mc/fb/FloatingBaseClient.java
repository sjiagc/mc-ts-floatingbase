package ts.mc.fb;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ts.mc.fb.client.render.FbModel;
import ts.mc.fb.client.render.FbRenderer;
import ts.mc.fb.setup.FbEntities;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = FloatingBase.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public class FloatingBaseClient {

    @SubscribeEvent
    static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FbModel.LAYER, FbModel::createBodyLayer);
    }

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FbEntities.BASE.get(), FbRenderer::new);
    }
}
