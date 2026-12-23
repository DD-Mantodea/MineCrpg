package com.mantodea.minecrpg.navigation.query;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshBuilder;
import com.mantodea.minecrpg.navigation.graph.NavPath;
import com.mantodea.minecrpg.navigation.graph.NavPathfinder;
import com.mantodea.minecrpg.navigation.graph.PatchRef;
import com.mantodea.minecrpg.navigation.object.NavObject;
import com.mantodea.minecrpg.navigation.object.NavConnector;
import com.mantodea.minecrpg.navigation.surface.SurfaceManager;
import com.mantodea.minecrpg.navigation.world.BoundedCollisionSource;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.OverlayCollision;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class NavQuery {
    private static final int LOCAL_MARGIN_BLOCKS = 16;

    private static final int EXPANDED_MARGIN_BLOCKS = 48;

    private static final Logger LOGGER = LoggerFactory.getLogger("MineCrpg.Nav");

    private NavQuery() {}

    public static Optional<Path3D> findWalkPath(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<NavObject> objects,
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

        var stageNs = new long[3];

        try {
            var extraBoxes = new ArrayList<VoxelBox>();

            var connectors = new ArrayList<NavConnector>();

            for (var object : objects) {
                extraBoxes.addAll(object.boxes(profile));

                connectors.addAll(object.connectors(profile));
            }

            var world = new OverlayCollision(source, extraBoxes);

            overlayNs = System.nanoTime() - totalStart;

            LOGGER.debug("Nav walk begin: objects={} connectors={} bounds x={}..{} z={}..{}", objects.size(), connectors.size(), world.getMinBlockX(), world.getMaxBlockX(), world.getMinBlockZ(), world.getMaxBlockZ());

            for (var candidate : querySources(world, start, goal, connectors)) {
                LOGGER.debug("Nav walk attempt: x={}..{} z={}..{}", candidate.getMinBlockX(), candidate.getMaxBlockX(), candidate.getMinBlockZ(), candidate.getMaxBlockZ());

                var result = findWalkPathInSource(candidate, profile, connectors, start, goal, options, stageNs);

                if (result.isPresent())
                    return result;
            }

            return Optional.empty();
        } finally {
            LOGGER.debug(
                "Nav walk timing: overlay={}ms derive={}ms search={}ms smooth={}ms total={}ms",
                overlayNs / 1_000_000.0,
                stageNs[0] / 1_000_000.0,
                stageNs[1] / 1_000_000.0,
                stageNs[2] / 1_000_000.0,
                (System.nanoTime() - totalStart) / 1_000_000.0
            );
        }
    }

    




    public static Optional<Path3D> findWalkPath(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<NavObject> objects,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options,
        NavMesh mesh
    ) {
        Objects.requireNonNull(source, "source cannot be null.");
        Objects.requireNonNull(profile, "profile cannot be null.");
        Objects.requireNonNull(objects, "objects cannot be null.");
        Objects.requireNonNull(start, "start cannot be null.");
        Objects.requireNonNull(goal, "goal cannot be null.");
        Objects.requireNonNull(options, "options cannot be null.");
        Objects.requireNonNull(mesh, "mesh cannot be null.");

        var extraBoxes = new ArrayList<VoxelBox>();
        var connectors = new ArrayList<NavConnector>();

        for (var object : objects) {
            extraBoxes.addAll(object.boxes(profile));
            connectors.addAll(object.connectors(profile));
        }

        var world = new OverlayCollision(source, extraBoxes);

        return findWalkPathWithMesh(world, mesh, profile, connectors, start, goal, options, new long[3]);
    }

    private static Optional<Path3D> findWalkPathInSource(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<NavConnector> connectors,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options,
        long[] stageNs
    ) {
        LOGGER.debug("Nav walk derive start: x={}..{} y={}..{} z={}..{} halfWidth={} height={}", source.getMinBlockX(), source.getMaxBlockX(), source.getMinBlockY(), source.getMaxBlockY(), source.getMinBlockZ(), source.getMaxBlockZ(), profile.halfWidthVoxels(), profile.heightVoxels());

        var deriveStart = System.nanoTime();

        var mesh = NavMeshBuilder.derive(source, profile.halfWidthVoxels(), profile.heightVoxels());

        stageNs[0] += System.nanoTime() - deriveStart;

        LOGGER.debug("Nav walk derive done: surfaces={} connections={}", mesh.surfaces().getAllSurfaces().size(), mesh.adjacency().size());

        return findWalkPathWithMesh(source, mesh, profile, connectors, start, goal, options, stageNs);
    }

    private static Optional<Path3D> findWalkPathWithMesh(
        CollisionSource source,
        NavMesh mesh,
        AgentProfile profile,
        ArrayList<NavConnector> connectors,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options,
        long[] stageNs
    ) {
        var queryStartedAt = System.nanoTime();

        var nodes = new ArrayList<NavPoint>();

        nodes.add(start);

        nodes.add(goal);

        for (var connector : connectors) {
            nodes.add(connector.entry());

            nodes.add(connector.exit());
        }

        var nodeCount = nodes.size();

        var maxStepUp = profile.stepHeightVoxels();

        var maxStepDown = profile.allowFatalFall() ? 1_000_000 : profile.maxFallHeightVoxels();

        var cache = new HashMap<PointPair, Optional<NavPath>>();

        var distances = new double[nodeCount];

        Arrays.fill(distances, Double.POSITIVE_INFINITY);

        var previous = new int[nodeCount];

        Arrays.fill(previous, -1);

        var used = new boolean[nodeCount];

        distances[0] = 0.0;

        LOGGER.debug("Nav walk search start: nodes={} maxStepUp={} maxStepDown={}", nodeCount, maxStepUp, maxStepDown);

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

                var basePath = basePath(cache, mesh, profile, nodes.get(current), nodes.get(next), maxStepUp, maxStepDown, options);

                if (basePath.isPresent())
                    relax(distances, previous, next, current, distances[current] + basePath.get().length() / 16.0);
            }
        }

        stageNs[1] += System.nanoTime() - searchStart;

        LOGGER.debug("Nav walk search done: reachable={}", !Double.isInfinite(distances[1]));

        if (Double.isInfinite(distances[1])) {
            logWalkPerf("unreachable", queryStartedAt, stageNs, nodeCount);

            return Optional.empty();
        }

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

                events.add(new PathEvent(PathEventType.CLIMB, connection.objectId(), first));

                continue;
            }

            var basePath = basePath(cache, mesh, profile, nodes.get(from), nodes.get(to), maxStepUp, maxStepDown, options);

            if (basePath.isEmpty()) {
                logWalkPerf("missing-route", queryStartedAt, stageNs, nodeCount);

                return Optional.empty();
            }

            LOGGER.debug("Nav walk smooth call: basePoints={}", basePath.get().points().size());

            var smoothStart = System.nanoTime();

            var smoothed = PathSmoother.smooth(source, profile, basePath.get());

            stageNs[2] += System.nanoTime() - smoothStart;

            LOGGER.debug("Nav walk smooth done: points={}", smoothed.points().size());

            for (var point : smoothed.points())
                addPoint(points, new NavPoint(point.x(), point.voxelY(), point.z()));
        }

        var length = length(points) / 16.0;

        var actionPoints = distances[1] * options.actionCostPerBlock();

        if (actionPoints > options.maxActionPoints()) {
            logWalkPerf("cost-limit", queryStartedAt, stageNs, nodeCount);

            return Optional.empty();
        }

        logWalkPerf("ok", queryStartedAt, stageNs, nodeCount);

        return Optional.of(new Path3D(points, length, actionPoints, events, false));
    }

    private static void logWalkPerf(String outcome, long startedAt, long[] stageNs, int nodes) {
        LOGGER.info(
            "[NavPerf] walk outcome={} nodes={} derive={}ms search={}ms smooth={}ms total={}ms",
            outcome,
            nodes,
            stageNs[0] / 1_000_000.0,
            stageNs[1] / 1_000_000.0,
            stageNs[2] / 1_000_000.0,
            (System.nanoTime() - startedAt) / 1_000_000.0
        );
    }

    private static ArrayList<CollisionSource> querySources(CollisionSource world, NavPoint start, NavPoint goal, ArrayList<NavConnector> connectors) {
        var minX = Math.min(start.x(), goal.x());

        var maxX = Math.max(start.x(), goal.x());

        var minZ = Math.min(start.z(), goal.z());

        var maxZ = Math.max(start.z(), goal.z());

        for (var connector : connectors) {
            minX = Math.min(minX, Math.min(connector.entry().x(), connector.exit().x()));

            maxX = Math.max(maxX, Math.max(connector.entry().x(), connector.exit().x()));

            minZ = Math.min(minZ, Math.min(connector.entry().z(), connector.exit().z()));

            maxZ = Math.max(maxZ, Math.max(connector.entry().z(), connector.exit().z()));
        }

        var minBlockX = (int) Math.floor(minX / 16.0);

        var maxBlockX = (int) Math.floor(maxX / 16.0);

        var minBlockZ = (int) Math.floor(minZ / 16.0);

        var maxBlockZ = (int) Math.floor(maxZ / 16.0);

        var result = new ArrayList<CollisionSource>();

        var seen = new HashSet<String>();

        for (var margin : new int[] { LOCAL_MARGIN_BLOCKS, EXPANDED_MARGIN_BLOCKS, 0 }) {
            var candidate = margin == 0
                ? world
                : new BoundedCollisionSource(
                    world,
                    Math.max(world.getMinBlockX(), minBlockX - margin), world.getMinBlockY(),
                    Math.max(world.getMinBlockZ(), minBlockZ - margin),
                    Math.min(world.getMaxBlockX(), maxBlockX + margin), world.getMaxBlockY(),
                    Math.min(world.getMaxBlockZ(), maxBlockZ + margin)
                );

            var key = candidate.getMinBlockX() + ":" + candidate.getMinBlockZ() + ":" + candidate.getMaxBlockX() + ":" + candidate.getMaxBlockZ();

            if (seen.add(key))
                result.add(candidate);

            if (candidate.getMinBlockX() == world.getMinBlockX()
                && candidate.getMinBlockZ() == world.getMinBlockZ()
                && candidate.getMaxBlockX() == world.getMaxBlockX()
                && candidate.getMaxBlockZ() == world.getMaxBlockZ())
                break;
        }

        return result;
    }

    public static Optional<Path3D> findFlightPath(
        CollisionSource source,
        AgentProfile profile,
        ArrayList<NavObject> objects,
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
        int maxStepDown,
        NavQueryOptions options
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
            maxStepUp, maxStepDown, options.upCostPerVoxel(), options.downCostPerVoxel()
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

