package com.mantodea.minecrpg.navigation.query;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.PriorityQueue;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class FlightPlanner {
    private static final int BASE_STEP = 4;

    private static final int MARGIN = 256;

    private static final int MAX_CELLS = 2_000_000;

    private static final int MAX_EXPANSIONS = 300_000;

    private static final long MAX_SEARCH_NANOS = 500_000_000L;

    private static final int MAX_SAMPLES = 1024;

    private FlightPlanner() {}

    public static ArrayList<NavPoint> findPath(
        CollisionSource source,
        AgentProfile profile,
        NavPoint start,
        NavPoint goal,
        NavQueryOptions options
    ) {
        if (!profile.canFly())
            return null;

        var halfWidth = profile.halfWidthVoxels();

        var height = profile.heightVoxels();

        if (!isFreeBody(source, start, halfWidth, height) || !isFreeBody(source, goal, halfWidth, height))
            return null;

        var step = BASE_STEP;

        Grid grid = null;

        while (step <= 32) {
            grid = buildGrid(source, start, goal, step);

            if (grid == null)
                return null;

            if (grid.volume() <= MAX_CELLS)
                break;

            step *= 2;
        }

        if (grid == null)
            return null;

        var startCell = findNearbyCell(source, grid, start, halfWidth, height);

        var goalCell = findNearbyCell(source, grid, goal, halfWidth, height);

        if (startCell < 0 || goalCell < 0)
            return null;

        var path = search(source, grid, startCell, goalCell, halfWidth, height, goal);

        if (path == null)
            return null;

        var points = new ArrayList<NavPoint>();

        points.add(start);

        for (var index : path) {
            var point = grid.center(index);

            if (distance(points.get(points.size() - 1), point) > 1.0E-6)
                points.add(point);
        }

        if (distance(points.get(points.size() - 1), goal) > 1.0E-6)
            points.add(goal);

        var pulled = pull(source, points, halfWidth, height);

        var smoothed = smooth(source, pulled, halfWidth, height);

        var length = 0.0;

        for (var i = 1; i < smoothed.size(); i++)
            length += distance(smoothed.get(i - 1), smoothed.get(i));

        var blocks = length / 16.0;

        var actionPoints = blocks * options.actionCostPerBlock();

        if (actionPoints > options.maxActionPoints())
            return null;

        return new ArrayList<>(smoothed);
    }

    private static Grid buildGrid(CollisionSource source, NavPoint start, NavPoint goal, int step) {
        var minVoxelX = source.getMinBlockX() * 16;

        var maxVoxelX = (source.getMaxBlockX() + 1) * 16;

        var minVoxelY = source.getMinBlockY() * 16;

        var maxVoxelY = (source.getMaxBlockY() + 1) * 16;

        var minVoxelZ = source.getMinBlockZ() * 16;

        var maxVoxelZ = (source.getMaxBlockZ() + 1) * 16;

        var minX = Math.max(minVoxelX, alignDown((int) Math.floor(Math.min(start.x(), goal.x())) - MARGIN, step));

        var maxX = Math.min(maxVoxelX, alignUp((int) Math.ceil(Math.max(start.x(), goal.x())) + MARGIN, step));

        var minY = Math.max(minVoxelY, alignDown((int) Math.floor(Math.min(start.y(), goal.y())) - MARGIN, step));

        var maxY = Math.min(maxVoxelY, alignUp((int) Math.ceil(Math.max(start.y(), goal.y())) + MARGIN, step));

        var minZ = Math.max(minVoxelZ, alignDown((int) Math.floor(Math.min(start.z(), goal.z())) - MARGIN, step));

        var maxZ = Math.min(maxVoxelZ, alignUp((int) Math.ceil(Math.max(start.z(), goal.z())) + MARGIN, step));

        if (minX >= maxX || minY >= maxY || minZ >= maxZ)
            return null;

        var nx = Math.max(1, Math.ceilDiv(maxX - minX, step));

        var ny = Math.max(1, Math.ceilDiv(maxY - minY, step));

        var nz = Math.max(1, Math.ceilDiv(maxZ - minZ, step));

        return new Grid(minX, minY, minZ, step, nx, ny, nz);
    }

    private static int findNearbyCell(CollisionSource source, Grid grid, NavPoint point, int halfWidth, int height) {
        var baseX = (int) Math.floor((point.x() - grid.minX) / grid.step);

        var baseY = (int) Math.floor((point.y() - grid.minY) / grid.step);

        var baseZ = (int) Math.floor((point.z() - grid.minZ) / grid.step);

        var best = -1;

        var bestDistance = Double.POSITIVE_INFINITY;

        for (var dx = -2; dx <= 2; dx++) {
            for (var dy = -2; dy <= 2; dy++) {
                for (var dz = -2; dz <= 2; dz++) {
                    var x = baseX + dx;

                    var y = baseY + dy;

                    var z = baseZ + dz;

                    if (x < 0 || y < 0 || z < 0 || x >= grid.nx || y >= grid.ny || z >= grid.nz)
                        continue;

                    var index = grid.index(x, y, z);

                    var center = grid.center(index);

                    if (!isFreeBody(source, center, halfWidth, height) || !segmentFree(source, point, center, halfWidth, height, 4))
                        continue;

                    var distance = distance(point, center);

                    if (distance < bestDistance) {
                        bestDistance = distance;

                        best = index;
                    }
                }
            }
        }

        return best;
    }

    private static ArrayList<Integer> search(
        CollisionSource source, Grid grid, int startIndex, int goalIndex,
        int halfWidth, int height, NavPoint goal
    ) {
        var total = grid.volume();

        var g = new double[total];

        Arrays.fill(g, Double.POSITIVE_INFINITY);

        var parent = new int[total];

        Arrays.fill(parent, -1);

        var closed = new boolean[total];

        var freeCache = new byte[total];

        var open = new PriorityQueue<Node>(Comparator.comparingDouble(Node::f).thenComparingDouble(node -> -node.g()));

        var goalCenter = grid.center(goalIndex);

        g[startIndex] = 0.0;

        open.add(new Node(startIndex, 0.0, distance(grid.center(startIndex), goal)));

        var expansions = 0;

        var deadline = System.nanoTime() + MAX_SEARCH_NANOS;

        while (!open.isEmpty()) {
            if (++expansions > MAX_EXPANSIONS)
                return null;

            if ((expansions & 1023) == 0 && System.nanoTime() > deadline)
                return null;

            var node = open.poll();

            if (closed[node.index()])
                continue;

            if (node.g() > g[node.index()] + 1.0E-9)
                continue;

            closed[node.index()] = true;

            if (node.index() == goalIndex)
                break;

            var ix = grid.x(node.index());

            var iy = grid.y(node.index());

            var iz = grid.z(node.index());

            for (var direction = 0; direction < 6; direction++) {
                var nx = ix + (direction == 0 ? 1 : direction == 1 ? -1 : 0);

                var ny = iy + (direction == 2 ? 1 : direction == 3 ? -1 : 0);

                var nz = iz + (direction == 4 ? 1 : direction == 5 ? -1 : 0);

                if (nx < 0 || ny < 0 || nz < 0 || nx >= grid.nx || ny >= grid.ny || nz >= grid.nz)
                    continue;

                var next = grid.index(nx, ny, nz);

                if (closed[next])
                    continue;

                if (freeCache[next] == 0) {
                    freeCache[next] = isFreeBody(source, grid.center(next), halfWidth, height) ? (byte) 1 : (byte) 2;
                }

                if (freeCache[next] != 1)
                    continue;

                var currentCenter = grid.center(node.index());

                var nextCenter = grid.center(next);

                if (!segmentFree(source, currentCenter, nextCenter, halfWidth, height, 3))
                    continue;

                var candidate = node.g() + distance(currentCenter, nextCenter);

                if (candidate >= g[next])
                    continue;

                g[next] = candidate;

                parent[next] = node.index();

                open.add(new Node(next, candidate, candidate + distance(nextCenter, goalCenter)));
            }
        }

        if (!closed[goalIndex])
            return null;

        var result = new ArrayList<Integer>();

        var current = goalIndex;

        while (current != -1) {
            result.add(current);

            current = parent[current];
        }

        var reversed = new ArrayList<Integer>();

        for (var i = result.size() - 1; i >= 0; i--)
            reversed.add(result.get(i));

        return reversed;
    }

    private static ArrayList<NavPoint> pull(CollisionSource source, ArrayList<NavPoint> points, int halfWidth, int height) {
        if (points.size() <= 2)
            return new ArrayList<>(points);

        var result = new ArrayList<NavPoint>();

        var index = 0;

        result.add(points.get(0));

        while (index < points.size() - 1) {
            var next = points.size() - 1;

            while (next > index + 1 && !segmentFree(source, points.get(index), points.get(next), halfWidth, height, 0))
                next--;

            result.add(points.get(next));

            index = next;
        }

        return result;
    }

    private static ArrayList<NavPoint> smooth(CollisionSource source, ArrayList<NavPoint> points, int halfWidth, int height) {
        if (points.size() <= 2)
            return new ArrayList<>(points);

        var result = new ArrayList<NavPoint>();

        result.add(points.get(0));

        for (var i = 1; i < points.size() - 1; i++) {
            var previous = points.get(i - 1);

            var current = points.get(i);

            var next = points.get(i + 1);

            var inX = previous.x() - current.x();

            var inY = previous.y() - current.y();

            var inZ = previous.z() - current.z();

            var outX = next.x() - current.x();

            var outY = next.y() - current.y();

            var outZ = next.z() - current.z();

            var lengthIn = Math.sqrt(inX * inX + inY * inY + inZ * inZ);

            var lengthOut = Math.sqrt(outX * outX + outY * outY + outZ * outZ);

            if (lengthIn <= 1.0E-6 || lengthOut <= 1.0E-6) {
                addPoint(result, current);

                continue;
            }

            var tangent = Math.min(lengthIn, lengthOut) * 0.35;

            var smoothed = false;

            for (var attempt = 0; attempt < 5; attempt++) {
                var startX = current.x() + inX / lengthIn * tangent;

                var startY = current.y() + inY / lengthIn * tangent;

                var startZ = current.z() + inZ / lengthIn * tangent;

                var endX = current.x() + outX / lengthOut * tangent;

                var endY = current.y() + outY / lengthOut * tangent;

                var endZ = current.z() + outZ / lengthOut * tangent;

                var samples = sampleCount(startX, startY, startZ, current, endX, endY, endZ);

                if (curveFree(source, current, startX, startY, startZ, endX, endY, endZ, halfWidth, height, samples)) {
                    addPoint(result, new NavPoint(startX, startY, startZ));

                    for (var sample = 1; sample <= samples; sample++) {
                        var t = sample / (double) samples;

                        var inverse = 1.0 - t;

                        addPoint(result, new NavPoint(
                            inverse * inverse * startX + 2.0 * inverse * t * current.x() + t * t * endX,
                            inverse * inverse * startY + 2.0 * inverse * t * current.y() + t * t * endY,
                            inverse * inverse * startZ + 2.0 * inverse * t * current.z() + t * t * endZ
                        ));
                    }

                    addPoint(result, new NavPoint(endX, endY, endZ));

                    smoothed = true;

                    break;
                }

                tangent *= 0.5;
            }

            if (!smoothed)
                addPoint(result, current);
        }

        addPoint(result, points.get(points.size() - 1));

        return result;
    }

    private static boolean curveFree(
        CollisionSource source, NavPoint control,
        double startX, double startY, double startZ,
        double endX, double endY, double endZ,
        int halfWidth, int height, int samples
    ) {
        for (var sample = 0; sample <= samples; sample++) {
            var t = sample / (double) samples;

            var inverse = 1.0 - t;

            var point = new NavPoint(
                inverse * inverse * startX + 2.0 * inverse * t * control.x() + t * t * endX,
                inverse * inverse * startY + 2.0 * inverse * t * control.y() + t * t * endY,
                inverse * inverse * startZ + 2.0 * inverse * t * control.z() + t * t * endZ
            );

            if (!isFreeBody(source, point, halfWidth, height))
                return false;
        }

        return true;
    }

    private static boolean segmentFree(CollisionSource source, NavPoint start, NavPoint end, int halfWidth, int height, int minimumSamples) {
        var distance = distance(start, end);

        var samples = Math.min(MAX_SAMPLES, Math.max(minimumSamples, (int) Math.ceil(distance)));

        for (var i = 0; i <= samples; i++) {
            var t = samples == 0 ? 0.0 : i / (double) samples;

            var point = new NavPoint(
                start.x() + (end.x() - start.x()) * t,
                start.y() + (end.y() - start.y()) * t,
                start.z() + (end.z() - start.z()) * t
            );

            if (!isFreeBody(source, point, halfWidth, height))
                return false;
        }

        return true;
    }

    private static int sampleCount(double startX, double startY, double startZ, NavPoint control, double endX, double endY, double endZ) {
        var first = Math.sqrt((startX - control.x()) * (startX - control.x()) + (startY - control.y()) * (startY - control.y()) + (startZ - control.z()) * (startZ - control.z()));

        var second = Math.sqrt((endX - control.x()) * (endX - control.x()) + (endY - control.y()) * (endY - control.y()) + (endZ - control.z()) * (endZ - control.z()));

        return Math.min(MAX_SAMPLES, Math.max(6, (int) Math.ceil(first + second)));
    }

    private static boolean isFreeBody(CollisionSource source, NavPoint point, int halfWidth, int height) {
        var minX = (int) Math.floor(point.x() - halfWidth) - 1;

        var maxX = (int) Math.ceil(point.x() + halfWidth) + 1;

        var minZ = (int) Math.floor(point.z() - halfWidth) - 1;

        var maxZ = (int) Math.ceil(point.z() + halfWidth) + 1;

        var boxes = source.query(minX, minZ, maxX, maxZ);

        for (var box : boxes) {
            if (box.minY() >= point.y() + height || box.maxY() <= point.y())
                continue;

            if (overlaps(box, point, halfWidth))
                return false;
        }

        return true;
    }

    private static boolean overlaps(VoxelBox box, NavPoint point, int halfWidth) {
        if (halfWidth == 0)
            return point.x() >= box.minX() && point.x() <= box.maxX() && point.z() >= box.minZ() && point.z() <= box.maxZ();

        return box.minX() < point.x() + halfWidth && box.maxX() > point.x() - halfWidth
            && box.minZ() < point.z() + halfWidth && box.maxZ() > point.z() - halfWidth;
    }

    private static void addPoint(ArrayList<NavPoint> points, NavPoint point) {
        if (points.isEmpty() || distance(points.get(points.size() - 1), point) > 1.0E-6)
            points.add(point);
    }

    private static double distance(NavPoint a, NavPoint b) {
        var dx = a.x() - b.x();

        var dy = a.y() - b.y();

        var dz = a.z() - b.z();

        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private static int alignDown(int value, int step) {
        return Math.floorDiv(value, step) * step;
    }

    private static int alignUp(int value, int step) {
        return Math.ceilDiv(value, step) * step;
    }

    private record Node(int index, double g, double f) {}

    private record Grid(int minX, int minY, int minZ, int step, int nx, int ny, int nz) {
        private int volume() {
            return nx * ny * nz;
        }

        private int index(int x, int y, int z) {
            return (x * ny + y) * nz + z;
        }

        private int x(int index) {
            return index / (ny * nz);
        }

        private int y(int index) {
            return (index / nz) % ny;
        }

        private int z(int index) {
            return index % nz;
        }

        private NavPoint center(int index) {
            return new NavPoint(
                minX + (x(index) + 0.5) * step,
                minY + (y(index) + 0.5) * step,
                minZ + (z(index) + 0.5) * step
            );
        }
    }
}

