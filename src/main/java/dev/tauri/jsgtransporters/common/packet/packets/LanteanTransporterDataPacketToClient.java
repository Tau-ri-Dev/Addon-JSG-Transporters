package dev.tauri.jsgtransporters.common.packet.packets;

import java.util.Optional;

import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import dev.tauri.jsgtransporters.client.screen.lantean_transporter.LanteanTransporterGUI;
import dev.tauri.jsgtransporters.common.lantean_transporter.LanteanTransporterData;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

/**
 * LanteanTranporterDataPacketToClient
 */
public class LanteanTransporterDataPacketToClient extends JSGPacket {

    protected LanteanTransporterData data;

    public LanteanTransporterDataPacketToClient(LanteanTransporterData data) {
        this.data = data;
    }

    public LanteanTransporterDataPacketToClient(FriendlyByteBuf buf) {
        fromBytes(buf);
    }

    public void toBytes(FriendlyByteBuf buf) {
        data.toBytes(buf);
    }

    public void fromBytes(FriendlyByteBuf buf) {
        data = new LanteanTransporterData(buf);
    }

    @Override
    public void handle(Context ctx) {
        ctx.setPacketHandled(true);
        ctx.enqueueWork(() -> getGUI().ifPresent(gui -> gui.setData(data)));
    }

    public Optional<LanteanTransporterGUI> getGUI() {
        if (!(Minecraft.getInstance().screen instanceof LanteanTransporterGUI gui))
            return Optional.empty();
        return Optional.of(gui);
    }

}
