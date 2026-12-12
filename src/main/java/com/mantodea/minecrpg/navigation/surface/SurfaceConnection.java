package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

public class SurfaceConnection {
    private final int fromSurfaceId;

    private final int toSurfaceId;

    private final int fromVoxelY;

    private final int toVoxelY;

    private final ArrayList<ContactRegion> regions;

    public SurfaceConnection(int fromSurfaceId, int toSurfaceId, int fromVoxelY, int toVoxelY, ArrayList<ContactRegion> regions) {
        Objects.requireNonNull(regions, "Regions must be non-null");
    
        if (fromSurfaceId == toSurfaceId)
            throw new IllegalArgumentException("From and to surfaces must be different");

        if (regions.isEmpty())
            throw new IllegalArgumentException("A connection needs at least one region");
        
        this.fromSurfaceId = fromSurfaceId;
        this.toSurfaceId = toSurfaceId;
        this.fromVoxelY = fromVoxelY;
        this.toVoxelY = toVoxelY;
        this.regions = new ArrayList<>(regions);
    }

    public int getFromSurfaceId() {
        return fromSurfaceId;
    }

    public int getToSurfaceId() {
        return toSurfaceId;
    }

    public int getFromVoxelY() {
        return fromVoxelY;
    }

    public int getToVoxelY() {
        return toVoxelY;
    }

    public int heightDelta() {
        return toVoxelY - fromVoxelY;
    }

    public ArrayList<ContactRegion> getRegions() {
        return new ArrayList<>(regions);
    }

    public SurfaceConnection reversed() {
        return new SurfaceConnection(toSurfaceId, fromSurfaceId, toVoxelY, fromVoxelY, regions.stream().map(ContactRegion::reversed).collect(Collectors.toCollection(ArrayList::new)));
    }
}
