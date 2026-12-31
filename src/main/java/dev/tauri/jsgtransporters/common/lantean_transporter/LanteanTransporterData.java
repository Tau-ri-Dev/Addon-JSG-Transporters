package dev.tauri.jsgtransporters.common.lantean_transporter;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.config.JSGTConfig;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import net.minecraft.network.FriendlyByteBuf;

public class LanteanTransporterData {
    public LanteanTransporterPos pos;
    public UUID[] networks = new UUID[3];
    public Map<UUID, String> connectedNetworks;
    public Map<UUID, Set<LanteanTransporterPos>> reachableTransportersByNetwork;
    public boolean translated;

    public LanteanTransporterData(LanteanTransporterBE transporter) {
        this.pos = transporter.getNetworkPos();
        this.networks = transporter.getNetworks();
        this.connectedNetworks = transporter.getNetworkNamesByID();
        this.reachableTransportersByNetwork = LanteanTransporterBE.getNetwork().getReachableByNetwork(pos,
                JSGTConfig.General.lanteanTransporterMaxGraphTraversalDepth.get());
        this.translated = transporter.hasUpgrade(LanteanTransporterBE.LanteanTransporterUpgradeEnum.TRANSLATION);
    }

    public LanteanTransporterData() {
        this.pos = null;
        this.connectedNetworks = Map.of();
        this.reachableTransportersByNetwork = Map.of();
        this.translated = false;
    }

    public LanteanTransporterData(FriendlyByteBuf buf) {
        fromBytes(buf);
    }

    public void toBytes(FriendlyByteBuf buf) {
        pos.toBytes(buf);
        for (var id : networks) {
            if (id == null) {
                buf.writeBoolean(false);
                continue;
            }
            buf.writeBoolean(true);
            buf.writeUUID(id);
        }
        buf.writeMap(connectedNetworks, FriendlyByteBuf::writeUUID, FriendlyByteBuf::writeUtf);
        buf.writeMap(reachableTransportersByNetwork, FriendlyByteBuf::writeUUID, (networkBuf, transporters) -> {
            networkBuf.writeInt(transporters.size());
            transporters.stream().forEach(t -> t.toBytes(networkBuf));
        });
        buf.writeBoolean(translated);
    }

    private void fromBytes(FriendlyByteBuf buf) {
        this.pos = new LanteanTransporterPos(buf);
        for (int i = 0; i < networks.length; i++) {
            networks[i] = buf.readBoolean() ? buf.readUUID() : null;
        }
        this.connectedNetworks = buf.readMap(FriendlyByteBuf::readUUID, FriendlyByteBuf::readUtf);
        this.reachableTransportersByNetwork = buf.readMap(
                FriendlyByteBuf::readUUID,
                networkBuf -> {
                    int size = networkBuf.readInt();
                    Set<LanteanTransporterPos> transporters = new HashSet<>();
                    for (int i = 0; i < size; i++) {
                        transporters.add(new LanteanTransporterPos(networkBuf));
                    }
                    return transporters;
                });
        this.translated = buf.readBoolean();
    }
}
