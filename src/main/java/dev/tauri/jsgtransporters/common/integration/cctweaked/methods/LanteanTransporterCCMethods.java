package dev.tauri.jsgtransporters.common.integration.cctweaked.methods;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dev.tauri.jsgcore.common.integration.cctweaked.methods.AbstractCCMethods;
import dev.tauri.jsgtransporters.common.blockentity.lantean_transporter.LanteanTransporterBE;
import dev.tauri.jsgtransporters.common.config.JSGTConfig;
import dev.tauri.jsgtransporters.common.integration.cctweaked.CCDevicesRegistry;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterNetwork;
import dev.tauri.jsgtransporters.common.lantean_transporter.network.LanteanTransporterPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class LanteanTransporterCCMethods extends AbstractCCMethods<LanteanTransporterBE> {
    public LanteanTransporterCCMethods(BlockEntity tile) {
        super((LanteanTransporterBE)tile, CCDevicesRegistry.LANTEAN_TRANSPORTER);
    }

    protected Map<UUID, Set<LanteanTransporterPos>> getReachable() {
        return LanteanTransporterNetwork.INSTANCE.getReachableByNetwork(deviceTile.getNetworkPos(), JSGTConfig.General.lanteanTransporterMaxGraphTraversalDepth.get());
    }
    protected Set<LanteanTransporterPos> getReachable(UUID network) {
        return LanteanTransporterNetwork.INSTANCE.getReachableInNetwork(deviceTile.getNetworkPos(), network, JSGTConfig.General.lanteanTransporterMaxGraphTraversalDepth.get());
    }

    @LuaFunction(mainThread = true)
    public final Object[] dial(ILuaContext ctx, IArguments args) throws LuaException {
        UUID networkID = UUID.fromString(args.getString(0));
        UUID targetTransporterID = UUID.fromString(args.getString(1));
        Set<LanteanTransporterPos> reachable = Set.of();
        try {
            reachable = getReachable(networkID);
        } catch (IllegalArgumentException e) {
            throw new LuaException("Invalid network id");
        }
        var targetTransporter = reachable.parallelStream()
            .filter(p -> p.getTransporterId().equals(targetTransporterID))
            .findFirst()
            .orElseThrow(() -> new LuaException("Target transporter not present on network: "+networkID));
        var res = deviceTile.tryConnect(targetTransporter, null);
        return new Object[]{res.ok(), res.toString().toLowerCase(Locale.ROOT)};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getReachable(ILuaContext ctx, IArguments args) throws LuaException {
        Optional<UUID> network = args.optString(0).map(UUID::fromString);
        if (network.isPresent()) {
            try{
                return new Object[]{getReachable(network.get())};
            }
            catch (IllegalArgumentException e) {
                throw new LuaException("Invalid network id");
            }
        }
        return new Object[]{getReachable()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getEnergyStored() {
        return new Object[]{deviceTile.getEnergyStorage().getTrueEnergyStored()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getMaxEnergyStored() {
        return new Object[]{deviceTile.getEnergyStorage().getTrueMaxEnergyStored()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getName() {
        return new Object[]{deviceTile.getName()};
    }

    @LuaFunction(mainThread = true)
    public final void setName(ILuaContext ctx, IArguments args) throws LuaException {
        var name = args.getString(0);
        deviceTile.setName(name);
    }

    @LuaFunction(mainThread = true)
    public final Object[] getTransporterId() {
        return new Object[]{deviceTile.getTransporterId().toString()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getNetworks() {
        var networks = deviceTile.getNetworks();
        var networkNames = deviceTile.getNetworkNames();
        return new Object[]{IntStream.range(0, 3).boxed().mapMulti((i, cons)-> {
            if (networks[i] != null) {
                cons.accept(Map.of(
                    "networkId", networks[i].toString(),
                    "name", Optional.ofNullable(networkNames[i]).orElse(String.valueOf((char) ('A' + i)))
                ));
            }
        }).toList()};
    }

    @LuaFunction(mainThread = true)
    public final Object[] getDoorState() {
        // TODO
        return new Object[]{};
    }

    @LuaFunction(mainThread = true)
    public final Object[] openDoor() {
        // TODO
        return new Object[]{};
    }

    @LuaFunction(mainThread = true)
    public final Object[] closeDoor() {
        // TODO
        return new Object[]{};
    }


}
