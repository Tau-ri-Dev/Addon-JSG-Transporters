package dev.tauri.jsgtransporters.common.packet.packets;

import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class LanteanTransporterDialRequestToServer extends JSGPacket {

    public LanteanTransporterPos localPos;
    public LanteanTransporterPos remotePos;

    public LanteanTransporterDialRequestToServer(LanteanTransporterPos localPos, LanteanTransporterPos remotePos) {
        this.localPos = localPos;
        this.remotePos = remotePos;
    }

    public LanteanTransporterDialRequestToServer(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        localPos = new LanteanTransporterPos(buf);
        remotePos = new LanteanTransporterPos(buf);
    }

    @Override
    public void handle(Context ctx) {
        ctx.setPacketHandled(true);
        ctx.enqueueWork(() -> {
            localPos.getBlockEntity().tryConnect(remotePos, ctx.getSender());
        });
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        localPos.toBytes(buf);
        remotePos.toBytes(buf);
    }

}
