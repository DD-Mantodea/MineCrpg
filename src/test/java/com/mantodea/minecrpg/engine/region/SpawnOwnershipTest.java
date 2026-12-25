package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class SpawnOwnershipTest {
    private static final UUID SPAWN = UUID.fromString("50000000-0000-0000-0000-000000000001");
    private static final UUID REGION = UUID.fromString("50000000-0000-0000-0000-000000000002");
    private static final UUID OWNER = UUID.fromString("50000000-0000-0000-0000-000000000003");

    @Test
    void tracksAndRemovesSpawnedEntitiesByOwnership() {
        var ownership = new SpawnOwnership();
        var entityId = UUID.randomUUID();
        var entry = new SpawnedEntity(entityId, SPAWN, REGION, OWNER, false);

        ownership.track(entry);

        assertEquals(1, ownership.bySpawn(SPAWN).size());
        assertEquals(1, ownership.byRegion(REGION).size());
        assertEquals(1, ownership.byOwner(OWNER).size());
        assertTrue(ownership.get(entityId).isPresent());

        var removed = ownership.remove(entityId);

        assertTrue(removed.isPresent());
        assertTrue(ownership.all().isEmpty());
    }
}
