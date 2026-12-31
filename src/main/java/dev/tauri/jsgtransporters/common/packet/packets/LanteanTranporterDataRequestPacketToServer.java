package dev.tauri.jsgtransporters.common.packet.packets;

import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterData;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import dev.tauri.jsgtransporters.common.packet.JSGTPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class LanteanTranporterDataRequestPacketToServer extends JSGPacket{
    protected LanteanTransporterPos networkPos;

    public LanteanTranporterDataRequestPacketToServer(LanteanTransporterPos networkPos) {
        this.networkPos = networkPos;
    }

    public LanteanTranporterDataRequestPacketToServer(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void fromBytes(FriendlyByteBuf arg0) {
        networkPos = new LanteanTransporterPos(arg0);
    }

    @Override
    public void handle(Context ctx) {
        ctx.setPacketHandled(true);
        ctx.enqueueWork(() -> {
            var sender = ctx.getSender();
            if (sender == null) return;
            var data = new LanteanTransporterData(networkPos.getBlockEntity());
            JSGTransporters.logger.debug("Sending LanteanTransporterDataPacketToClient with networks: {}", (Object)data.networks);
            JSGTPacketHandler.sendTo(new LanteanTransporterDataPacketToClient(data), sender);
        });
    }

    @Override
    public void toBytes(FriendlyByteBuf arg0) {
        networkPos.toBytes(arg0);
    }

}
