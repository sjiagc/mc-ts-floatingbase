package ts.mc.fb;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import ts.mc.fb.client.gui.FbPanelScreen;
import ts.mc.fb.client.render.FbModel;
import ts.mc.fb.client.render.FbRocketExplosionParticles;
import ts.mc.fb.client.render.FbRocketModel;
import ts.mc.fb.client.render.FbRocketRenderer;
import ts.mc.fb.client.render.FbRenderer;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbMenus;
import ts.mc.fb.setup.FbParticles;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = FloatingBase.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = FloatingBase.MODID, value = Dist.CLIENT)
public class FloatingBaseClient {

    public FloatingBaseClient(ModContainer container) {
        // Adds a Config button for this mod in the Mods screen.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(FbMenus.PANEL.get(), FbPanelScreen::new);
    }

    @SubscribeEvent
    static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(FbModel.LAYER, FbModel::createBodyLayer);
        event.registerLayerDefinition(FbRocketModel.LAYER, FbRocketModel::createBodyLayer);
    }

    @SubscribeEvent
    static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(FbEntities.BASE.get(), FbRenderer::new);
        event.registerEntityRenderer(FbEntities.ROCKET.get(), FbRocketRenderer::new);
    }

    @SubscribeEvent
    static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(FbParticles.ROCKET_EXPLOSION.get(), FbRocketExplosionParticles::puff);
        event.registerSpecial(FbParticles.ROCKET_EXPLOSION_EMITTER.get(), FbRocketExplosionParticles.emitter());
    }
}
