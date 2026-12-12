package com.mantodea.minecrpg.navigation.graph;

import java.util.Objects;

import com.mantodea.minecrpg.navigation.surface.ContactRegion;
import com.mantodea.minecrpg.navigation.surface.ContactType;

public record NavPortal(int id, PatchRef from, PatchRef to, int fromVoxelY, int toVoxelY, ContactRegion region) {
    public NavPortal {
        Objects.requireNonNull(from, "From must be non-null");

        Objects.requireNonNull(to, "To must be non-null");

        Objects.requireNonNull(region, "Region must be non-null");

        if (from.equals(to))
            throw new IllegalArgumentException("A portal must connect two different patches.");

        if (region.type() != ContactType.EDGE)
            throw new IllegalArgumentException("A portal must be an EDGE region.");
    }

    public double midX() {
        return (region.minX() + region.maxX()) / 2.0;
    }

    public double midZ() {
        return (region.minZ() + region.maxZ()) / 2.0;
    }
}
