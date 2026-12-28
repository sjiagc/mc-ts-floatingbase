package ts.mc.fb;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import ts.mc.fb.network.FbNetwork;
import ts.mc.fb.setup.FbAttachments;
import ts.mc.fb.setup.FbCreativeTabs;
import ts.mc.fb.setup.FbDataComponents;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbItems;
import ts.mc.fb.setup.FbMenus;
import ts.mc.fb.setup.FbParticles;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(FloatingBase.MODID)
public class FloatingBase {
    public static final String MODID = "ts_floatingbase";
    /**
     * Namespace of the mod's items and the base entity (ts:fb, ts:fb_fuel, ts:fb_shrink_ray), its recipes and
     * advancements, and all its textures (assets/ts/textures). Everything else uses {@link #MODID}.
     */
    public static final String ITEM_NAMESPACE = "ts";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FloatingBase(IEventBus modEventBus, ModContainer modContainer) {
        FbItems.ITEMS.register(modEventBus);
        FbDataComponents.DATA_COMPONENTS.register(modEventBus);
        FbEntities.ENTITIES.register(modEventBus);
        FbCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        FbMenus.MENUS.register(modEventBus);
        FbAttachments.ATTACHMENT_TYPES.register(modEventBus);
        FbParticles.PARTICLE_TYPES.register(modEventBus);
        modEventBus.addListener(FbNetwork::register);
        modContainer.registerConfig(ModConfig.Type.SYNCED, FbConfig.SPEC);
    }
}
