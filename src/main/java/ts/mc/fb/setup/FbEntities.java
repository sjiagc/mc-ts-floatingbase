package ts.mc.fb.setup;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;

public final class FbEntities {
    public static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities(FloatingBase.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FbEntity>> BASE = ENTITIES.registerEntityType(
            "floatingbase",
            FbEntity::new,
            MobCategory.MISC,
            builder -> builder
                    .sized(6.0F, 4.0F)
                    .fireImmune()
                    .clientTrackingRange(5)
                    .updateInterval(3));

    private FbEntities() {
    }
}
