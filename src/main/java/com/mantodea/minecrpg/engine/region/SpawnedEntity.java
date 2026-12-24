package com.mantodea.minecrpg.engine.region;

import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.ResourceLocation;

public record SpawnedEntity(
    UUID entityId,
    ResourceLocation spawnId,
    ResourceLocation regionId,
    ResourceLocation ownerId,
    boolean persistent
) {
    public SpawnedEntity {
        Objects.requireNonNull(entityId, "entityId cannot be null");
        Objects.requireNonNull(spawnId, "spawnId cannot be null");
        Objects.requireNonNull(regionId, "regionId cannot be null");
        Objects.requireNonNull(ownerId, "ownerId cannot be null");
    }
}
