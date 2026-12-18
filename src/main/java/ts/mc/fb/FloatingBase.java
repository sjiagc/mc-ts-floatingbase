package ts.mc.fb;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import ts.mc.fb.network.FbNetwork;
import ts.mc.fb.setup.FbCreativeTabs;
import ts.mc.fb.setup.FbEntities;
import ts.mc.fb.setup.FbItems;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(FloatingBase.MODID)
public class FloatingBase {
    public static final String MODID = "floatingbase";
    public static final Logger LOGGER = LogUtils.getLogger();

    public FloatingBase(IEventBus modEventBus) {
        FbItems.ITEMS.register(modEventBus);
        FbEntities.ENTITIES.register(modEventBus);
        FbCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(FbNetwork::register);
    }
}
