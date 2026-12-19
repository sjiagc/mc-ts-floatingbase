package ts.mc.fb.setup;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.menu.FbPanelMenu;

public final class FbMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, FloatingBase.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FbPanelMenu>> PANEL =
            MENUS.register("panel", () -> IMenuTypeExtension.create(FbPanelMenu::forClient));

    private FbMenus() {
    }
}
