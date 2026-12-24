package com.mantodea.minecrpg.engine.region;

import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public record SpawnRequest(
    SpawnDefinition spawn,
    ResourceLocation ownerId,
    boolean persistent
) {
    public SpawnRequest {
        Objects.requireNonNull(spawn, "spawn cannot be null");
        Objects.requireNonNull(ownerId, "ownerId cannot be null");
    }
}
