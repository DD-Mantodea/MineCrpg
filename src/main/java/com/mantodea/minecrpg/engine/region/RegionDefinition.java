package com.mantodea.minecrpg.engine.region;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public record RegionDefinition(
    ResourceLocation id,
    ResourceLocation dimension,
    AABB bounds,
    ResourceLocation parentId,
    UUID rootTemplateGuid,
    UUID entityGuid
) {
    public RegionDefinition(
        ResourceLocation id,
        ResourceLocation dimension,
        AABB bounds,
        ResourceLocation parentId
    ) {
        this(id, dimension, bounds, parentId, null, null);
    }

    public RegionDefinition {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(dimension, "dimension cannot be null");
        Objects.requireNonNull(bounds, "bounds cannot be null");

        if (id.equals(parentId))
            throw new IllegalArgumentException("Region cannot be its own parent: " + id);

        if (!Double.isFinite(bounds.minX) || !Double.isFinite(bounds.minY) || !Double.isFinite(bounds.minZ)
            || !Double.isFinite(bounds.maxX) || !Double.isFinite(bounds.maxY) || !Double.isFinite(bounds.maxZ))
            throw new IllegalArgumentException("Region bounds must be finite");

        if (bounds.minX > bounds.maxX || bounds.minY > bounds.maxY || bounds.minZ > bounds.maxZ)
            throw new IllegalArgumentException("Region bounds are inverted");
    }

    public boolean contains(double x, double y, double z) {
        return x >= bounds.minX && x <= bounds.maxX
            && y >= bounds.minY && y <= bounds.maxY
            && z >= bounds.minZ && z <= bounds.maxZ;
    }

    public boolean containsBounds(AABB other) {
        return other.minX >= bounds.minX && other.maxX <= bounds.maxX
            && other.minY >= bounds.minY && other.maxY <= bounds.maxY
            && other.minZ >= bounds.minZ && other.maxZ <= bounds.maxZ;
    }

    boolean overlaps(AABB other) {
        return bounds.maxX >= other.minX && bounds.minX <= other.maxX
            && bounds.maxY >= other.minY && bounds.minY <= other.maxY
            && bounds.maxZ >= other.minZ && bounds.minZ <= other.maxZ;
    }

    public boolean hasParent() {
        return parentId != null;
    }
}
