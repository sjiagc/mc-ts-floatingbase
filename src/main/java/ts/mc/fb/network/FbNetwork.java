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
