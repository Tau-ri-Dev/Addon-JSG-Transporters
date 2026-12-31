package dev.tauri.jsgtransporters.common.lantean_transporter.network;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nonnull;

import dev.tauri.jsgtransporters.JSGTransporters;
import dev.tauri.jsgtransporters.common.config.JSGTConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

public class LanteanTransporterNetwork extends SavedData {
    public static LanteanTransporterNetwork INSTANCE = new LanteanTransporterNetwork();
    public static final String DATA_NAME = JSGTransporters.MOD_ID + "_lantean_transporters";

    public void register(@Nonnull  DimensionDataStorage storage) {
        INSTANCE = this;
        storage.computeIfAbsent(INSTANCE::load, () -> INSTANCE, DATA_NAME);
    }

    public LanteanTransporterNetwork() {
    }

    private final Map<UUID, Set<LanteanTransporterPos>> TRANSPORTERS_BY_NETWORK_UUID = new HashMap<>();
    private final Map<UUID, Map<LanteanTransporterPos, List<LanteanTransporterPos>>> TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID = new HashMap<>();

    public Map<UUID, Set<LanteanTransporterPos>> getReachableByNetwork(LanteanTransporterPos pos, int maxDepth) {
        Map<UUID, Set<LanteanTransporterPos>> reachable = new HashMap<>();
        for (UUID networkUUID : pos.getBlockEntity().getNetworks()) {
            if (networkUUID == null) continue;
            reachable.put(networkUUID, getReachableInNetwork(pos, networkUUID, maxDepth));
        }
        return reachable;
    }

    public Set<LanteanTransporterPos> getReachableInNetwork(LanteanTransporterPos pos, UUID networkUUID, int maxDepth) {
        if (!Objects.requireNonNull(TRANSPORTERS_BY_NETWORK_UUID.get(networkUUID)).contains(pos)) {
            throw new IllegalArgumentException("Transporter " + pos + " is not registered in network " + networkUUID);
        }
        Set<LanteanTransporterPos> visited = new HashSet<>();
        visited.add(pos);
        LinkedList<Map.Entry<Integer, LanteanTransporterPos>> queue = new LinkedList<>();
        queue.add(Map.entry(0, pos));
        while (!queue.isEmpty() && maxDepth > 0) {
            var currentEntry = queue.poll();
            int entryDepth = currentEntry.getKey();
            if (entryDepth > maxDepth) {
                continue;
            }
            LanteanTransporterPos current = currentEntry.getValue();
            List<LanteanTransporterPos> neighbors = TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.getOrDefault(networkUUID, Map.of()).getOrDefault(current, List.of());
            for (LanteanTransporterPos neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(Map.entry(entryDepth + 1, neighbor));
                }
            }
            maxDepth--;
        }
        visited.remove(pos);
        return visited;
    }

    public void putTransporter(LanteanTransporterPos pos) {
        for (UUID networkUUID : pos.getBlockEntity().getNetworks()) {
            if (networkUUID == null) continue;
            putTransporter(pos, networkUUID);
        }
    }

    public void putTransporter(LanteanTransporterPos pos, UUID networkUUID) {
        insertTransporter(pos, networkUUID);
        TRANSPORTERS_BY_NETWORK_UUID.get(networkUUID).parallelStream()
                .filter(otherPos -> !otherPos.equals(pos)
                                 && otherPos.dimension.equals(pos.dimension)
                                 && otherPos.transporterPos.closerThan(pos.transporterPos, JSGTConfig.General.lanteanTransporterMaxGraphEdgeLength.get()))
                .forEach(otherPos -> insertTransporterConnection(pos, otherPos, networkUUID));
        setDirty();
    }

    private void insertTransporter(LanteanTransporterPos pos, UUID networkUUID){
        TRANSPORTERS_BY_NETWORK_UUID.computeIfAbsent(networkUUID, k -> new HashSet<>()).add(pos);
    }

    private void insertTransporterConnection(LanteanTransporterPos pos, LanteanTransporterPos target, UUID networkUUID) {
        Optional.ofNullable(TRANSPORTERS_BY_NETWORK_UUID.get(networkUUID)).ifPresentOrElse(l -> {
            if (!l.contains(pos)) throw new IllegalArgumentException("Transporter " + pos + " is not registered in network " + networkUUID);
            if (!l.contains(target)) throw new IllegalArgumentException("Transporter " + target + " is not registered in network " + networkUUID);
        }, () -> {
            throw new IllegalArgumentException("Network " + networkUUID + " is not registered");
        });
        var network = TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.computeIfAbsent(networkUUID, k -> new HashMap<>());
        network.computeIfAbsent(pos, k -> new LinkedList<>()).add(target);
        network.computeIfAbsent(target, k -> new LinkedList<>()).add(pos);
    }

    public void removeTransporter(LanteanTransporterPos pos) {
        removeTransporter(pos, true);
    }

    public void removeTransporter(LanteanTransporterPos pos, UUID networkUUID) {
        removeTransporter(pos, networkUUID, true);
    }

    public void removeTransporter(LanteanTransporterPos pos, boolean cleanUp) {
        for (UUID networkUUID : pos.getBlockEntity().getNetworks()) {
            if (networkUUID == null) continue;
            removeTransporter(pos, networkUUID, cleanUp);
        }
    }

    public void removeTransporter(LanteanTransporterPos pos, UUID networkUUID, boolean cleanUp) {
        Objects.requireNonNull(TRANSPORTERS_BY_NETWORK_UUID.get(networkUUID), "Network " + networkUUID + " is not registered").remove(pos);
        var outEdges = TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.getOrDefault(networkUUID, Map.of()).getOrDefault(pos, List.of());
        for (var target : outEdges) {
            Optional.ofNullable(TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.getOrDefault(networkUUID, Map.of()).get(target)).ifPresent(m -> m.remove(pos));
        }
        if (cleanUp) {
            if (TRANSPORTERS_BY_NETWORK_UUID.get(networkUUID).isEmpty()) {
                TRANSPORTERS_BY_NETWORK_UUID.remove(networkUUID);
                TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.remove(networkUUID);
            } else{
                var networkConnections = TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.get(networkUUID);
                for (var neigbour : outEdges) {
                    var neighbNeigbs = networkConnections.get(neigbour);
                    if (neighbNeigbs == null) continue;
                    if (neighbNeigbs.isEmpty()) {
                        networkConnections.remove(neigbour);
                    }
                }
                if (networkConnections.isEmpty()) {
                    TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.remove(networkUUID);
                }
            }
        }
        setDirty();
    }

    public void renameTransporter(LanteanTransporterPos pos, String newName) {
        var reachable = getReachableByNetwork(pos, 1);
        removeTransporter(pos, false);
        for (UUID networkUUID : reachable.keySet()) {
            insertTransporter(pos, networkUUID);
            for (LanteanTransporterPos target : reachable.get(networkUUID)) {
                insertTransporterConnection(pos, target, networkUUID);
            }
        }
        setDirty();
    }

    public LanteanTransporterNetwork load(CompoundTag compound) {
        INSTANCE.fromNBT(compound);
        return INSTANCE;
    }

    public void fromNBT(CompoundTag compound) {
        TRANSPORTERS_BY_NETWORK_UUID.clear();
        TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.clear();
        var networksCompound = compound.getCompound("networks");
        networksCompound.getAllKeys().forEach(key -> {
            var networkUUID = UUID.fromString(key);
            var networkCompound = networksCompound.getCompound(key);

            if (networkCompound.contains("transporters", 9)) {
                var transporters = networkCompound.getList("transporters", 10);
                for (int i = 0; i < transporters.size(); i++) {
                    insertTransporter(new LanteanTransporterPos(transporters.getCompound(i)), networkUUID);
                }
            }

            if (networkCompound.contains("edges", 9)) {
                var edges = networkCompound.getList("edges", 10);
                for (int i = 0; i < edges.size(); i++) {
                    var edge = edges.getCompound(i);
                    var pos = new LanteanTransporterPos(edge.getCompound("pos"));
                    var target = new LanteanTransporterPos(edge.getCompound("target"));
                    if (!TRANSPORTERS_BY_NETWORK_UUID.getOrDefault(networkUUID, Set.of()).contains(pos)) {
                        insertTransporter(pos, networkUUID);
                    }
                    if (!TRANSPORTERS_BY_NETWORK_UUID.getOrDefault(networkUUID, Set.of()).contains(target)) {
                        insertTransporter(target, networkUUID);
                    }
                    insertTransporterConnection(pos, target, networkUUID);
                }
                return;
            }
        });
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag pCompoundTag) {
        JSGTransporters.logger.info("Saving LANTEAN TRANSPORTER NETWORK: Started");
        CompoundTag networksCompound = new CompoundTag();
        TRANSPORTERS_BY_NETWORK_UUID.keySet().stream().sorted().forEach(networkUUID -> {
            var networkCompound = new CompoundTag();
            var transporterList = new ListTag();
            TRANSPORTERS_BY_NETWORK_UUID.getOrDefault(networkUUID, Set.of()).stream()
                    .sorted()
                    .forEach(pos -> transporterList.add(pos.serializeNBT()));
            networkCompound.put("transporters", transporterList);

            var connections = TRANSPORTERS_CONNECTIONS_BY_NETWORK_UUID.getOrDefault(networkUUID, Map.of());
            var edgesList = new ListTag();
            var visited = new HashSet<LanteanTransporterPos>();
            for (var pos : TRANSPORTERS_BY_NETWORK_UUID.getOrDefault(networkUUID, Set.of()).stream()
                    .sorted()
                    .toList()) {
                for (var target : connections.getOrDefault(pos, List.of()).stream()
                        .sorted()
                        .toList()) {
                    if (!visited.contains(target)) {
                        var edgeCompound = new CompoundTag();
                        edgeCompound.put("pos", pos.serializeNBT());
                        edgeCompound.put("target", target.serializeNBT());
                        edgesList.add(edgeCompound);
                    }
                }
                visited.add(pos);
            }
            networkCompound.put("edges", edgesList);
            networksCompound.put(networkUUID.toString(), networkCompound);
        });
        pCompoundTag.put("networks", networksCompound);
        JSGTransporters.logger.info("Saving LANTEAN TRANSPORTER NETWORK: Done");
        return pCompoundTag;
    }
}
