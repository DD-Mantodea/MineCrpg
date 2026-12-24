package com.mantodea.minecrpg.engine.region;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public record SpawnDefinition(
    ResourceLocation id,
    ResourceLocation regionId,
    ResourceLocation dimension,
    Vec3 position,
    float yaw,
    ResourceLocation npcTypeId,
    UUID rootTemplateGuid,
    UUID entityGuid
) {
    public SpawnDefinition(
        ResourceLocation id,
        ResourceLocation regionId,
        ResourceLocation dimension,
        Vec3 position,
        float yaw,
        ResourceLocation npcTypeId
    ) {
        this(id, regionId, dimension, position, yaw, npcTypeId, null, null);
    }

    public SpawnDefinition(
        ResourceLocation id,
        ResourceLocation regionId,
        ResourceLocation dimension,
        Vec3 position,
        float yaw,
        ResourceLocation npcTypeId,
        UUID rootTemplateGuid
    ) {
        this(id, regionId, dimension, position, yaw, npcTypeId, rootTemplateGuid, null);
    }

    public SpawnDefinition {
        Objects.requireNonNull(id, "id cannot be null");
        Objects.requireNonNull(regionId, "regionId cannot be null");
        Objects.requireNonNull(dimension, "dimension cannot be null");
        Objects.requireNonNull(position, "position cannot be null");
        Objects.requireNonNull(npcTypeId, "npcTypeId cannot be null");

        if (!Double.isFinite(position.x) || !Double.isFinite(position.y) || !Double.isFinite(position.z))
            throw new IllegalArgumentException("Spawn position must be finite");
    }
}
