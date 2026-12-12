package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

import com.mantodea.minecrpg.navigation.surface.ContactRegion;
import com.mantodea.minecrpg.navigation.surface.ContactType;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceAdjacency;
import com.mantodea.minecrpg.navigation.surface.SurfaceConnection;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;

public final class NavGraphBuilder {
    private NavGraphBuilder() {}

    public static NavGraph build(SurfaceManager manager, SurfaceAdjacency adjacency) {
        Objects.requireNonNull(manager, "Manager must be non-null");

        Objects.requireNonNull(adjacency, "Adjacency must be non-null");

        var portals = new ArrayList<NavPortal>();

        var surfaces = manager.getAllSurfaces();

        for (var surface : surfaces)
            addInternalPortals(surface, portals);

        for (var surface : surfaces)
            for (var connection : adjacency.getConnections(surface.getId()))
                if (connection.getFromSurfaceId() < connection.getToSurfaceId())
                    addCrossPortals(connection, portals);

        return new NavGraph(portals);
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
