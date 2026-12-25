package com.mantodea.minecrpg.engine.region;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

class RegionRegistryTest {
    private static final ResourceLocation OVERWORLD =
        ResourceLocation.fromNamespaceAndPath("minecraft", "overworld");

    @AfterEach
    void clearRegions() {
        RegionRegistry.clear();
    }

    @Test
    void returnsMostSpecificNestedRegion() {
        var manor = region("manor", box(0, 0, 0, 100, 100, 100), null);
        var kitchen = region("kitchen", box(10, 0, 10, 20, 20, 20), manor.id());
        var table = region("table", box(12, 0, 12, 14, 2, 14), kitchen.id());

        RegionRegistry.register(manor);
        RegionRegistry.register(kitchen);
        RegionRegistry.register(table);

        assertEquals(table.id(), RegionRegistry.findAt(OVERWORLD, new Vec3(13, 1, 13)).orElseThrow().id());
        assertEquals(kitchen.id(), RegionRegistry.findAt(OVERWORLD, new Vec3(15, 1, 15)).orElseThrow().id());
        assertEquals(manor.id(), RegionRegistry.findAt(OVERWORLD, new Vec3(50, 1, 50)).orElseThrow().id());
        assertFalse(RegionRegistry.findAt(OVERWORLD, new Vec3(200, 1, 200)).isPresent());
    }

    @Test
    void separatesDimensions() {
        RegionRegistry.register(region("overworld_room", box(0, 0, 0, 10, 10, 10), null));

        assertTrue(RegionRegistry.findAt(OVERWORLD, new Vec3(5, 5, 5)).isPresent());
        assertFalse(RegionRegistry.findAt(
            ResourceLocation.fromNamespaceAndPath("minecraft", "the_nether"),
            new Vec3(5, 5, 5)
        ).isPresent());
    }

    @Test
    void rejectsOverlappingSiblings() {
        var left = region("left", box(0, 0, 0, 10, 10, 10), null);
        var right = region("right", box(10, 0, 0, 20, 10, 10), null);

        RegionRegistry.register(left);

        assertThrows(IllegalArgumentException.class, () -> RegionRegistry.register(right));
    }

    @Test
    void rejectsChildOutsideParent() {
        var parent = region("parent", box(0, 0, 0, 10, 10, 10), null);
        var child = region("child", box(5, 0, 0, 15, 10, 10), parent.id());

        RegionRegistry.register(parent);

        assertThrows(IllegalArgumentException.class, () -> RegionRegistry.register(child));
    }

    @Test
    void rejectsParentFromDifferentDimension() {
        var parent = region("parent", box(0, 0, 0, 10, 10, 10), null);
        var child = new RegionDefinition(
            id("child"),
            ResourceLocation.fromNamespaceAndPath("minecraft", "the_nether"),
            box(1, 1, 1, 2, 2, 2),
            parent.id()
        );

        RegionRegistry.register(parent);

        assertThrows(IllegalArgumentException.class, () -> RegionRegistry.register(child));
    }

    @Test
    void rejectsDuplicateAndUnknownParent() {
        var region = region("room", box(0, 0, 0, 10, 10, 10), null);
        RegionRegistry.register(region);

        assertThrows(IllegalArgumentException.class, () -> RegionRegistry.register(region));
        assertThrows(IllegalArgumentException.class, () -> RegionRegistry.register(
            region("child", box(1, 1, 1, 2, 2, 2), id("missing"))
        ));
    }

    private static RegionDefinition region(String path, AABB bounds, UUID parentId) {
        return new RegionDefinition(
            id(path),
            OVERWORLD,
            bounds,
            parentId
        );
    }

    private static UUID id(String path) {
        return UUID.nameUUIDFromBytes(("minecrpg:" + path).getBytes(StandardCharsets.UTF_8));
    }

    private static AABB box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
