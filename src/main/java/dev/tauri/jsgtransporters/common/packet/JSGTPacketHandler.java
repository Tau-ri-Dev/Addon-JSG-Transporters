package dev.tauri.jsgtransporters.common.packet;

import dev.tauri.jsgcore.common.packet.SimplePacketHandler;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterData;
import dev.tauri.jsgtransporters.common.packet.packets.CPButtonClickedToServer;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTranporterDataRequestPacketToServer;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterDataPacketToClient;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterDialRequestToServer;
import dev.tauri.jsgtransporters.common.packet.packets.LanteanTransporterGuiOpenToClient;
import dev.tauri.jsgtransporters.common.packet.packets.SaveRingsSettingsToServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;

@SuppressWarnings("unused")
public class JSGTPacketHandler {

    private static final SimplePacketHandler HANDLER = new SimplePacketHandler(JSGMapping.rl(JSGTransporters.MOD_ID, "main"), "1.0");

    public static void sendToServer(Object packet) {
        HANDLER.sendToServer(packet);
    }

    public static void sendToClient(Object packet, PacketDistributor.TargetPoint point) {
        HANDLER.sendToClient(packet, point);
    }

    public static void sendTo(Object packet, ServerPlayer player) {
        HANDLER.sendTo(packet, player);
    }

    public static void init() {
        int index = -1;
        // to server
        HANDLER.registerPacket(CPButtonClickedToServer.class, ++index, NetworkDirection.PLAY_TO_SERVER, CPButtonClickedToServer::new);
        HANDLER.registerPacket(SaveRingsSettingsToServer.class, ++index, NetworkDirection.PLAY_TO_SERVER, SaveRingsSettingsToServer::new);
        HANDLER.registerPacket(LanteanTranporterDataRequestPacketToServer.class, ++index, NetworkDirection.PLAY_TO_SERVER, LanteanTranporterDataRequestPacketToServer::new);
        HANDLER.registerPacket(LanteanTransporterDialRequestToServer.class, ++index, NetworkDirection.PLAY_TO_SERVER, LanteanTransporterDialRequestToServer::new);

        // to client
        HANDLER.registerPacket(LanteanTransporterDataPacketToClient.class, ++index, NetworkDirection.PLAY_TO_CLIENT, LanteanTransporterDataPacketToClient::new);
        HANDLER.registerPacket(LanteanTransporterGuiOpenToClient.class, ++index, NetworkDirection.PLAY_TO_CLIENT, LanteanTransporterGuiOpenToClient::new);
    }
}
