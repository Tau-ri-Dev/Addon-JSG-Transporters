package dev.tauri.jsgtransporters.common.packet.packets;

import dev.tauri.jsgcore.common.packet.packets.JSGPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent.Context;

public class LanteanTransporterGuiOpenToClient extends JSGPacket {

    public LanteanTransporterGuiOpenToClient() {
    }

    protected BlockPos transporterPos;
    private boolean displayGui;

    public LanteanTransporterGuiOpenToClient(BlockPos transporterPos) {
        this.transporterPos = transporterPos;
        this.displayGui = true;
    }

    public LanteanTransporterGuiOpenToClient(FriendlyByteBuf buf) {
        super(buf);
    }

    @Override
    public void fromBytes(FriendlyByteBuf buf) {
        transporterPos = buf.readBlockPos();
        displayGui = buf.readBoolean();
    }

    @Override
    public void handle(Context ctx) {
        ctx.setPacketHandled(true);
        ctx.enqueueWork(() -> {
            if (displayGui) {
                LanteanTransporterGuiOpenHandler.openGui(transporterPos);
            }
        });
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(transporterPos);
        buf.writeBoolean(displayGui);
    }



}
