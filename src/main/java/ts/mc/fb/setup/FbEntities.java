package ts.mc.fb.setup;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;

public final class FbEntities {
    // Registered as ts:fb, the same ID as the item that places it (items and entities are separate registries).
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FloatingBase.ITEM_NAMESPACE);

    public static final DeferredHolder<EntityType<?>, EntityType<FbEntity>> BASE = ENTITIES.registerEntityType(
            "fb",
            FbEntity::new,
            MobCategory.MISC,
            builder -> builder
                    .sized(6.0F, 4.0F)
                    .fireImmune()
                    .clientTrackingRange(5)
                    .updateInterval(3));

    static {
        // Bases saved as floatingbase:floatingbase before the move to ts: still load in existing worlds.
        ENTITIES.addAlias(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "floatingbase"), BASE.getId());
    }

    private FbEntities() {
    }
}
