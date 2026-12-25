package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class RegionSpawnStateTest {
    @Test
    void roundTripsSpawnedEntityOwnership() {
        var entityId = UUID.randomUUID();
        var spawnId = UUID.fromString("60000000-0000-0000-0000-000000000001");
        var regionId = UUID.fromString("60000000-0000-0000-0000-000000000002");
        var ownerId = UUID.fromString("60000000-0000-0000-0000-000000000003");
        var state = new RegionSpawnState();
        state.put(new SpawnedEntity(
            entityId,
            spawnId,
            regionId,
            ownerId,
            true
        ));

        var restored = new RegionSpawnState();
        restored.deserializeNBT(null, state.serializeNBT(null));

        assertEquals(1, restored.all().size());
        var entry = restored.all().getFirst();
        assertEquals(entityId, entry.entityId());
        assertEquals(spawnId, entry.spawnId());
        assertEquals(regionId, entry.regionId());
        assertEquals(ownerId, entry.ownerId());
        assertTrue(entry.persistent());
    }
}
