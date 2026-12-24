package com.mantodea.minecrpg.engine.content;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record Placement(
    UUID entityGuid,
    UUID rootTemplateGuid,
    ResourceLocation dimension,
    Vec3 position,
    float yaw,
    UUID regionGuid
) {
    public Placement {
        Objects.requireNonNull(entityGuid, "entityGuid cannot be null");
        Objects.requireNonNull(rootTemplateGuid, "rootTemplateGuid cannot be null");
        Objects.requireNonNull(dimension, "dimension cannot be null");
        Objects.requireNonNull(position, "position cannot be null");

        if (!Double.isFinite(position.x) || !Double.isFinite(position.y) || !Double.isFinite(position.z))
            throw new IllegalArgumentException("placement position must be finite");
    }
}
