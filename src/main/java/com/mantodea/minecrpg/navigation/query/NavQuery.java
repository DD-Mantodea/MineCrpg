package com.mantodea.minecrpg.navigation.query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.graph.NavPath;
import com.mantodea.minecrpg.navigation.graph.NavPathfinder;
import com.mantodea.minecrpg.navigation.graph.PatchRef;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;
import com.mantodea.minecrpg.navigation.object.NavConnector;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.OverlayCollision;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class NavQuery {
    private static volatile NavQueryTimings lastWalkTimings;

    private NavQuery() {}

    public static NavQueryTimings lastWalkTimings() {
        return lastWalkTimings;
    }

    public static Optional<Path3D> findWalkPath(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<InteractiveNavObject> objects,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options
    ) {
        Objects.requireNonNull(source, "source cannot be null.");

        Objects.requireNonNull(profile, "profile cannot be null.");

        Objects.requireNonNull(objects, "objects cannot be null.");

        Objects.requireNonNull(start, "start cannot be null.");

        Objects.requireNonNull(goal, "goal cannot be null.");

        Objects.requireNonNull(options, "options cannot be null.");

        var totalStart = System.nanoTime();

        long overlayNs = 0;

        long deriveNs = 0;

        long searchNs = 0;

        long smoothNs = 0;

        try {
            var extraBoxes = new ArrayList<VoxelBox>();

            var connectors = new ArrayList<NavConnector>();

            for (var object : objects) {
                extraBoxes.addAll(object.boxes(profile));

                connectors.addAll(object.connectors(profile));
            }

            var world = new OverlayCollision(source, extraBoxes);

            overlayNs = System.nanoTime() - totalStart;

            var deriveStart = System.nanoTime();

            var mesh = NavMeshDeriver.derive(world, profile.halfWidthVoxels(), profile.heightVoxels());

            deriveNs = System.nanoTime() - deriveStart;

            var nodes = new ArrayList<NavPoint>();

            nodes.add(start);

            nodes.add(goal);

            for (var connector : connectors) {
                nodes.add(connector.entry());

                nodes.add(connector.exit());
            }

            var nodeCount = nodes.size();

            var maxStepUp = profile.stepHeightVoxels() + profile.jumpHeightVoxels();

            var maxStepDown = profile.allowFatalFall() ? 1_000_000 : profile.maxFallHeightVoxels();

            var cache = new HashMap<PointPair, Optional<NavPath>>();

            var distances = new double[nodeCount];

            Arrays.fill(distances, Double.POSITIVE_INFINITY);

            var previous = new int[nodeCount];

            Arrays.fill(previous, -1);

            var used = new boolean[nodeCount];

            distances[0] = 0.0;

            var searchStart = System.nanoTime();

            for (var iteration = 0; iteration < nodeCount; iteration++) {
                var current = -1;

                for (var i = 0; i < nodeCount; i++)
                    if (!used[i] && (current == -1 || distances[i] < distances[current]))
                        current = i;

                if (current == -1 || Double.isInfinite(distances[current]))
                    break;

                used[current] = true;

                for (var next = 0; next < nodeCount; next++) {
                    if (next == current || used[next])
                        continue;

                    var connector = connectorBetween(current, next, connectors.size());

                    if (connector >= 0)
                        relax(distances, previous, next, current, distances[current] + connectors.get(connector).cost());

                    var basePath = basePath(cache, mesh, profile, nodes.get(current), nodes.get(next), maxStepUp, maxStepDown);

                    if (basePath.isPresent())
                        relax(distances, previous, next, current, distances[current] + basePath.get().length() / 16.0);
                }
            }

            searchNs = System.nanoTime() - searchStart;

            if (Double.isInfinite(distances[1]))
                return Optional.empty();

            var route = new ArrayList<Integer>();

            for (var current = 1; current != -1; current = previous[current])
                route.add(current);

            var reversedRoute = new ArrayList<Integer>();

            for (var i = route.size() - 1; i >= 0; i--)
                reversedRoute.add(route.get(i));

            var points = new ArrayList<NavPoint>();

            var events = new ArrayList<PathEvent>();

            for (var i = 1; i < reversedRoute.size(); i++) {
                var from = reversedRoute.get(i - 1);

                var to = reversedRoute.get(i);

                var connector = connectorBetween(from, to, connectors.size());

                if (connector >= 0) {
                    var connection = connectors.get(connector);

                    var first = from < to ? connection.entry() : connection.exit();

                    var second = from < to ? connection.exit() : connection.entry();

                    addPoint(points, first);

                    addPoint(points, second);

                    events.add(new PathEvent("CLIMB", connection.objectId(), first));

                    continue;
                }

                var basePath = basePath(cache, mesh, profile, nodes.get(from), nodes.get(to), maxStepUp, maxStepDown);

                if (basePath.isEmpty())
                    return Optional.empty();

                var smoothStart = System.nanoTime();

                var smoothed = PathSmoother.smooth(world, profile, basePath.get());

                smoothNs += System.nanoTime() - smoothStart;

                for (var point : smoothed.points())
                    addPoint(points, new NavPoint(point.x(), point.voxelY(), point.z()));
            }

            var length = length(points) / 16.0;

            var actionPoints = distances[1] * options.actionCostPerBlock();

            if (actionPoints > options.maxActionPoints())
                return Optional.empty();

            return Optional.of(new Path3D(points, length, actionPoints, events, false));
        } finally {
            lastWalkTimings = new NavQueryTimings(
                overlayNs / 1_000_000.0,
                deriveNs / 1_000_000.0,
                searchNs / 1_000_000.0,
                smoothNs / 1_000_000.0,
                (System.nanoTime() - totalStart) / 1_000_000.0
            );
        }
    }

    public static Optional<Path3D> findFlightPath(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<InteractiveNavObject> objects,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options
    ) {
        Objects.requireNonNull(source, "source cannot be null.");

        Objects.requireNonNull(profile, "profile cannot be null.");

        Objects.requireNonNull(objects, "objects cannot be null.");

        Objects.requireNonNull(start, "start cannot be null.");

        Objects.requireNonNull(goal, "goal cannot be null.");

        Objects.requireNonNull(options, "options cannot be null.");

        var extraBoxes = new ArrayList<VoxelBox>();

        for (var object : objects)
            extraBoxes.addAll(object.boxes(profile));

        var world = new OverlayCollision(source, extraBoxes);

        var points = FlightPlanner.findPath(world, profile, start, goal, options);

        if (points == null)
            return Optional.empty();

        var length = length(points) / 16.0;

        var actionPoints = length * options.actionCostPerBlock();

        if (actionPoints > options.maxActionPoints())
            return Optional.empty();

        return Optional.of(new Path3D(points, length, actionPoints, new ArrayList<>(), true));
    }

    private static Optional<NavPath> basePath(
        HashMap<PointPair, Optional<NavPath>> cache,
        NavMesh mesh,
        AgentProfile profile,
        NavPoint from,
        NavPoint to,
        int maxStepUp,
        int maxStepDown
    ) {
        var key = new PointPair(from, to);

        var cached = cache.get(key);

        if (cached != null)
            return cached;

        var fromLocation = locatePatch(mesh.surfaces(), from, profile);

        var toLocation = locatePatch(mesh.surfaces(), to, profile);

        if (fromLocation == null || toLocation == null) {
            cache.put(key, Optional.empty());

            return Optional.empty();
        }

        var result = NavPathfinder.findPath(
            mesh.graph(),
            fromLocation.patch(), fromLocation.x(), fromLocation.z(),
            toLocation.patch(), toLocation.x(), toLocation.z(),
            maxStepUp, maxStepDown
        );

        cache.put(key, result);

        return result;
    }

    private static void relax(double[] distances, int[] previous, int next, int current, double candidate) {
        if (candidate >= distances[next])
            return;

        distances[next] = candidate;

        previous[next] = current;
    }

    private static int connectorBetween(int first, int second, int connectorCount) {
        if (first < 2 || second < 2)
            return -1;

        var low = Math.min(first, second);

        var high = Math.max(first, second);

        if (high != low + 1 || (low - 2) % 2 != 0)
            return -1;

        var connector = (low - 2) / 2;

        if (connector < 0 || connector >= connectorCount)
            return -1;

        return connector;
    }

    private static LocatedPatch locatePatch(SurfaceManager manager, NavPoint point, AgentProfile profile) {
        var horizontalTolerance = Math.max(12.0, profile.halfWidthVoxels() + 2.0);

        LocatedPatch best = null;

        var bestScore = Double.POSITIVE_INFINITY;

        for (var surface : manager.getAllSurfaces()) {
            var verticalDistance = Math.abs(surface.getVoxelY() - point.y());

            if (verticalDistance > 4.0)
                continue;

            var patches = surface.getPatches();

            for (var i = 0; i < patches.size(); i++) {
                var bounds = patches.get(i).bounds();

                var nearestX = clamp(point.x(), bounds.minX() + 0.001, bounds.maxX() - 0.001);

                var nearestZ = clamp(point.z(), bounds.minZ() + 0.001, bounds.maxZ() - 0.001);

                var dx = point.x() - nearestX;

                var dz = point.z() - nearestZ;

                var horizontalDistance = Math.sqrt(dx * dx + dz * dz);

                if (horizontalDistance > horizontalTolerance)
                    continue;

                var score = horizontalDistance + verticalDistance * 2.0;

                if (score >= bestScore)
                    continue;

                bestScore = score;

                best = new LocatedPatch(new PatchRef(surface.getId(), i), nearestX, nearestZ, surface.getVoxelY());
            }
        }

        return best;
    }

    private static void addPoint(ArrayList<NavPoint> points, NavPoint point) {
        if (points.isEmpty() || distance(points.get(points.size() - 1), point) > 1.0E-6)
            points.add(point);
    }

    private static double length(ArrayList<NavPoint> points) {
        var result = 0.0;

        for (var i = 1; i < points.size(); i++)
            result += distance(points.get(i - 1), points.get(i));

        return result;
    }

    private static double distance(NavPoint a, NavPoint b) {
        var dx = a.x() - b.x();

        var dy = a.y() - b.y();

        var dz = a.z() - b.z();

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private record LocatedPatch(PatchRef patch, double x, double z, int voxelY) {}

    private record PointPair(NavPoint from, NavPoint to) {}
}
