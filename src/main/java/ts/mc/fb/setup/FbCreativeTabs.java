package ts.mc.fb.setup;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;

public final class FbCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FloatingBase.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FB_TAB = CREATIVE_MODE_TABS.register("fb", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.ts_floatingbase"))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> FbItems.FB.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(FbItems.FB.get());
                output.accept(FbItems.FUEL.get());
                output.accept(FbItems.SHRINK_RAY.get());
                output.accept(FbItems.TICKET.get());
                output.accept(FbItems.ROCKET.get());
                output.accept(FbItems.SIGHT.get());
            })
            .build());

    private FbCreativeTabs() {
    }
}
