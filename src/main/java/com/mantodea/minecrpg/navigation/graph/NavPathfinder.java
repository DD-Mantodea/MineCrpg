package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.WeakHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mantodea.minecrpg.navigation.surface.ContactRegion;

public final class NavPathfinder {
    private static final double EPSILON = 1.0E-7;

    private static final double CROSS_EPSILON = 1.0E-7;

    private static final int MAX_SEARCH_EXPANSIONS = 20_000;

    private static final int MAX_ROUTE_CACHE = 256;

    private static final int MAX_PATH_CACHE = 256;

    private static final Object CACHE_LOCK = new Object();

    private static final Map<NavGraph, LinkedHashMap<ClusterRouteKey, List<Integer>>> CLUSTER_ROUTE_CACHE =
        new WeakHashMap<>();

    private static final Map<NavGraph, LinkedHashMap<PathKey, Optional<NavPath>>> PATH_CACHE =
        new WeakHashMap<>();

    private static final Logger LOGGER = LoggerFactory.getLogger("MineCrpg.Nav");

    private record ClusterRouteKey(
        int startSurface,
        int goalSurface,
        int maxStepUp,
        int maxStepDown,
        long upCostBits,
        long downCostBits
    ) {}

    private record ClusterNode(
        int surfaceId,
        double x,
        double z,
        double g,
        double f,
        ClusterNode parent
    ) {}

    private record PathKey(
        PatchRef start,
        double startX,
        double startZ,
        PatchRef goal,
        double goalX,
        double goalZ,
        int maxStepUp,
        int maxStepDown,
        double upCostPerVoxel,
        double downCostPerVoxel
    ) {}

    private NavPathfinder() {}

    public static Optional<NavPath> findPath(
        NavGraph graph,
        PatchRef start, double startX, double startZ,
        PatchRef goal, double goalX, double goalZ,
        int maxStepUp, int maxStepDown
    ) {
        return findPath(graph, start, startX, startZ, goal, goalX, goalZ, maxStepUp, maxStepDown, 0.0, 0.0);
    }

    public static Optional<NavPath> findPath(
        NavGraph graph,
        PatchRef start, double startX, double startZ,
        PatchRef goal, double goalX, double goalZ,
        int maxStepUp, int maxStepDown,
        double upCostPerVoxel, double downCostPerVoxel
    ) {
        Objects.requireNonNull(graph, "graph must be non-null");

        Objects.requireNonNull(start, "start must be non-null");

        Objects.requireNonNull(goal, "goal must be non-null");

        if (upCostPerVoxel < 0.0 || downCostPerVoxel < 0.0)
            throw new IllegalArgumentException("vertical cost must be non-negative");

        var pathKey = new PathKey(
            start,
            startX,
            startZ,
            goal,
            goalX,
            goalZ,
            maxStepUp,
            maxStepDown,
            upCostPerVoxel,
            downCostPerVoxel
        );

        var cached = cachedPath(graph, pathKey);

        if (cached != null)
            return cached;

        var routeKey = new ClusterRouteKey(
            start.surfaceId(),
            goal.surfaceId(),
            maxStepUp,
            maxStepDown,
            Double.doubleToLongBits(upCostPerVoxel),
            Double.doubleToLongBits(downCostPerVoxel)
        );

        var clusterRoute = cachedClusterRoute(graph, routeKey);

        if (clusterRoute == null) {
            clusterRoute = findClusterRoute(
                graph,
                start,
                startX,
                startZ,
                goal,
                goalX,
                goalZ,
                maxStepUp,
                maxStepDown,
                upCostPerVoxel,
                downCostPerVoxel
            );

            if (clusterRoute == null) {
                var missing = Optional.<NavPath>empty();

                storePath(graph, pathKey, missing);

                return missing;
            }

            storeClusterRoute(graph, routeKey, clusterRoute);
        }

        var allowed = graph.patchesInSurfaces(clusterRoute);

        allowed.add(start);

        allowed.add(goal);

        var path = new Search(
            graph,
            start,
            startX,
            startZ,
            goal,
            goalX,
            goalZ,
            maxStepUp,
            maxStepDown,
            upCostPerVoxel,
            downCostPerVoxel,
            allowed
        ).run();

        if (path == null)
            path = findPortalPath(
                graph,
                start,
                startX,
                startZ,
                goal,
                goalX,
                goalZ,
                maxStepUp,
                maxStepDown,
                upCostPerVoxel,
                downCostPerVoxel
            );

        var result = Optional.ofNullable(path);

        storePath(graph, pathKey, result);

        return result;
    }

    private static List<Integer> findClusterRoute(
        NavGraph graph,
        PatchRef start,
        double startX,
        double startZ,
        PatchRef goal,
        double goalX,
        double goalZ,
        int maxStepUp,
        int maxStepDown,
        double upCostPerVoxel,
        double downCostPerVoxel
    ) {
        if (start.surfaceId() == goal.surfaceId())
            return List.of(start.surfaceId());

        var open = new PriorityQueue<ClusterNode>(
            Comparator.comparingDouble(ClusterNode::f).thenComparingDouble(node -> -node.g())
        );

        var best = new HashMap<Integer, Double>();

        open.add(new ClusterNode(
            start.surfaceId(),
            startX,
            startZ,
            0.0,
            distance(startX, startZ, goalX, goalZ),
            null
        ));

        best.put(start.surfaceId(), 0.0);

        ClusterNode result = null;

        while (!open.isEmpty()) {
            var node = open.poll();

            var known = best.get(node.surfaceId());

            if (known != null && node.g() > known + EPSILON)
                continue;

            if (node.surfaceId() == goal.surfaceId()) {
                result = node;

                break;
            }

            for (var portalId : graph.crossSurfacePortals(node.surfaceId())) {
                var portal = graph.getPortal(portalId);

                var fromCurrentSide = portal.from().surfaceId() == node.surfaceId();

                var currentPatch = fromCurrentSide ? portal.from() : portal.to();

                if (!canCross(portal, currentPatch, maxStepUp, maxStepDown))
                    continue;

                var nextSurface = fromCurrentSide ? portal.to().surfaceId() : portal.from().surfaceId();

                var x = portal.midX();

                var z = portal.midZ();

                var g = node.g()
                    + distance(node.x(), node.z(), x, z)
                    + verticalCost(portal, currentPatch, upCostPerVoxel, downCostPerVoxel);

                var previous = best.get(nextSurface);

                if (previous != null && g >= previous - EPSILON)
                    continue;

                best.put(nextSurface, g);

                open.add(new ClusterNode(
                    nextSurface,
                    x,
                    z,
                    g,
                    g + distance(x, z, goalX, goalZ),
                    node
                ));
            }
        }

        if (result == null)
            return null;

        var route = new ArrayList<Integer>();

        for (var node = result; node != null; node = node.parent())
            route.add(node.surfaceId());

        Collections.reverse(route);

        return List.copyOf(route);
    }

    private static Optional<NavPath> cachedPath(NavGraph graph, PathKey key) {
        synchronized (CACHE_LOCK) {
            var cache = PATH_CACHE.get(graph);

            return cache == null ? null : cache.get(key);
        }
    }

    private static void storePath(NavGraph graph, PathKey key, Optional<NavPath> path) {
        synchronized (CACHE_LOCK) {
            var cache = PATH_CACHE.computeIfAbsent(graph, ignored -> new LinkedHashMap<>(64, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<PathKey, Optional<NavPath>> eldest) {
                    return size() > MAX_PATH_CACHE;
                }
            });

            cache.put(key, path);
        }
    }

    private static List<Integer> cachedClusterRoute(NavGraph graph, ClusterRouteKey key) {
        synchronized (CACHE_LOCK) {
            var cache = CLUSTER_ROUTE_CACHE.get(graph);

            return cache == null ? null : cache.get(key);
        }
    }

    private static void storeClusterRoute(NavGraph graph, ClusterRouteKey key, List<Integer> route) {
        synchronized (CACHE_LOCK) {
            var cache = CLUSTER_ROUTE_CACHE.computeIfAbsent(graph, ignored -> new LinkedHashMap<>(64, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<ClusterRouteKey, List<Integer>> eldest) {
                    return size() > MAX_ROUTE_CACHE;
                }
            });

            cache.put(key, route);
        }
    }

    private record PortalNode(
        PatchRef patch,
        double x,
        double z,
        double g,
        double f,
        PortalNode parent,
        NavPortal portal,
        boolean forward
    ) {}

    private static NavPath findPortalPath(
        NavGraph graph,
        PatchRef start,
        double startX,
        double startZ,
        PatchRef goal,
        double goalX,
        double goalZ,
        int maxStepUp,
        int maxStepDown,
        double upCostPerVoxel,
        double downCostPerVoxel
    ) {
        if (start.equals(goal)) {
            var y = graph.getVoxelY(start);

            var points = new ArrayList<PathPoint>();

            points.add(new PathPoint(startX, startZ, y));

            points.add(new PathPoint(goalX, goalZ, y));

            return new NavPath(points, distance(startX, startZ, goalX, goalZ));
        }

        var open = new PriorityQueue<PortalNode>(
            Comparator.comparingDouble(PortalNode::f).thenComparingDouble(node -> -node.g())
        );

        var best = new HashMap<PatchRef, Double>();

        open.add(new PortalNode(
            start,
            startX,
            startZ,
            0.0,
            distance(startX, startZ, goalX, goalZ),
            null,
            null,
            false
        ));

        best.put(start, 0.0);

        PortalNode result = null;

        while (!open.isEmpty()) {
            var node = open.poll();

            var known = best.get(node.patch());

            if (known != null && node.g() > known + EPSILON)
                continue;

            if (node.patch().equals(goal)) {
                result = node;

                break;
            }

            for (var portalId : graph.portalIdsOf(node.patch())) {
                var portal = graph.getPortal(portalId);

                if (!canCross(portal, node.patch(), maxStepUp, maxStepDown))
                    continue;

                var forward = portal.from().equals(node.patch());

                var next = forward ? portal.to() : portal.from();

                var x = portal.midX();

                var z = portal.midZ();

                var g = node.g()
                    + distance(node.x(), node.z(), x, z)
                    + verticalCost(portal, node.patch(), upCostPerVoxel, downCostPerVoxel);

                var previous = best.get(next);

                if (previous != null && g >= previous - EPSILON)
                    continue;

                best.put(next, g);

                open.add(new PortalNode(
                    next,
                    x,
                    z,
                    g,
                    g + distance(x, z, goalX, goalZ),
                    node,
                    portal,
                    forward
                ));
            }
        }

        if (result == null)
            return null;

        var chain = new ArrayList<PortalNode>();

        for (var node = result; node != null; node = node.parent())
            chain.add(node);

        Collections.reverse(chain);

        var points = new ArrayList<PathPoint>();

        points.add(new PathPoint(startX, startZ, graph.getVoxelY(start)));

        for (var index = 1; index < chain.size(); index++) {
            var node = chain.get(index);

            var portal = node.portal();

            var fromY = node.forward() ? portal.fromVoxelY() : portal.toVoxelY();

            var toY = node.forward() ? portal.toVoxelY() : portal.fromVoxelY();

            addPoint(points, node.x(), node.z(), fromY);

            addPoint(points, node.x(), node.z(), toY);
        }

        addPoint(points, goalX, goalZ, graph.getVoxelY(goal));

        var length = 0.0;

        for (var index = 1; index < points.size(); index++)
            length += distance(
                points.get(index - 1).x(),
                points.get(index - 1).z(),
                points.get(index).x(),
                points.get(index).z()
            );

        return new NavPath(points, length);
    }

    private static void addPoint(ArrayList<PathPoint> points, double x, double z, int voxelY) {
        if (!points.isEmpty()) {
            var last = points.get(points.size() - 1);

            if (last.voxelY() == voxelY && distance(last.x(), last.z(), x, z) <= EPSILON)
                return;
        }

        points.add(new PathPoint(x, z, voxelY));
    }

    private static double verticalCost(
        NavPortal portal,
        PatchRef patch,
        double upCostPerVoxel,
        double downCostPerVoxel
    ) {
        var delta = portal.from().equals(patch)
            ? portal.toVoxelY() - portal.fromVoxelY()
            : portal.fromVoxelY() - portal.toVoxelY();

        return delta > 0 ? delta * upCostPerVoxel : -delta * downCostPerVoxel;
    }

    private static double distance(double x1, double z1, double x2, double z2) {
        var dx = x1 - x2;

        var dz = z1 - z2;

        return Math.sqrt(dx * dx + dz * dz);
    }

    private static double cross(double ax, double az, double bx, double bz) {
        return ax * bz - az * bx;
    }

    public static boolean isReachable(NavGraph graph, PatchRef start, PatchRef goal, int maxStepUp, int maxStepDown) {
        Objects.requireNonNull(graph, "graph must be non-null");

        Objects.requireNonNull(start, "start must be non-null");

        Objects.requireNonNull(goal, "goal must be non-null");

        return reachable(graph, start, goal, maxStepUp, maxStepDown);
    }

    private static boolean reachable(NavGraph graph, PatchRef start, PatchRef goal, int maxStepUp, int maxStepDown) {
        if (start.equals(goal))
            return true;

        var open = new ArrayDeque<PatchRef>();

        var visited = new HashSet<PatchRef>();

        open.add(start);

        visited.add(start);

        while (!open.isEmpty()) {
            var patch = open.poll();

            for (var portalId : graph.portalIdsOf(patch)) {
                var portal = graph.getPortal(portalId);

                if (!canCross(portal, patch, maxStepUp, maxStepDown))
                    continue;

                var next = portal.from().equals(patch) ? portal.to() : portal.from();

                if (!visited.add(next))
                    continue;

                if (next.equals(goal))
                    return true;

                open.add(next);
            }
        }

        return false;
    }

    private static boolean canCross(NavPortal portal, PatchRef patch, int maxStepUp, int maxStepDown) {
        if (portal.bypassHeight())
            return true;

        var delta = portal.from().equals(patch)
            ? portal.toVoxelY() - portal.fromVoxelY()
            : portal.fromVoxelY() - portal.toVoxelY();

        return delta <= maxStepUp && -delta <= maxStepDown;
    }

    private enum Kind { ROOT, INTERVAL, FINAL }

    private record RootKey(int x, int z, PatchRef patch) {}

    private static final class Node {
        private final Kind kind;

        private final Node parent;

        private final double rx, rz, g, f;

        private final PatchRef patch;

        private final int crossPortal;

        private final boolean crossForward;

        private final int skipPortal;

        private final NavPortal portal;

        private final boolean forward;

        private final double ax, az, bx, bz;

        private final boolean aVertex, bVertex;

        private final boolean hasVia;

        private final double viaX, viaZ;

        private Node(Kind kind, Node parent, double rx, double rz, double g, double f,
                     PatchRef patch, int crossPortal, boolean crossForward, int skipPortal,
                     NavPortal portal, boolean forward, double ax, double az, double bx, double bz, boolean aVertex, boolean bVertex,
                     boolean hasVia, double viaX, double viaZ) {
            this.kind = kind;
            this.parent = parent;
            this.rx = rx;
            this.rz = rz;
            this.g = g;
            this.f = f;
            this.patch = patch;
            this.crossPortal = crossPortal;
            this.crossForward = crossForward;
            this.skipPortal = skipPortal;
            this.portal = portal;
            this.forward = forward;
            this.ax = ax;
            this.az = az;
            this.bx = bx;
            this.bz = bz;
            this.aVertex = aVertex;
            this.bVertex = bVertex;
            this.hasVia = hasVia;
            this.viaX = viaX;
            this.viaZ = viaZ;
        }

        private static Node root(Node parent, double x, double z, double g, double f, PatchRef patch, int crossPortal, boolean crossForward, int skipPortal) {
            return new Node(Kind.ROOT, parent, x, z, g, f, patch, crossPortal, crossForward, skipPortal, null, false, 0, 0, 0, 0, false, false, false, 0, 0);
        }

        private static Node interval(Node parent, double rx, double rz, double g, double f, NavPortal portal, boolean forward, double ax, double az, double bx, double bz, boolean aVertex, boolean bVertex) {
            return new Node(Kind.INTERVAL, parent, rx, rz, g, f, null, -1, false, -1, portal, forward, ax, az, bx, bz, aVertex, bVertex, false, 0, 0);
        }

        private static Node finalNode(Node parent, double cost, boolean hasVia, double viaX, double viaZ) {
            return new Node(Kind.FINAL, parent, 0, 0, cost, cost, null, -1, false, -1, null, false, 0, 0, 0, 0, false, false, hasVia, viaX, viaZ);
        }
    }

    private enum EventType { VERTEX, CROSS_AT, CROSS_EDGE }

    private record Event(EventType type, double x, double z, NavPortal portal, boolean forward) {}

    private static final class Search {
        private final NavGraph graph;

        private final PatchRef start;

        private final double startX;

        private final double startZ;

        private final PatchRef goal;

        private final double goalX;

        private final double goalZ;

        private final int maxStepUp;

        private final int maxStepDown;

        private final double upCostPerVoxel;

        private final double downCostPerVoxel;

        private final Set<PatchRef> allowedPatches;

        private final PriorityQueue<Node> open = new PriorityQueue<>(
            Comparator.comparingDouble((Node n) -> n.f).thenComparingDouble(n -> -n.g)
        );

        private final HashMap<RootKey, Double> bestRootCost = new HashMap<>();

        private Search(
            NavGraph graph,
            PatchRef start,
            double startX,
            double startZ,
            PatchRef goal,
            double goalX,
            double goalZ,
            int maxStepUp,
            int maxStepDown,
            double upCostPerVoxel,
            double downCostPerVoxel,
            Set<PatchRef> allowedPatches
        ) {
            this.graph = graph;
            this.start = start;
            this.startX = startX;
            this.startZ = startZ;
            this.goal = goal;
            this.goalX = goalX;
            this.goalZ = goalZ;
            this.maxStepUp = maxStepUp;
            this.maxStepDown = maxStepDown;
            this.upCostPerVoxel = upCostPerVoxel;
            this.downCostPerVoxel = downCostPerVoxel;
            this.allowedPatches = allowedPatches;
        }

        private NavPath run() {
            if (start.equals(goal)) {
                var voxelY = graph.getVoxelY(start);

                var points = new ArrayList<PathPoint>();

                points.add(new PathPoint(startX, startZ, voxelY));

                points.add(new PathPoint(goalX, goalZ, voxelY));

                return new NavPath(points, distance(startX, startZ, goalX, goalZ));
            }

            open.add(Node.root(null, startX, startZ, 0.0, distance(startX, startZ, goalX, goalZ), start, -1, false, -1));

            var iterations = 0;

            while (!open.isEmpty()) {
                if (iterations++ >= MAX_SEARCH_EXPANSIONS)
                    return null;

                var node = open.poll();

                switch (node.kind) {
                    case FINAL -> {
                        return buildPath(node);
                    }
                    case ROOT -> {
                        if (!isStale(node))
                            expandRoot(node);
                    }
                    case INTERVAL -> expandInterval(node);
                }
            }

            return null;
        }

        private void expandRoot(Node node) {
            var patch = node.patch;

            if (patch.equals(goal)) {
                pushFinal(node, node.g + distance(node.rx, node.rz, goalX, goalZ), false, 0, 0);

                return;
            }

            for (var portalId : graph.portalIdsOf(patch)) {
                if (portalId == node.skipPortal)
                    continue;

                var portal = graph.getPortal(portalId);

                if (!canCross(portal, patch))
                    continue;

                var forward = portal.from().equals(patch);

                var next = forward ? portal.to() : portal.from();

                if (!allowedPatches.contains(next))
                    continue;

                var region = portal.region();

                if (portal.isPoint()) {
                    var cost = node.g + distance(node.rx, node.rz, region.minX(), region.minZ()) + verticalCost(portal, patch);

                    offerRoot(region.minX(), region.minZ(), next, cost, node, portalId, forward, portalId);

                    continue;
                }

                if (isOnSegment(node.rx, node.rz, region)) {
                    offerRoot(node.rx, node.rz, next, node.g + verticalCost(portal, patch), node, portalId, forward, portalId);

                    continue;
                }

                if (isEdgeOn(node.rx, node.rz, region)) {
                    slideAlong(node, node.rx, node.rz, region, next, portalId, forward, node.g + verticalCost(portal, patch));

                    continue;
                }

                pushInterval(node, node.rx, node.rz, node.g + verticalCost(portal, patch), region.minX(), region.minZ(), region.maxX(), region.maxZ(), true, true, portal, forward);
            }
        }

        private static boolean isEdgeOn(double rx, double rz, ContactRegion region) {
            return Math.abs(cross(region.minX() - rx, region.minZ() - rz, region.maxX() - rx, region.maxZ() - rz)) <= CROSS_EPSILON;
        }

        private void slideAlong(Node parent, double rx, double rz, ContactRegion region, PatchRef next, int portalId, boolean forward, double baseCost) {
            var d0 = distance(rx, rz, region.minX(), region.minZ());

            var d1 = distance(rx, rz, region.maxX(), region.maxZ());

            var useMin = d0 <= d1;

            var x = useMin ? region.minX() : region.maxX();

            var z = useMin ? region.minZ() : region.maxZ();

            offerRoot(x, z, next, baseCost + Math.min(d0, d1), parent, portalId, forward, portalId);
        }

        private void expandInterval(Node node) {
            var portal = node.portal;

            var patch = node.forward ? portal.to() : portal.from();

            if (patch.equals(goal)) {
                var route = route(node.rx, node.rz, node.ax, node.az, node.bx, node.bz, portal);

                var cost = node.g + route[0];

                var mode = (int) route[1];

                if (mode == 0)
                    pushFinal(node, cost, false, 0, 0);
                else if (mode == 1 && node.aVertex)
                    pushFinal(node, cost, true, node.ax, node.az);
                else if (mode == 2 && node.bVertex)
                    pushFinal(node, cost, true, node.bx, node.bz);

                return;
            }

            var rx = node.rx;

            var rz = node.rz;

            var ux = node.ax - rx;

            var uz = node.az - rz;

            var wx = node.bx - rx;

            var wz = node.bz - rz;

            for (var portalId : graph.portalIdsOf(patch)) {
                if (portalId == portal.id())
                    continue;

                var other = graph.getPortal(portalId);

                if (!canCross(other, patch))
                    continue;

                var forward = other.from().equals(patch);

                var next = forward ? other.to() : other.from();

                if (!allowedPatches.contains(next))
                    continue;

                var region = other.region();

                if (other.isPoint()) {
                    var vx = region.minX() - rx;

                    var vz = region.minZ() - rz;

                    if (cross(ux, uz, vx, vz) <= CROSS_EPSILON && cross(wx, wz, vx, vz) >= -CROSS_EPSILON)
                        offerRoot(region.minX(), region.minZ(), next, node.g + Math.sqrt(vx * vx + vz * vz) + verticalCost(other, patch), node, portalId, forward, portalId);

                    continue;
                }

                if (isSameLine(other, portal))
                    continue;

                if (isEdgeOn(rx, rz, region)) {
                    var d0 = distance(rx, rz, region.minX(), region.minZ());

                    var d1 = distance(rx, rz, region.maxX(), region.maxZ());

                    var vx = (d0 <= d1 ? region.minX() : region.maxX()) - rx;

                    var vz = (d0 <= d1 ? region.minZ() : region.maxZ()) - rz;

                    if (cross(ux, uz, vx, vz) <= CROSS_EPSILON && cross(wx, wz, vx, vz) >= -CROSS_EPSILON)
                        slideAlong(node, rx, rz, region, next, portalId, forward, node.g + verticalCost(other, patch));

                    continue;
                }

                var p0x = (double) region.minX();

                var p0z = (double) region.minZ();

                var dx = region.maxX() - p0x;

                var dz = region.maxZ() - p0z;

                var range = new double[] { 0.0, 1.0 };

                clip(range, cross(ux, uz, p0x - rx, p0z - rz), cross(ux, uz, dx, dz));

                clip(range, -cross(wx, wz, p0x - rx, p0z - rz), -cross(wx, wz, dx, dz));

                if (range[1] - range[0] <= EPSILON)
                    continue;

                pushInterval(
                    node, rx, rz, node.g + verticalCost(other, patch),
                    p0x + dx * range[0], p0z + dz * range[0],
                    p0x + dx * range[1], p0z + dz * range[1],
                    range[0] <= EPSILON, range[1] >= 1.0 - EPSILON,
                    other, forward
                );
            }

            if (node.aVertex)
                offerRoot(node.ax, node.az, patch, node.g + distance(rx, rz, node.ax, node.az), node, -1, false, portal.id());

            if (node.bVertex)
                offerRoot(node.bx, node.bz, patch, node.g + distance(rx, rz, node.bx, node.bz), node, -1, false, portal.id());
        }

        private void offerRoot(double x, double z, PatchRef patch, double g, Node parent, int crossPortal, boolean crossForward, int skipPortal) {
            var key = new RootKey((int) Math.round(x), (int) Math.round(z), patch);

            var best = bestRootCost.get(key);

            if (best != null && g >= best - EPSILON)
                return;

            bestRootCost.put(key, g);

            open.add(Node.root(parent, x, z, g, g + distance(x, z, goalX, goalZ), patch, crossPortal, crossForward, skipPortal));
        }

        private boolean isStale(Node node) {
            if (node.parent == null)
                return false;

            var best = bestRootCost.get(new RootKey((int) Math.round(node.rx), (int) Math.round(node.rz), node.patch));

            return best != null && node.g > best + EPSILON;
        }

        private void pushInterval(Node parent, double rx, double rz, double g, double p0x, double p0z, double p1x, double p1z, boolean p0Vertex, boolean p1Vertex, NavPortal portal, boolean forward) {
            var crs = cross(p0x - rx, p0z - rz, p1x - rx, p1z - rz);

            if (Math.abs(crs) <= CROSS_EPSILON)
                return;

            var swap = crs > 0;

            var ax = swap ? p1x : p0x;

            var az = swap ? p1z : p0z;

            var bx = swap ? p0x : p1x;

            var bz = swap ? p0z : p1z;

            var aVertex = swap ? p1Vertex : p0Vertex;

            var bVertex = swap ? p0Vertex : p1Vertex;

            var route = route(rx, rz, ax, az, bx, bz, portal);

            open.add(Node.interval(parent, rx, rz, g, g + route[0], portal, forward, ax, az, bx, bz, aVertex, bVertex));
        }

        private void pushFinal(Node parent, double cost, boolean hasVia, double viaX, double viaZ) {
            open.add(Node.finalNode(parent, cost, hasVia, viaX, viaZ));
        }

        private double[] route(double rx, double rz, double ax, double az, double bx, double bz, NavPortal portal) {
            var region = portal.region();

            var vertical = region.minX() == region.maxX();

            var line = vertical ? region.minX() : region.minZ();

            var rLine = vertical ? rx : rz;

            var rAlong = vertical ? rz : rx;

            var gLine = vertical ? goalX : goalZ;

            var gAlong = vertical ? goalZ : goalX;

            var aAlong = vertical ? az : ax;

            var bAlong = vertical ? bz : bx;

            var lo = Math.min(aAlong, bAlong);

            var hi = Math.max(aAlong, bAlong);

            var effectiveGoalLine = (rLine - line) * (gLine - line) > 0 ? 2 * line - gLine : gLine;

            var denominator = effectiveGoalLine - rLine;

            if (Math.abs(denominator) > EPSILON) {
                var t = (line - rLine) / denominator;

                if (t >= -EPSILON && t <= 1.0 + EPSILON) {
                    var along = rAlong + t * (gAlong - rAlong);

                    if (along >= lo - EPSILON && along <= hi + EPSILON) {
                        var dLine = effectiveGoalLine - rLine;

                        var dAlong = gAlong - rAlong;

                        return new double[] { Math.sqrt(dLine * dLine + dAlong * dAlong), 0 };
                    }
                }
            }

            var viaA = distance(rx, rz, ax, az) + distance(ax, az, goalX, goalZ);

            var viaB = distance(rx, rz, bx, bz) + distance(bx, bz, goalX, goalZ);

            return viaA <= viaB ? new double[] { viaA, 1 } : new double[] { viaB, 2 };
        }

        private static void clip(double[] range, double c0, double c1) {
            if (Math.abs(c1) <= 1.0E-12) {
                if (c0 > CROSS_EPSILON) {
                    range[0] = 1.0;

                    range[1] = 0.0;
                }

                return;
            }

            var bound = (CROSS_EPSILON - c0) / c1;

            if (c1 > 0)
                range[1] = Math.min(range[1], bound);
            else
                range[0] = Math.max(range[0], bound);
        }

        private static boolean isOnSegment(double x, double z, ContactRegion region) {
            return x >= region.minX() - EPSILON && x <= region.maxX() + EPSILON
                && z >= region.minZ() - EPSILON && z <= region.maxZ() + EPSILON;
        }

        private static boolean isSameLine(NavPortal a, NavPortal b) {
            if (a.isPoint() || b.isPoint())
                return false;

            var ra = a.region();

            var rb = b.region();

            var aVertical = ra.minX() == ra.maxX();

            var bVertical = rb.minX() == rb.maxX();

            if (aVertical != bVertical)
                return false;

            return aVertical ? ra.minX() == rb.minX() : ra.minZ() == rb.minZ();
        }

        private double verticalCost(NavPortal portal, PatchRef patch) {
            var delta = portal.from().equals(patch)
                ? portal.toVoxelY() - portal.fromVoxelY()
                : portal.fromVoxelY() - portal.toVoxelY();

            if (delta > 0)
                return delta * upCostPerVoxel;

            return -delta * downCostPerVoxel;
        }

        private boolean canCross(NavPortal portal, PatchRef patch) {
            return NavPathfinder.canCross(portal, patch, maxStepUp, maxStepDown);
        }

        private NavPath buildPath(Node finalNode) {
            var chain = new ArrayList<Node>();

            for (var node = finalNode; node != null; node = node.parent)
                chain.add(node);

            Collections.reverse(chain);

            var events = new ArrayList<Event>();

            for (var node : chain) {
                switch (node.kind) {
                    case ROOT -> {
                        if (node.crossPortal >= 0)
                            events.add(new Event(EventType.CROSS_AT, node.rx, node.rz, graph.getPortal(node.crossPortal), node.crossForward));
                        else
                            events.add(new Event(EventType.VERTEX, node.rx, node.rz, null, false));
                    }
                    case INTERVAL -> events.add(new Event(EventType.CROSS_EDGE, 0, 0, node.portal, node.forward));
                    case FINAL -> {
                        if (node.hasVia)
                            events.add(new Event(EventType.VERTEX, node.viaX, node.viaZ, null, false));

                        events.add(new Event(EventType.VERTEX, goalX, goalZ, null, false));
                    }
                }
            }

            var points = new ArrayList<PathPoint>();

            var currentY = graph.getVoxelY(start);

            for (var i = 0; i < events.size(); i++) {
                var event = events.get(i);

                double x;

                double z;

                if (event.type() == EventType.CROSS_EDGE) {
                    var previous = previousVertex(events, i);

                    var following = nextVertex(events, i);

                    var hit = intersect(previous.x(), previous.z(), following.x(), following.z(), event.portal());

                    x = hit[0];

                    z = hit[1];
                } else {
                    x = event.x();

                    z = event.z();
                }

                if (event.type() == EventType.VERTEX) {
                    addPoint(points, x, z, currentY);

                    continue;
                }

                var portal = event.portal();

                var fromY = event.forward() ? portal.fromVoxelY() : portal.toVoxelY();

                var toY = event.forward() ? portal.toVoxelY() : portal.fromVoxelY();

                addPoint(points, x, z, fromY);

                addPoint(points, x, z, toY);

                currentY = toY;
            }

            var length = 0.0;

            for (var i = 1; i < points.size(); i++)
                length += distance(points.get(i - 1).x(), points.get(i - 1).z(), points.get(i).x(), points.get(i).z());

            return new NavPath(points, length);
        }

        private static Event previousVertex(ArrayList<Event> events, int index) {
            for (var i = index - 1; i >= 0; i--)
                if (events.get(i).type() != EventType.CROSS_EDGE)
                    return events.get(i);

            throw new IllegalStateException("Path has no vertex before a crossing.");
        }

        private static Event nextVertex(ArrayList<Event> events, int index) {
            for (var i = index + 1; i < events.size(); i++)
                if (events.get(i).type() != EventType.CROSS_EDGE)
                    return events.get(i);

            throw new IllegalStateException("Path has no vertex after a crossing.");
        }

        private static double[] intersect(double px, double pz, double qx, double qz, NavPortal portal) {
            var region = portal.region();

            if (region.minX() == region.maxX()) {
                var line = (double) region.minX();

                var dx = qx - px;

                if (Math.abs(dx) <= EPSILON)
                    return new double[] { line, clamp(pz, region.minZ(), region.maxZ()) };

                var t = clamp((line - px) / dx, 0.0, 1.0);

                return new double[] { line, clamp(pz + t * (qz - pz), region.minZ(), region.maxZ()) };
            }

            var line = (double) region.minZ();

            var dz = qz - pz;

            if (Math.abs(dz) <= EPSILON)
                return new double[] { clamp(px, region.minX(), region.maxX()), line };

            var t = clamp((line - pz) / dz, 0.0, 1.0);

            return new double[] { clamp(px + t * (qx - px), region.minX(), region.maxX()), line };
        }

        private static double clamp(double value, double min, double max) {
            return Math.max(min, Math.min(max, value));
        }

        private static void addPoint(ArrayList<PathPoint> points, double x, double z, int voxelY) {
            if (!points.isEmpty()) {
                var last = points.get(points.size() - 1);

                if (last.voxelY() == voxelY && distance(last.x(), last.z(), x, z) <= EPSILON)
                    return;
            }

            points.add(new PathPoint(x, z, voxelY));
        }
    }
}
