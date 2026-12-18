package ts.mc.fb.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;

/**
 * Client-to-server messages sent from the control panel. Handlers run on the server's main thread.
 */
public final class FbNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private FbNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(OpenFuelInventory.TYPE, OpenFuelInventory.STREAM_CODEC, FbNetwork::handleOpenFuelInventory);
        registrar.playToServer(OpenInventory.TYPE, OpenInventory.STREAM_CODEC, FbNetwork::handleOpenInventory);
    }

    private static void handleOpenFuelInventory(OpenFuelInventory payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof FbEntity base) {
            base.openFuelInventory(player);
        }
    }

    private static void handleOpenInventory(OpenInventory payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof FbEntity base) {
            base.openInventory(player, payload.index());
        }
    }

    /** Asks the server to open the fuel chest of the base the player is riding. */
    public record OpenFuelInventory() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenFuelInventory> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "open_fuel_inventory"));
        public static final StreamCodec<ByteBuf, OpenFuelInventory> STREAM_CODEC = StreamCodec.unit(new OpenFuelInventory());

        @Override
        public CustomPacketPayload.Type<OpenFuelInventory> type() {
            return TYPE;
        }
    }

    /** Asks the server to open chest {@code index} of the base the player is riding. */
    public record OpenInventory(int index) implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenInventory> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "open_inventory"));
        public static final StreamCodec<ByteBuf, OpenInventory> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(OpenInventory::new, OpenInventory::index);

        @Override
        public CustomPacketPayload.Type<OpenInventory> type() {
            return TYPE;
        }
    }
}
