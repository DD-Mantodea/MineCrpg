package com.mantodea.minecrpg.navigation.graph;

import java.util.Objects;

import com.mantodea.minecrpg.navigation.surface.ContactRegion;
import com.mantodea.minecrpg.navigation.surface.ContactType;

public record NavPortal(int id, PatchRef from, PatchRef to, int fromVoxelY, int toVoxelY, ContactRegion region, boolean bypassHeight) {
    public NavPortal(int id, PatchRef from, PatchRef to, int fromVoxelY, int toVoxelY, ContactRegion region) {
        this(id, from, to, fromVoxelY, toVoxelY, region, false);
    }

    public NavPortal {
        Objects.requireNonNull(from, "from cannot be null.");

        Objects.requireNonNull(to, "to cannot be null.");

        Objects.requireNonNull(region, "region cannot be null.");

        if (from.equals(to))
            throw new IllegalArgumentException("A portal must connect two different patches.");

        if (region.type() == ContactType.OVERLAP)
            throw new IllegalArgumentException("A portal must be an EDGE or CORNER region.");
    }

    public boolean isPoint() {
        return region.type() == ContactType.CORNER;
    }

    public double midX() {
        return (region.minX() + region.maxX()) / 2.0;
    }

    public double midZ() {
        return (region.minZ() + region.maxZ()) / 2.0;
    }
}
