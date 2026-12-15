package com.mantodea.minecrpg.navigation.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.geometry.NavigationVoxel;

class CollisionSnapshotTest {
    @Test
    void conservativeRoundingKeepsBoxesAirtight() {
        assertEquals(1, NavigationVoxel.floorToVoxel(1.5 / NavigationVoxel.SIZE));

        assertEquals(2, NavigationVoxel.ceilToVoxel(1.5 / NavigationVoxel.SIZE));

        assertEquals(16, NavigationVoxel.floorToVoxel(1.0));

        assertEquals(16, NavigationVoxel.ceilToVoxel(1.0));

        var builder = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        var boxes = new ArrayList<VoxelBox>();

        var minX = NavigationVoxel.floorToVoxel(0.0);

        var maxX = NavigationVoxel.ceilToVoxel(0.5);

        var minY = NavigationVoxel.floorToVoxel(0.0);

        var maxY = NavigationVoxel.ceilToVoxel(1.5 / NavigationVoxel.SIZE);

        var minZ = NavigationVoxel.floorToVoxel(0.0);

        var maxZ = NavigationVoxel.ceilToVoxel(1.0);

        if (minX < maxX && minY < maxY && minZ < maxZ)
            boxes.add(new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ));

        builder.addBlock(0, 0, 0, boxes);

        var snapshot = builder.build();

        var result = snapshot.query(0, 0, 16, 16);

        assertEquals(1, result.size());

        assertEquals(2, result.get(0).maxY());
    }

    @Test
    void zeroVolumeBoxesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new VoxelBox(0, 0, 0, 0, 1, 1));

        assertThrows(IllegalArgumentException.class, () -> new VoxelBox(0, 0, 0, 1, 0, 1));

        assertThrows(IllegalArgumentException.class, () -> new VoxelBox(0, 0, 0, 1, 1, 0));
    }

    @Test
    void fullBlocksMergeIntoYRunsAndQueryMatchesPerBlock() {
        var builder = CollisionSnapshot.builder(0, 0, 0, 1, 1, 0);

        var full = new VoxelBox(0, 0, 0, 16, 16, 16);

        builder.addBlock(0, 0, 0, new ArrayList<>(java.util.List.of(full)));

        builder.addBlock(0, 1, 0, new ArrayList<>(java.util.List.of(new VoxelBox(0, 16, 0, 16, 32, 16))));

        var detail = new VoxelBox(16, 0, 0, 24, 8, 8);

        builder.addBlock(1, 0, 0, new ArrayList<>(java.util.List.of(detail)));

        var snapshot = builder.build();

        var boxes = snapshot.query(0, 0, 32, 16);

        assertTrue(boxes.contains(new VoxelBox(0, 0, 0, 16, 32, 16)));

        assertTrue(boxes.contains(detail));

        assertEquals(2, boxes.size());

        var partial = snapshot.query(0, 0, 16, 16);

        assertEquals(1, partial.size());

        assertEquals(new VoxelBox(0, 0, 0, 16, 32, 16), partial.get(0));

        assertTrue(snapshot.query(32, 0, 48, 16).isEmpty());

        assertTrue(snapshot.query(16, 0, 16, 16).isEmpty());
    }

    @Test
    void detailBoxSpillingAcrossColumnsIsStillFoundOnce() {
        var builder = CollisionSnapshot.builder(0, 0, 0, 1, 0, 0);

        var box = new VoxelBox(12, 0, 0, 20, 8, 16);

        builder.addBlock(0, 0, 0, new ArrayList<>(java.util.List.of(box)));

        var snapshot = builder.build();

        var result = snapshot.query(16, 0, 17, 16);

        assertEquals(1, result.size());

        assertEquals(box, result.get(0));
    }

    @Test
    void builderRejectsOutOfRangeBlocks() {
        var builder = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        assertThrows(IllegalArgumentException.class, () -> builder.addBlock(1, 0, 0, new ArrayList<>()));
    }
}
