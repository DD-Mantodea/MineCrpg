package com.mantodea.minecrpg.engine.region;

import java.util.Objects;
import java.util.UUID;

public record SpawnRequest(
    SpawnDefinition spawn,
    UUID ownerId,
    boolean persistent
) {
    public SpawnRequest {
        Objects.requireNonNull(spawn, "spawn cannot be null");
        Objects.requireNonNull(ownerId, "ownerId cannot be null");
    }
}
