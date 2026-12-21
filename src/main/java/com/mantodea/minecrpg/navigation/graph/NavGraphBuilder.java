package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.navigation.geometry.VoxelRect;
import com.mantodea.minecrpg.navigation.surface.ContactRegion;
import com.mantodea.minecrpg.navigation.surface.ContactType;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceAdjacency;
import com.mantodea.minecrpg.navigation.surface.SurfaceConnection;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.spatial.PatchSpatialIndex;

public final class NavGraphBuilder {
    private NavGraphBuilder() {}

    public static NavGraph build(SurfaceManager manager, SurfaceAdjacency adjacency) {
        return build(manager, adjacency, (x, z, fromVoxelY, toVoxelY, fromPatch, toPatch) -> true);
    }

    public static NavGraph build(SurfaceManager manager, SurfaceAdjacency adjacency, CornerValidator cornerValidator) {
        Objects.requireNonNull(manager, "manager must be non-null");

        return build(manager, adjacency, cornerValidator, PatchSpatialIndex.build(manager));
    }

    public static NavGraph build(
        SurfaceManager manager,
        SurfaceAdjacency adjacency,
        CornerValidator cornerValidator,
        PatchSpatialIndex index
    ) {
        Objects.requireNonNull(manager, "manager must be non-null");

        Objects.requireNonNull(adjacency, "adjacency must be non-null");

        Objects.requireNonNull(cornerValidator, "cornerValidator must be non-null");

        Objects.requireNonNull(index, "index cannot be null");

        var startedAt = System.nanoTime();

        var portals = new ArrayList<NavPortal>();

        var voxelYBySurface = new HashMap<Integer, Integer>();

        var surfaces = manager.getAllSurfaces();

        for (var surface : surfaces) {
            voxelYBySurface.put(surface.getId(), surface.getVoxelY());

            addInternalPortals(surface, portals);
        }

        var internalAt = System.nanoTime();

        for (var surface : surfaces)
            for (var connection : adjacency.getConnections(surface.getId()))
                if (connection.getFromSurfaceId() < connection.getToSurfaceId())
                    addCrossPortals(connection, portals);

        var crossAt = System.nanoTime();

        addCornerPortals(index, cornerValidator, portals);

        var finishedAt = System.nanoTime();

        MineCrpg.LOGGER.info(
            "[NavPerf] graph internal={}ms cross={}ms corner={}ms total={}ms portals={}",
            ms(internalAt - startedAt),
            ms(crossAt - internalAt),
            ms(finishedAt - crossAt),
            ms(finishedAt - startedAt),
            portals.size()
        );

        return new NavGraph(portals, voxelYBySurface);
    }

    private static double ms(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static void addCornerPortals(PatchSpatialIndex index, CornerValidator validator, ArrayList<NavPortal> portals) {
        for (var a : index.entries()) {
            var bounds = a.bounds();

            var xs = new int[] { bounds.minX(), bounds.maxX() };

            var zs = new int[] { bounds.minZ(), bounds.maxZ() };

            for (var cornerX : xs) {
                for (var cornerZ : zs) {
                    var cell = index.entriesInCell(
                        PatchSpatialIndex.cellX(cornerX),
                        PatchSpatialIndex.cellZ(cornerZ)
                    );

                    if (cell.isEmpty())
                        continue;

                    for (var b : cell) {

                        if (a.surfaceId() > b.surfaceId() || (a.surfaceId() == b.surfaceId() && a.patchIndex() >= b.patchIndex()))
                            continue;

                        if (!touchesOnlyAt(a.bounds(), b.bounds(), cornerX, cornerZ))
                            continue;

                        if (!validator.canPass(cornerX, cornerZ, a.voxelY(), b.voxelY(), a.bounds(), b.bounds()))
                            continue;

                        portals.add(new NavPortal(
                            portals.size(),
                            new PatchRef(a.surfaceId(), a.patchIndex()),
                            new PatchRef(b.surfaceId(), b.patchIndex()),
                            a.voxelY(),
                            b.voxelY(),
                            new ContactRegion(ContactType.CORNER, cornerX, cornerZ, cornerX, cornerZ, a.patchIndex(), b.patchIndex())
                        ));
                    }
                }
            }
        }
    }

    private static boolean touchesOnlyAt(VoxelRect a, VoxelRect b, int x, int z) {
        var minX = Math.max(a.minX(), b.minX());

        var maxX = Math.min(a.maxX(), b.maxX());

        var minZ = Math.max(a.minZ(), b.minZ());

        var maxZ = Math.min(a.maxZ(), b.maxZ());

        return minX == maxX && minZ == maxZ && minX == x && minZ == z;
    }

    private static void addInternalPortals(Surface surface, ArrayList<NavPortal> portals) {
        var patches = surface.getPatches();

        var xBoundaries = new HashMap<Integer, BoundaryGroup>();

        var zBoundaries = new HashMap<Integer, BoundaryGroup>();

        for (var i = 0; i < patches.size(); i++) {
            var bounds = patches.get(i).bounds();

            xBoundaries.computeIfAbsent(bounds.minX(), k -> new BoundaryGroup()).minEdges.add(new Edge(i, bounds.minZ(), bounds.maxZ()));

            xBoundaries.computeIfAbsent(bounds.maxX(), k -> new BoundaryGroup()).maxEdges.add(new Edge(i, bounds.minZ(), bounds.maxZ()));

            zBoundaries.computeIfAbsent(bounds.minZ(), k -> new BoundaryGroup()).minEdges.add(new Edge(i, bounds.minX(), bounds.maxX()));

            zBoundaries.computeIfAbsent(bounds.maxZ(), k -> new BoundaryGroup()).maxEdges.add(new Edge(i, bounds.minX(), bounds.maxX()));
        }

        for (var entry : xBoundaries.entrySet()) {
            var line = entry.getKey();

            for (var overlap : sweep(entry.getValue()))
                portals.add(
                    createInternalPortal(
                        portals.size(), surface, overlap, new ContactRegion(ContactType.EDGE, line, overlap.lo(), line, overlap.hi(), overlap.from(), overlap.to())
                    )
                );
        }

        for (var entry : zBoundaries.entrySet()) {
            var line = entry.getKey();

            for (var overlap : sweep(entry.getValue()))
                portals.add(
                    createInternalPortal(
                        portals.size(), surface, overlap, new ContactRegion(ContactType.EDGE, overlap.lo(), line, overlap.hi(), line, overlap.from(), overlap.to())
                    )
                );
        }
    }

    private static ArrayList<Overlap> sweep(BoundaryGroup group) {
        var result = new ArrayList<Overlap>();

        var minEdges = group.minEdges;

        var maxEdges = group.maxEdges;

        if (minEdges.isEmpty() || maxEdges.isEmpty())
            return result;

        var comparator = Comparator.comparingInt(Edge::min)
            .thenComparingInt(Edge::max);

        minEdges.sort(comparator);

        maxEdges.sort(comparator);

        var minIndex = 0;

        var maxIndex = 0;

        while (minIndex < minEdges.size() && maxIndex < maxEdges.size()) {
            var minEdge = minEdges.get(minIndex);

            var maxEdge = maxEdges.get(maxIndex);

            var lo = Math.max(minEdge.min(), maxEdge.min());

            var hi = Math.min(minEdge.max(), maxEdge.max());

            if (lo < hi)
                result.add(new Overlap(maxEdge.patchIndex(), minEdge.patchIndex(), lo, hi));

            if (minEdge.max() < maxEdge.max())
                minIndex++;
            else if (minEdge.max() > maxEdge.max())
                maxIndex++;
            else {
                minIndex++;

                maxIndex++;
            }
        }

        return result;
    }

    private static NavPortal createInternalPortal(int id, Surface surface, Overlap overlap, ContactRegion region) {
        return new NavPortal(id, new PatchRef(surface.getId(), overlap.from()), new PatchRef(surface.getId(), overlap.to()), surface.getVoxelY(), surface.getVoxelY(), region);
    }

    private static void addCrossPortals(SurfaceConnection connection, ArrayList<NavPortal> portals) {
        for (var region : connection.getRegions()) {
            if (region.type() != ContactType.EDGE)
                continue;

            portals.add(
                new NavPortal(portals.size(), new PatchRef(connection.getFromSurfaceId(), region.from()), new PatchRef(connection.getToSurfaceId(), region.to()), connection.getFromVoxelY(), connection.getToVoxelY(), region)
            );
        }
    }

    private record Edge(int patchIndex, int min, int max) {}

    private record Overlap(int from, int to, int lo, int hi) {}

    private static final class BoundaryGroup {
        private final ArrayList<Edge> minEdges = new ArrayList<>();

        private final ArrayList<Edge> maxEdges = new ArrayList<>();
    }
}
