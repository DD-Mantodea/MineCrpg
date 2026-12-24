package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;

class SpawnOwnershipTest {
    private static final ResourceLocation SPAWN =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "door_spawn");
    private static final ResourceLocation REGION =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "room");
    private static final ResourceLocation OWNER =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "encounter_1");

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
