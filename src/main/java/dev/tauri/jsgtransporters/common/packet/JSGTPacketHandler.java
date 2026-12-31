package dev.tauri.jsgtransporters.common.packet;

import dev.tauri.jsgcore.common.packet.SimplePacketHandler;
import dev.tauri.jsgcore.mapping.JSGMapping;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.packet.packets.*;
import net.minecraft.server.level.ServerPlayer;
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
        // to server
        HANDLER.registerPacketToServer(CPButtonClickedToServer.class);
        HANDLER.registerPacketToServer(SaveRingsSettingsToServer.class);
        HANDLER.registerPacketToServer(LanteanTransporterDataRequestPacketToServer.class);
        HANDLER.registerPacketToServer(LanteanTransporterDialRequestToServer.class);

        // to client
        HANDLER.registerPacketToClient(LanteanTransporterDataPacketToClient.class);
        HANDLER.registerPacketToClient(LanteanTransporterGuiOpenToClient.class);
    }
}
