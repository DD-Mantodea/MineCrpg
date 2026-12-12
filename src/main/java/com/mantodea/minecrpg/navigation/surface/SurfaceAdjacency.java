package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;

public final class SurfaceAdjacency {
    private final HashMap<Integer, HashMap<Integer, SurfaceConnection>> connections = new HashMap<>();

    void add(SurfaceConnection connection) {
        var targets = connections.computeIfAbsent(connection.getFromSurfaceId(), k -> new HashMap<>());

        if (targets.putIfAbsent(connection.getToSurfaceId(), connection) != null)
            throw new IllegalStateException("Duplicate connection " + connection.getFromSurfaceId() + " -> " + connection.getToSurfaceId());
        
    }

    public Optional<SurfaceConnection> get(int fromSurfaceId, int toSurfaceId) {
        var targets = connections.get(fromSurfaceId);
        
        return targets == null ? Optional.empty() : Optional.ofNullable(targets.get(toSurfaceId));
    }

    public boolean areAdjacent(int surfaceA, int surfaceB) {
        return get(surfaceA, surfaceB).isPresent();
    }

    public ArrayList<SurfaceConnection> getConnections(int surfaceId) {
        var targets = connections.get(surfaceId);

        return targets == null ? new ArrayList<>() : new ArrayList<>(targets.values());
    }

    public int size() {
        var total = 0;

        for (var targets : connections.values())
            total += targets.size();

        return total;
    }
}
