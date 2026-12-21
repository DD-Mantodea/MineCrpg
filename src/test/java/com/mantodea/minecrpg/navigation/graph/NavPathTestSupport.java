package com.mantodea.minecrpg.navigation.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

import com.mantodea.minecrpg.navigation.geometry.VoxelRect;
import com.mantodea.minecrpg.navigation.surface.Surface;
import com.mantodea.minecrpg.navigation.surface.SurfaceAssembler;
import com.mantodea.minecrpg.navigation.surface.SurfaceConnectionBuilder;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.surface.SurfacePatch;

final class NavPathTestSupport {
    static final double EPSILON = 1.0E-6;

    private NavPathTestSupport() {}

    static World buildWorld(HashMap<Integer, ArrayList<SurfacePatch>> patchesByY, CornerValidator cornerValidator) {
        var surfaces = SurfaceAssembler.build(patchesByY);

        var adjacency = SurfaceConnectionBuilder.build(surfaces);

        var graph = NavGraphBuilder.build(surfaces, adjacency, cornerValidator);

        return new World(surfaces, graph);
    }

    static SurfacePatch patch(int minX, int minZ, int maxX, int maxZ) {
        return new SurfacePatch(new VoxelRect(minX, minZ, maxX, maxZ));
    }

    static PatchRef patchAt(SurfaceManager manager, double x, double z, int voxelY) {
        for (var surface : manager.getAllSurfaces()) {
            if (surface.getVoxelY() != voxelY)
                continue;

            var patches = surface.getPatches();

            for (var i = 0; i < patches.size(); i++) {
                var bounds = patches.get(i).bounds();

                if (x >= bounds.minX() - EPSILON && x <= bounds.maxX() + EPSILON
                    && z >= bounds.minZ() - EPSILON && z <= bounds.maxZ() + EPSILON)
                    return new PatchRef(surface.getId(), i);
            }
        }

        return null;
    }

    static boolean reachable(NavGraph graph, PatchRef start, PatchRef goal, int maxStepUp, int maxStepDown) {
        var visited = new HashMap<PatchRef, Boolean>();

        var queue = new ArrayList<PatchRef>();

        queue.add(start);

        visited.put(start, true);

        for (var index = 0; index < queue.size(); index++) {
            var patch = queue.get(index);

            if (patch.equals(goal))
                return true;

            for (var portalId : graph.getPortalIds(patch)) {
                var portal = graph.getPortal(portalId);

                if (!canCross(portal, patch, maxStepUp, maxStepDown))
                    continue;

                var next = portal.from().equals(patch) ? portal.to() : portal.from();

                if (visited.putIfAbsent(next, true) == null)
                    queue.add(next);
            }
        }

        return false;
    }

    static boolean canCross(NavPortal portal, PatchRef patch, int maxStepUp, int maxStepDown) {
        var delta = portal.from().equals(patch)
            ? portal.toVoxelY() - portal.fromVoxelY()
            : portal.fromVoxelY() - portal.toVoxelY();

        return delta <= maxStepUp && -delta <= maxStepDown;
    }

    static double bruteForceLength(SurfaceManager manager, int voxelY, Point start, Point goal) {
        var rects = new ArrayList<VoxelRect>();

        for (var surface : manager.getAllSurfaces())
            if (surface.getVoxelY() == voxelY)
                for (var patch : surface.getPatches())
                    rects.add(patch.bounds());

        var vertices = new ArrayList<Point>();

        vertices.add(start);

        vertices.add(goal);

        for (var rect : rects) {
            addVertex(vertices, new Point(rect.minX(), rect.minZ()));

            addVertex(vertices, new Point(rect.maxX(), rect.minZ()));

            addVertex(vertices, new Point(rect.maxX(), rect.maxZ()));

            addVertex(vertices, new Point(rect.minX(), rect.maxZ()));
        }

        var count = vertices.size();

        var dist = new double[count];

        var used = new boolean[count];

        for (var i = 0; i < count; i++)
            dist[i] = Double.POSITIVE_INFINITY;

        dist[0] = 0.0;

        for (var iteration = 0; iteration < count; iteration++) {
            var current = -1;

            for (var i = 0; i < count; i++)
                if (!used[i] && (current == -1 || dist[i] < dist[current]))
                    current = i;

            if (current == -1 || Double.isInfinite(dist[current]))
                break;

            used[current] = true;

            if (current == 1)
                return dist[current];

            for (var next = 0; next < count; next++) {
                if (used[next] || next == current)
                    continue;

                if (!visible(rects, vertices.get(current), vertices.get(next)))
                    continue;

                var candidate = dist[current] + distance(vertices.get(current), vertices.get(next));

                if (candidate < dist[next])
                    dist[next] = candidate;
            }
        }

        return dist[1];
    }

    static void assertPathValid(
        SurfaceManager manager,
        NavPath path,
        double startX, double startZ,
        double goalX, double goalZ,
        int maxStepUp, int maxStepDown
    ) {
        assertNotNull(path);

        assertTrue(path.points().size() >= 2);

        var first = path.points().get(0);

        var last = path.points().get(path.points().size() - 1);

        assertEquals(startX, first.x(), EPSILON);

        assertEquals(startZ, first.z(), EPSILON);

        assertEquals(goalX, last.x(), EPSILON);

        assertEquals(goalZ, last.z(), EPSILON);

        var length = 0.0;

        for (var i = 1; i < path.points().size(); i++) {
            var from = path.points().get(i - 1);

            var to = path.points().get(i);

            var horizontal = distance(from.x(), from.z(), to.x(), to.z());

            length += horizontal;

            if (from.voxelY() == to.voxelY()) {
                assertTrue(horizontal > EPSILON, "adjacent points must make horizontal progress");

                assertTrue(
                    segmentCovered(rectsAt(manager, from.voxelY()), new Point(from.x(), from.z()), new Point(to.x(), to.z())),
                    "horizontal segment is not walkable: " + from + " -> " + to
                );
            } else {
                assertTrue(horizontal <= EPSILON, "height change must stay at the same XZ position");

                var delta = to.voxelY() - from.voxelY();

                assertTrue(delta <= maxStepUp && -delta <= maxStepDown, "height change exceeds limits");

                assertTrue(
                    contains(rectsAt(manager, from.voxelY()), to.x(), to.z()),
                    "transition point is not on the lower patch: " + to
                );

                assertTrue(
                    contains(rectsAt(manager, to.voxelY()), to.x(), to.z()),
                    "transition point is not on the upper patch: " + to
                );
            }
        }

        assertEquals(length, path.length(), EPSILON);
    }

    static ArrayList<VoxelRect> rectsAt(SurfaceManager manager, int voxelY) {
        var rects = new ArrayList<VoxelRect>();

        for (var surface : manager.getAllSurfaces())
            if (surface.getVoxelY() == voxelY)
                for (var patch : surface.getPatches())
                    rects.add(patch.bounds());

        return rects;
    }

    private static void addVertex(ArrayList<Point> vertices, Point point) {
        for (var existing : vertices)
            if (distance(existing, point) <= EPSILON)
                return;

        vertices.add(point);
    }

    private static boolean visible(ArrayList<VoxelRect> rects, Point a, Point b) {
        return segmentCovered(rects, a, b);
    }

    private static boolean segmentCovered(ArrayList<VoxelRect> rects, Point a, Point b) {
        var intervals = new ArrayList<double[]>();

        for (var rect : rects) {
            var interval = clipToRect(rect, a, b);

            if (interval != null)
                intervals.add(interval);
        }

        intervals.sort(Comparator.comparingDouble(interval -> interval[0]));

        var covered = 0.0;

        for (var interval : intervals) {
            if (interval[0] > covered + EPSILON)
                break;

            covered = Math.max(covered, interval[1]);

            if (covered >= 1.0 - EPSILON)
                return true;
        }

        return covered >= 1.0 - EPSILON;
    }

    private static double[] clipToRect(VoxelRect rect, Point a, Point b) {
        var t0 = 0.0;

        var t1 = 1.0;

        var dx = b.x() - a.x();

        var dz = b.z() - a.z();

        var xRange = clipAxis(a.x(), dx, rect.minX(), rect.maxX());

        if (xRange == null)
            return null;

        t0 = Math.max(t0, xRange[0]);

        t1 = Math.min(t1, xRange[1]);

        var zRange = clipAxis(a.z(), dz, rect.minZ(), rect.maxZ());

        if (zRange == null)
            return null;

        t0 = Math.max(t0, zRange[0]);

        t1 = Math.min(t1, zRange[1]);

        if (t0 > t1 + EPSILON)
            return null;

        return new double[] { Math.max(0.0, t0), Math.min(1.0, t1) };
    }

    private static double[] clipAxis(double origin, double delta, double min, double max) {
        if (Math.abs(delta) <= EPSILON) {
            if (origin < min - EPSILON || origin > max + EPSILON)
                return null;

            return new double[] { 0.0, 1.0 };
        }

        var t0 = (min - origin) / delta;

        var t1 = (max - origin) / delta;

        if (t0 > t1) {
            var swap = t0;

            t0 = t1;

            t1 = swap;
        }

        return new double[] { t0, t1 };
    }

    private static boolean contains(ArrayList<VoxelRect> rects, double x, double z) {
        for (var rect : rects)
            if (x >= rect.minX() - EPSILON && x <= rect.maxX() + EPSILON
                && z >= rect.minZ() - EPSILON && z <= rect.maxZ() + EPSILON)
                return true;

        return false;
    }

    static double distance(Point a, Point b) {
        var dx = a.x() - b.x();

        var dz = a.z() - b.z();

        return Math.sqrt(dx * dx + dz * dz);
    }

    static double distance(double x1, double z1, double x2, double z2) {
        return distance(new Point(x1, z1), new Point(x2, z2));
    }

    static void failPath(String message) {
        fail(message);
    }

    record Point(double x, double z) {}

    record World(SurfaceManager surfaces, NavGraph graph) {}
}
