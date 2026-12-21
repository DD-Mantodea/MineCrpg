package com.mantodea.minecrpg.navigation.surface;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Objects;

public class SurfaceAssembler {
    private SurfaceAssembler() {}

    public static SurfaceManager build(HashMap<Integer, ArrayList<SurfacePatch>> patchesByY) {
        Objects.requireNonNull(patchesByY, "Patches must be non-null");

        var manager = new SurfaceManager();

        for (var entry : patchesByY.entrySet()) {
            var voxelY = entry.getKey();

            var patches = entry.getValue();

            if (patches.isEmpty())
                continue;

            var unionFind = new UnionFind(patches.size());

            var xBoundaries = new HashMap<Integer, BoundaryGroup>();

            var zBoundaries = new HashMap<Integer, BoundaryGroup>();

            for (var i = 0; i < patches.size(); i++) {
                var bounds = patches.get(i).bounds();

                xBoundaries.computeIfAbsent(bounds.minX(), k -> new BoundaryGroup()).minEdges.add(new Edge(i, bounds.minZ(), bounds.maxZ()));

                xBoundaries.computeIfAbsent(bounds.maxX(), k -> new BoundaryGroup()).maxEdges.add(new Edge(i, bounds.minZ(), bounds.maxZ()));

                zBoundaries.computeIfAbsent(bounds.minZ(), k -> new BoundaryGroup()).minEdges.add(new Edge(i, bounds.minX(), bounds.maxX()));

                zBoundaries.computeIfAbsent(bounds.maxZ(), k -> new BoundaryGroup()).maxEdges.add(new Edge(i, bounds.minX(), bounds.maxX()));
            }

            for (var group : xBoundaries.values())
                connect(group, unionFind);

            for (var group : zBoundaries.values())
                connect(group, unionFind);

            var surfacesByRoot = new HashMap<Integer, Surface>();

            for (var i = 0; i < patches.size(); i++) {
                var root = unionFind.find(i);

                var surface = surfacesByRoot.get(root);

                if (surface == null) {
                    surface = manager.createSurface(voxelY);

                    surfacesByRoot.put(root, surface);
                }

                manager.addPatch(surface.getId(), patches.get(i));
            }
        }

        return manager;
    }

    private static void connect(BoundaryGroup group, UnionFind unionFind) {
        var minEdges = group.minEdges;

        var maxEdges = group.maxEdges;

        if (minEdges.isEmpty() || maxEdges.isEmpty())
            return;

        var comparator = Comparator.comparingInt(Edge::min).thenComparingInt(Edge::max);

        minEdges.sort(comparator);

        maxEdges.sort(comparator);
        
        var minIndex = 0;

        var maxIndex = 0;

        while (minIndex < minEdges.size() && maxIndex < maxEdges.size()) {
            var minEdge = minEdges.get(minIndex);

            var maxEdge = maxEdges.get(maxIndex);

            if (Math.max(minEdge.min(), maxEdge.min()) < Math.min(minEdge.max(), maxEdge.max()))
                unionFind.union(minEdge.patchIndex(), maxEdge.patchIndex());

            if (minEdge.max() < maxEdge.max())
                minIndex++;
            else if (minEdge.max() > maxEdge.max())
                maxIndex++;
            else {
                minIndex++;

                maxIndex++;
            }
        }
    }

    private record Edge(int patchIndex, int min, int max) {}

    private static final class BoundaryGroup {
        private final ArrayList<Edge> minEdges = new ArrayList<>();

        private final ArrayList<Edge> maxEdges = new ArrayList<>();
    }

    private static final class UnionFind {
        private final int[] parent;

        private final int[] size;

        private UnionFind(int count) {
            parent = new int[count];

            size = new int[count];

            for (var i = 0; i < count; i++) {
                parent[i] = i;

                size[i] = 1;
            }
        }

        private int find(int value) {
            if (parent[value] != value)
                parent[value] = find(parent[value]);

            return parent[value];
        }

        private void union(int a, int b) {
            var rootA = find(a);

            var rootB = find(b);

            if (rootA == rootB)
                return;

            if (size[rootA] < size[rootB]) {
                parent[rootA] = rootB;

                size[rootB] += size[rootA];
            } 
            else {
                parent[rootB] = rootA;

                size[rootA] += size[rootB];
            }
        }
    }
}
