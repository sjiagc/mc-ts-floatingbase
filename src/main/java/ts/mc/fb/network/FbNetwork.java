package ts.mc.fb.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import ts.mc.fb.FloatingBase;
import ts.mc.fb.entity.FbEntity;
import ts.mc.fb.menu.FbPanelMenu;

/**
 * Client-to-server messages. Handlers run on the server's main thread. Switching chests inside the panel uses
 * vanilla's menu button click instead (see FbPanelMenu#clickMenuButton).
 */
public final class FbNetwork {
    private static final String PROTOCOL_VERSION = "1";

    private FbNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToServer(OpenPanel.TYPE, OpenPanel.STREAM_CODEC, FbNetwork::handleOpenPanel);
        registrar.playToServer(GetOff.TYPE, GetOff.STREAM_CODEC, FbNetwork::handleGetOff);
        registrar.playToServer(DropTnt.TYPE, DropTnt.STREAM_CODEC, FbNetwork::handleDropTnt);
    }

    private static void handleGetOff(GetOff payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof FbEntity base
                && base.isSafeToDismount()) {
            player.stopRiding();
        }
    }

    /**
     * A driver's short tap of Sneak at the water surface: get off (holding Sneak there dives instead, so the client
     * holds the Sneak press back and sends this when it turns out to be a tap). Only honoured where getting off is
     * allowed.
     */
    public record GetOff() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<GetOff> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "get_off"));
        public static final StreamCodec<ByteBuf, GetOff> STREAM_CODEC = StreamCodec.unit(new GetOff());

        @Override
        public CustomPacketPayload.Type<GetOff> type() {
            return TYPE;
        }
    }

    private static void handleDropTnt(DropTnt payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof FbEntity base) {
            base.dropTnt(player);
        }
    }

    /** Ctrl + left click: asks the server to drop one lit TNT from the base the player is riding. */
    public record DropTnt() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<DropTnt> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "drop_tnt"));
        public static final StreamCodec<ByteBuf, DropTnt> STREAM_CODEC = StreamCodec.unit(new DropTnt());

        @Override
        public CustomPacketPayload.Type<DropTnt> type() {
            return TYPE;
        }
    }

    private static void handleOpenPanel(OpenPanel payload, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player && player.getVehicle() instanceof FbEntity base) {
            base.openPanel(player, FbPanelMenu.FUEL_CHEST);
        }
    }

    /** Ctrl+P: asks the server to open the control panel of the base the player is riding, on the fuel chest. */
    public record OpenPanel() implements CustomPacketPayload {
        public static final CustomPacketPayload.Type<OpenPanel> TYPE =
                new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(FloatingBase.MODID, "open_panel"));
        public static final StreamCodec<ByteBuf, OpenPanel> STREAM_CODEC = StreamCodec.unit(new OpenPanel());

        @Override
        public CustomPacketPayload.Type<OpenPanel> type() {
            return TYPE;
        }
    }
}
