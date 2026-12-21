package com.mantodea.minecrpg.navigation.derive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.surface.ContactType;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.world.CollisionSnapshot;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

class NavMeshBuilderTest {
    @Test
    void standableFlagControlsSupportSurface() {
        var standable = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        addBlock(standable, 0, 0, 0, true);

        assertTrue(hasSurfaceAt(NavMeshBuilder.derive(standable.build(), 0, 1), 16));

        var blockedOnly = CollisionSnapshot.builder(0, 0, 0, 0, 0, 0);

        addBlock(blockedOnly, 0, 0, 0, false);

        assertTrue(NavMeshBuilder.derive(blockedOnly.build(), 0, 1).surfaces().getAllSurfaces().isEmpty());
    }

    @Test
    void tileSizeDoesNotChangeCoveredCells() {
        var builder = CollisionSnapshot.builder(0, 0, 0, 3, 2, 3);

        for (var x = 0; x <= 3; x++)
            for (var z = 0; z <= 3; z++)
                addBlock(builder, x, 0, z, true);

        for (var x = 1; x <= 2; x++)
            for (var z = 1; z <= 2; z++)
                addBlock(builder, x, 1, z, true);

        var snapshot = builder.build();

        var cells16 = cells(NavMeshBuilder.derive(snapshot, 2, 8, 16));

        var cells64 = cells(NavMeshBuilder.derive(snapshot, 2, 8, 64));

        var cells256 = cells(NavMeshBuilder.derive(snapshot, 2, 8, 256));

        assertTrue(cells16.equals(cells64) && cells64.equals(cells256));
    }

    @Test
    void overlapRelationsRemainAvailableForVerticalFlightEndpoints() {
        var builder = CollisionSnapshot.builder(0, -1, 0, 2, 2, 2);

        for (var x = 0; x <= 2; x++)
            for (var z = 0; z <= 2; z++)
                addBlock(builder, x, -1, z, true);

        addBlock(builder, 1, 1, 1, true);

        var mesh = NavMeshBuilder.derive(builder.build(), 0, 1);

        var hasOverlap = false;

        for (var surface : mesh.surfaces().getAllSurfaces())
            for (var connection : mesh.adjacency().getConnections(surface.getId()))
                for (var region : connection.getRegions())
                    if (region.type() == ContactType.OVERLAP)
                        hasOverlap = true;

        assertTrue(hasOverlap);
    }

    private static boolean hasSurfaceAt(NavMesh mesh, int voxelY) {
        for (var surface : mesh.surfaces().getAllSurfaces())
            if (surface.getVoxelY() == voxelY)
                return true;

        return false;
    }

    private static HashMap<Integer, ArrayList<String>> cells(NavMesh mesh) {
        var result = new HashMap<Integer, ArrayList<String>>();

        for (var surface : mesh.surfaces().getAllSurfaces()) {
            var list = result.computeIfAbsent(surface.getVoxelY(), ignored -> new ArrayList<>());

            for (var patch : surface.getPatches()) {
                var bounds = patch.bounds();

                for (var x = bounds.minX(); x < bounds.maxX(); x++)
                    for (var z = bounds.minZ(); z < bounds.maxZ(); z++)
                        list.add(x + ":" + z);
            }
        }

        for (var list : result.values())
            list.sort(String::compareTo);

        return result;
    }

    private static void addBlock(CollisionSnapshot.Builder builder, int blockX, int blockY, int blockZ, boolean standable) {
        var originX = blockX * 16;

        var originY = blockY * 16;

        var originZ = blockZ * 16;

        builder.addBlock(blockX, blockY, blockZ, new ArrayList<>(java.util.List.of(new VoxelBox(
            originX, originY, originZ,
            originX + 16, originY + 16, originZ + 16, standable
        ))));
    }
}
