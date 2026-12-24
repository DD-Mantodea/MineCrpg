package com.mantodea.minecrpg.engine.region;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

public record TriggerDefinition(
    ResourceLocation id,
    ResourceLocation regionId,
    ResourceLocation dimension,
    AABB bounds,
    boolean oneShot,
    UUID rootTemplateGuid,
    UUID entityGuid
) {
    public TriggerDefinition(
        ResourceLocation id,
        ResourceLocation regionId,
        ResourceLocation dimension,
        AABB bounds,
        boolean oneShot
    ) {
        this(id, regionId, dimension, bounds, oneShot, null, null);
    }

    public TriggerDefinition {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(regionId, "regionId cannot be null");
        Objects.requireNonNull(dimension, "dimension cannot be null");
        Objects.requireNonNull(bounds, "bounds cannot be null");

        if (!Double.isFinite(bounds.minX) || !Double.isFinite(bounds.minY) || !Double.isFinite(bounds.minZ)
            || !Double.isFinite(bounds.maxX) || !Double.isFinite(bounds.maxY) || !Double.isFinite(bounds.maxZ))
            throw new IllegalArgumentException("Trigger bounds must be finite");

        if (bounds.minX > bounds.maxX || bounds.minY > bounds.maxY || bounds.minZ > bounds.maxZ)
            throw new IllegalArgumentException("Trigger bounds are inverted");
    }

    public boolean contains(double x, double y, double z) {
        return x >= bounds.minX && x <= bounds.maxX
            && y >= bounds.minY && y <= bounds.maxY
            && z >= bounds.minZ && z <= bounds.maxZ;
    }
}
