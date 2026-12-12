package com.mantodea.minecrpg.navigation.surface;

import java.util.Objects;

public record ContactRegion(ContactType type, int minX, int minZ, int maxX, int maxZ, int from, int to) {
    public ContactRegion {
        Objects.requireNonNull(type, "Type must be non-null");

        if (minX > maxX || minZ > maxZ)
            throw new IllegalArgumentException("Invalid contact region bounds");

        var dx = maxX - minX;

        var dz = maxZ - minZ;

        var expected = dx > 0 && dz > 0
            ? ContactType.OVERLAP
            : dx > 0 || dz > 0
                ? ContactType.EDGE
                : ContactType.CORNER;
        
        if (type != expected)
            throw new IllegalArgumentException("Region shape does not match type " + type + ".");
    }

    public int edgeLength() {
        return type == ContactType.EDGE ? (maxX - minX) + (maxZ - minZ) : 0;
    }

    public boolean contains(int x, int z) {
        return x >= minX && x <= maxX && z >= minZ && z <= maxZ;
    }

    public ContactRegion reversed() {
        return new ContactRegion(type, minX, minZ, maxX, maxZ, to, from);
    }
}
