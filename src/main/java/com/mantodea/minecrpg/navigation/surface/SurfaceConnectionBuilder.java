package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.VoxelRect;
import com.mantodea.minecrpg.navigation.spatial.PatchSpatialIndex;

public final class SurfaceConnectionBuilder {
    private SurfaceConnectionBuilder() {}

    public static SurfaceAdjacency build(SurfaceManager manager) {
        Objects.requireNonNull(manager, "Manager must be non-null");

        return build(manager, PatchSpatialIndex.build(manager));
    }

    public static SurfaceAdjacency build(SurfaceManager manager, PatchSpatialIndex index) {
        Objects.requireNonNull(manager, "Manager must be non-null");

        Objects.requireNonNull(index, "index cannot be null");

        var regionsByPair = new HashMap<PairKey, ArrayList<ContactRegion>>();

        for (var cell : index.cells()) {
            var entries = index.entriesInCell(cell.x(), cell.z());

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

                    if (PatchSpatialIndex.cellX(region.minX()) != cell.x()
                        || PatchSpatialIndex.cellZ(region.minZ()) != cell.z())
                        continue;

                    regionsByPair.computeIfAbsent(new PairKey(from.surfaceId(), to.surfaceId()), ignored -> new ArrayList<>())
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

    private record PairKey(int from, int to) {}
}

