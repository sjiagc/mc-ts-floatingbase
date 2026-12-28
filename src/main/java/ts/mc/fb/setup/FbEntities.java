package ts.mc.fb.setup;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.entity.FbRocketEntity;

public final class FbEntities {
    // Registered as ts:fb, the same ID as the item that places it (items and entities are separate registries).
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FloatingBase.ITEM_NAMESPACE);

    public static final DeferredHolder<EntityType<?>, EntityType<FbEntity>> BASE = ENTITIES.registerEntityType(
            "fb",
            FbEntity::new,
            MobCategory.MISC,
            builder -> builder
                    .sized(5.0F, 4.625F)
                    .fireImmune()
                    .clientTrackingRange(5)
                    .updateInterval(3));

    // ts:fb_rocket, the same ID as its item. Clients move it themselves between updates, like other projectiles.
    public static final DeferredHolder<EntityType<?>, EntityType<FbRocketEntity>> ROCKET = ENTITIES.registerEntityType(
            "fb_rocket",
            FbRocketEntity::new,
            MobCategory.MISC,
            builder -> builder
                    .sized(0.45F, 0.45F)
                    .fireImmune()
                    .noLootTable()
                    .clientTrackingRange(10)
                    .updateInterval(10));

    private FbEntities() {
    }
}
