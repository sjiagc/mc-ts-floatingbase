package ts.mc.fb.setup;

import java.util.function.Supplier;

import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbPlayerChests;

/** Data the mod saves on other objects. */
public final class FbAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, FloatingBase.MODID);

    /** On a player: their own chests 1 to 9, shown in any base's control panel. Kept on death, like an ender chest. */
    public static final Supplier<AttachmentType<FbPlayerChests>> PLAYER_CHESTS = ATTACHMENT_TYPES.register("player_chests",
            () -> AttachmentType.serializable(FbPlayerChests::new).copyOnDeath().build());

    private FbAttachments() {
    }
}
