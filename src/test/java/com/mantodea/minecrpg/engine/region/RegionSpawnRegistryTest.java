package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

class RegionSpawnRegistryTest {
    private static final ResourceLocation OVERWORLD =
        ResourceLocation.fromNamespaceAndPath("minecraft", "overworld");
    private static final ResourceLocation REGION =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "room");
    private static final ResourceLocation SPAWN =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "door_spawn");
    private static final ResourceLocation NPC_TYPE =
        ResourceLocation.fromNamespaceAndPath("xteamy_ruleset", "bandit");

    @AfterEach
    void clearRegistries() {
        RegionSpawnRegistry.clear();
        RegionRegistry.clear();
    }

    @Test
    void registersSpawnPointInsideRegion() {
        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 100, 30, 100), null));

        var spawn = new SpawnDefinition(
            SPAWN,
            REGION,
            OVERWORLD,
            new Vec3(15, 2, 15),
            90.0F,
            NPC_TYPE
        );

        RegionSpawnRegistry.register(spawn);

        assertTrue(RegionSpawnRegistry.get(SPAWN).isPresent());
        assertEquals(1, RegionSpawnRegistry.forDimension(OVERWORLD).size());
    }

    @Test
    void rejectsSpawnOutsideRegion() {
        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 100, 30, 100), null));

        var spawn = new SpawnDefinition(
            SPAWN,
            REGION,
            OVERWORLD,
            new Vec3(200, 2, 200),
            0.0F,
            NPC_TYPE
        );

        assertThrows(IllegalArgumentException.class, () -> RegionSpawnRegistry.register(spawn));
    }

    @Test
    void rejectsDuplicateAndUnknownRegion() {
        RegionRegistry.register(new RegionDefinition(REGION, OVERWORLD, box(0, 0, 0, 100, 30, 100), null));

        var spawn = new SpawnDefinition(
            SPAWN,
            REGION,
            OVERWORLD,
            new Vec3(15, 2, 15),
            0.0F,
            NPC_TYPE
        );
        RegionSpawnRegistry.register(spawn);

        assertThrows(IllegalArgumentException.class, () -> RegionSpawnRegistry.register(spawn));
        assertThrows(IllegalArgumentException.class, () -> RegionSpawnRegistry.register(new SpawnDefinition(
            ResourceLocation.fromNamespaceAndPath("minecrpg", "missing_spawn"),
            ResourceLocation.fromNamespaceAndPath("minecrpg", "missing_region"),
            OVERWORLD,
            Vec3.ZERO,
            0.0F,
            NPC_TYPE
        )));
    }

    private static AABB box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
