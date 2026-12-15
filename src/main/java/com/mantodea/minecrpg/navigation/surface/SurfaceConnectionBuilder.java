package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

import com.mantodea.minecrpg.navigation.geometry.NavigationVoxel;
import com.mantodea.minecrpg.navigation.geometry.VoxelRect;

public final class SurfaceConnectionBuilder {
    private static final int CELL_SIZE = NavigationVoxel.SIZE * NavigationVoxel.SIZE;

    private SurfaceConnectionBuilder() {}

    public static SurfaceAdjacency build(SurfaceManager manager) {
        Objects.requireNonNull(manager, "Manager must be non-null");

        var grid = buildGrid(collectEntries(manager));

        var regionsByPair = new HashMap<PairKey, ArrayList<ContactRegion>>();

        for (var cell : grid.entrySet()) {
            var cellKey = cell.getKey();

            var entries = cell.getValue();

            for (var i = 0; i < entries.size(); i++) {
                for (var j = i + 1; j < entries.size(); j++) {
                    var a = entries.get(i);

                    var b = entries.get(j);

                    if (a.surfaceId() == b.surfaceId())
                        continue;

                    var from = a.surfaceId() < b.surfaceId() ? a : b;

                    var to = from == a ? b : a;

                    var region = tryConnect(from.bounds(), to.bounds(), from.patchIndex(), to.patchIndex());

                    if (region == null)
                        continue;

                    if (Math.floorDiv(region.minX(), CELL_SIZE) != cellKey.x() || Math.floorDiv(region.minZ(), CELL_SIZE) != cellKey.z())
                        continue;

                    regionsByPair.computeIfAbsent(new PairKey(from.surfaceId(), to.surfaceId()), k -> new ArrayList<>())
                        .add(region);
                }
            }
        }

        var adjacency = new SurfaceAdjacency();

        var pairs = new ArrayList<>(regionsByPair.keySet());

        pairs.sort(
            Comparator.comparingInt(PairKey::from)
                .thenComparingInt(PairKey::to)
        );

        for (var pair : pairs) {
            var fromSurface = manager.getSurfaceById(pair.from());

            var toSurface = manager.getSurfaceById(pair.to());

            var forward = new SurfaceConnection(fromSurface.getId(), toSurface.getId(), fromSurface.getVoxelY(), toSurface.getVoxelY(), prune(regionsByPair.get(pair)));

            adjacency.add(forward);

            adjacency.add(forward.reversed());
        }

        return adjacency;
    }

    private static HashMap<CellKey, ArrayList<PatchEntry>> buildGrid(ArrayList<PatchEntry> entries) {
        var grid = new HashMap<CellKey, ArrayList<PatchEntry>>();

        for (var entry : entries) {
            var bounds = entry.bounds();

            var minCellX = Math.floorDiv(bounds.minX(), CELL_SIZE);

            var maxCellX = Math.floorDiv(bounds.maxX(), CELL_SIZE);

            var minCellZ = Math.floorDiv(bounds.minZ(), CELL_SIZE);

            var maxCellZ = Math.floorDiv(bounds.maxZ(), CELL_SIZE);

            for (var cellX = minCellX; cellX <= maxCellX; cellX++)
                for (var cellZ = minCellZ; cellZ <= maxCellZ; cellZ++)
                    grid.computeIfAbsent(new CellKey(cellX, cellZ), k -> new ArrayList<>()).add(entry);
        }
        
        return grid;
    }

    private static ArrayList<PatchEntry> collectEntries(SurfaceManager manager) {
        var entries = new ArrayList<PatchEntry>();

        for (var surface : manager.getAllSurfaces()) {
            var patches = surface.getPatches();

            for (var i = 0; i < patches.size(); i++)
                entries.add(new PatchEntry(surface.getId(), i, surface.getVoxelY(), patches.get(i).bounds()));
        }

        return entries;
    }

    static ContactRegion tryConnect(VoxelRect a, VoxelRect b, int patchA, int patchB) {
        var minX = Math.max(a.minX(), b.minX());

        var maxX = Math.min(a.maxX(), b.maxX());

        var minZ = Math.max(a.minZ(), b.minZ());

        var maxZ = Math.min(a.maxZ(), b.maxZ());

        var dx = maxX - minX;

        var dz = maxZ - minZ;

        if (dx < 0 || dz < 0)
            return null;

        var type = dx > 0 && dz > 0
            ? ContactType.OVERLAP
            : dx > 0 || dz > 0
                ? ContactType.EDGE
                : ContactType.CORNER;

        return new ContactRegion(type, minX, minZ, maxX, maxZ, patchA, patchB);
    }

    private static ArrayList<ContactRegion> prune(ArrayList<ContactRegion> regions) {
        var result = new ArrayList<ContactRegion>(regions.size());

        for (var region : regions) {
            if (region.type() == ContactType.CORNER && isCoveredByLargerRegion(region, regions))
                continue;

            result.add(region);
        }

        result.sort(
            Comparator.comparingInt(ContactRegion::minX)
                .thenComparingInt(ContactRegion::minZ)
                .thenComparingInt(ContactRegion::maxX)
                .thenComparingInt(ContactRegion::maxZ)
                .thenComparingInt(ContactRegion::from)
                .thenComparingInt(ContactRegion::to)
        );

        return result;
    }

    private static boolean isCoveredByLargerRegion(ContactRegion corner, ArrayList<ContactRegion> regions) {
        for (var other : regions)
            if (other.type() != ContactType.CORNER && other.contains(corner.minX(), corner.minZ()))
                return true;

        return false;
    }

    private record PatchEntry(int surfaceId, int patchIndex, int voxelY, VoxelRect bounds) {}

    private record CellKey(int x, int z) {}

    private record PairKey(int from, int to) {}
}
