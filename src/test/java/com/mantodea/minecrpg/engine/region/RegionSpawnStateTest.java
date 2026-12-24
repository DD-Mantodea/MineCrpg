package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;

class RegionSpawnStateTest {
    @Test
    void roundTripsSpawnedEntityOwnership() {
        var entityId = UUID.randomUUID();
        var state = new RegionSpawnState();
        state.put(new SpawnedEntity(
            entityId,
            ResourceLocation.fromNamespaceAndPath("minecrpg", "spawn"),
            ResourceLocation.fromNamespaceAndPath("minecrpg", "region"),
            ResourceLocation.fromNamespaceAndPath("minecrpg", "encounter"),
            true
        ));

        var restored = new RegionSpawnState();
        restored.deserializeNBT(null, state.serializeNBT(null));

        assertEquals(1, restored.all().size());
        var entry = restored.all().getFirst();
        assertEquals(entityId, entry.entityId());
        assertEquals("encounter", entry.ownerId().getPath());
        assertTrue(entry.persistent());
    }
}
