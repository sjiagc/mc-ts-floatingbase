package ts.mc.fb.setup;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;

public final class FbDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FloatingBase.MODID);

    /**
     * On a Floating Base item: the electricity and chest contents of the base it was shrunk from.
     * Sent to clients too, so moving the item around a creative inventory doesn't lose the contents.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> STORED_BASE =
            DATA_COMPONENTS.registerComponentType("stored_base", builder -> builder
                    .persistent(CustomData.CODEC)
                    .networkSynchronized(ByteBufCodecs.COMPOUND_TAG.map(CustomData::of, CustomData::copyTag)));

    private FbDataComponents() {
    }
}
