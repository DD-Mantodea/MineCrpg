package com.mantodea.minecrpg.navigation.query;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.graph.NavPath;
import com.mantodea.minecrpg.navigation.graph.PathPoint;
import com.mantodea.minecrpg.navigation.world.CollisionSource;

public final class PathSmoother {
    private static final double EPSILON = 1.0E-6;

    private static final int CURVE_SAMPLES = 6;

    private PathSmoother() {}

    public static NavPath smooth(CollisionSource source, AgentProfile profile, NavPath path) {
        var result = new ArrayList<PathPoint>();

        for (var section : splitSections(path.points())) {
            var smoothed = smoothSection(source, profile, section);

            for (var point : smoothed)
                addPoint(result, point);
        }

        var length = 0.0;

        for (var i = 1; i < result.size(); i++)
            length += distance(result.get(i - 1), result.get(i));

        return new NavPath(result, length);
    }

    private static ArrayList<ArrayList<PathPoint>> splitSections(ArrayList<PathPoint> points) {
        var sections = new ArrayList<ArrayList<PathPoint>>();

        ArrayList<PathPoint> current = null;

        for (var point : points) {
            if (current == null || current.get(current.size() - 1).voxelY() != point.voxelY()) {
                current = new ArrayList<>();

                sections.add(current);

                current.add(point);
            } else {
                current.add(point);
            }
        }

        return sections;
    }

    private static ArrayList<PathPoint> smoothSection(CollisionSource source, AgentProfile profile, ArrayList<PathPoint> section) {
        section = simplifySection(section);

        var result = new ArrayList<PathPoint>();

        if (section.size() <= 2) {
            result.addAll(section);

            return result;
        }

        var halfWidth = profile.halfWidthVoxels();

        var height = profile.heightVoxels();

        addPoint(result, section.get(0));

        for (var i = 1; i < section.size() - 1; i++) {
            var previous = section.get(i - 1);

            var current = section.get(i);

            var next = section.get(i + 1);

            var ax = previous.x() - current.x();

            var az = previous.z() - current.z();

            var bx = next.x() - current.x();

            var bz = next.z() - current.z();

            var lengthA = Math.sqrt(ax * ax + az * az);

            var lengthB = Math.sqrt(bx * bx + bz * bz);

            if (lengthA <= EPSILON || lengthB <= EPSILON) {
                addPoint(result, current);

                continue;
            }

            var cross = ax * bz - az * bx;

            var dot = ax * bx + az * bz;

            if (Math.abs(cross) <= EPSILON) {
                if (dot < 0.0)
                    addPoint(result, current);

                continue;
            }

            var tangent = Math.min(lengthA, lengthB) * 0.5;

            var smoothed = false;

            for (var attempt = 0; attempt < 5; attempt++) {
                var startX = current.x() + ax / lengthA * tangent;

                var startZ = current.z() + az / lengthA * tangent;

                var endX = current.x() + bx / lengthB * tangent;

                var endZ = current.z() + bz / lengthB * tangent;

                var samples = sampleCount(startX, startZ, current.x(), current.z(), endX, endZ);

                if (isCurveValid(source, current.voxelY(), current.x(), current.z(), startX, startZ, endX, endZ, halfWidth, height, samples)) {
                    addPoint(result, new PathPoint(startX, startZ, current.voxelY()));

                    for (var sample = 1; sample <= samples; sample++) {
                        var t = sample / (double) samples;

                        var inverse = 1.0 - t;

                        var x = inverse * inverse * startX + 2.0 * inverse * t * current.x() + t * t * endX;

                        var z = inverse * inverse * startZ + 2.0 * inverse * t * current.z() + t * t * endZ;

                        addPoint(result, new PathPoint(x, z, current.voxelY()));
                    }

                    addPoint(result, new PathPoint(endX, endZ, current.voxelY()));

                    smoothed = true;

                    break;
                }

                tangent *= 0.5;
            }

            if (!smoothed)
                smoothed = tryOutwardCubic(source, current, previous, next, lengthA, lengthB, halfWidth, height, result);

            if (!smoothed)
                addPoint(result, current);
        }

        addPoint(result, section.get(section.size() - 1));

        return result;
    }

    private static boolean isCurveValid(
        CollisionSource source, int voxelY,
        double controlX, double controlZ,
        double startX, double startZ,
        double endX, double endZ,
        int halfWidth, int height, int samples
    ) {
        for (var sample = 0; sample <= samples; sample++) {
            var t = sample / (double) samples;

            var inverse = 1.0 - t;

            var x = inverse * inverse * startX + 2.0 * inverse * t * controlX + t * t * endX;

            var z = inverse * inverse * startZ + 2.0 * inverse * t * controlZ + t * t * endZ;

            if (!NavMeshDeriver.isWalkableCenter(source, voxelY, x, z, halfWidth, height))
                return false;
        }

        return true;
    }

    private static ArrayList<PathPoint> simplifySection(ArrayList<PathPoint> section) {
        var result = new ArrayList<PathPoint>();

        for (var point : section) {
            while (result.size() >= 2) {
                var previous = result.get(result.size() - 2);

                var current = result.get(result.size() - 1);

                var firstX = current.x() - previous.x();

                var firstZ = current.z() - previous.z();

                var secondX = point.x() - current.x();

                var secondZ = point.z() - current.z();

                var firstLength = Math.hypot(firstX, firstZ);

                var secondLength = Math.hypot(secondX, secondZ);

                if (firstLength <= EPSILON || secondLength <= EPSILON) {
                    result.remove(result.size() - 1);

                    continue;
                }

                var cross = firstX * secondZ - firstZ * secondX;

                var dot = firstX * secondX + firstZ * secondZ;

                if (dot > 0.0 && Math.abs(cross) <= 0.02 * firstLength * secondLength) {
                    result.remove(result.size() - 1);
                } else {
                    break;
                }
            }

            result.add(point);
        }

        return result;
    }

    private static boolean tryOutwardCubic(
        CollisionSource source,
        PathPoint current,
        PathPoint previous,
        PathPoint next,
        double lengthA,
        double lengthB,
        int halfWidth,
        int height,
        ArrayList<PathPoint> result
    ) {
        var inX = (current.x() - previous.x()) / lengthA;

        var inZ = (current.z() - previous.z()) / lengthA;

        var outX = (next.x() - current.x()) / lengthB;

        var outZ = (next.z() - current.z()) / lengthB;

        var maxTangent = Math.min(lengthA, lengthB) * 0.5;

        for (var attempt = 0; attempt < 5; attempt++) {
            var tangent = maxTangent * Math.pow(0.5, attempt);

            var startX = current.x() - inX * tangent;

            var startZ = current.z() - inZ * tangent;

            var endX = current.x() + outX * tangent;

            var endZ = current.z() + outZ * tangent;

            for (var factor = 0; factor < 3; factor++) {
                var k = tangent * (factor == 0 ? 0.5 : factor == 1 ? 0.35 : 0.25);

                var control1X = current.x() + inX * k;

                var control1Z = current.z() + inZ * k;

                var control2X = current.x() - outX * k;

                var control2Z = current.z() - outZ * k;

                var samples = Math.max(6, (int) Math.ceil(
                    Math.hypot(startX - control1X, startZ - control1Z)
                        + Math.hypot(control1X - control2X, control1Z - control2Z)
                        + Math.hypot(control2X - endX, control2Z - endZ)
                ));

                var valid = true;

                for (var sample = 0; sample <= samples; sample++) {
                    var t = sample / (double) samples;

                    var inverse = 1.0 - t;

                    var x = inverse * inverse * inverse * startX
                        + 3.0 * inverse * inverse * t * control1X
                        + 3.0 * inverse * t * t * control2X
                        + t * t * t * endX;

                    var z = inverse * inverse * inverse * startZ
                        + 3.0 * inverse * inverse * t * control1Z
                        + 3.0 * inverse * t * t * control2Z
                        + t * t * t * endZ;

                    if (!NavMeshDeriver.isWalkableCenter(source, current.voxelY(), x, z, halfWidth, height)) {
                        valid = false;

                        break;
                    }
                }

                if (!valid)
                    continue;

                addPoint(result, new PathPoint(startX, startZ, current.voxelY()));

                for (var sample = 1; sample < samples; sample++) {
                    var t = sample / (double) samples;

                    var inverse = 1.0 - t;

                    addPoint(result, new PathPoint(
                        inverse * inverse * inverse * startX
                            + 3.0 * inverse * inverse * t * control1X
                            + 3.0 * inverse * t * t * control2X
                            + t * t * t * endX,
                        inverse * inverse * inverse * startZ
                            + 3.0 * inverse * inverse * t * control1Z
                            + 3.0 * inverse * t * t * control2Z
                            + t * t * t * endZ,
                        current.voxelY()
                    ));
                }

                addPoint(result, new PathPoint(endX, endZ, current.voxelY()));

                return true;
            }
        }

        return false;
    }

    private static int sampleCount(double startX, double startZ, double controlX, double controlZ, double endX, double endZ) {
        var first = Math.hypot(startX - controlX, startZ - controlZ);

        var second = Math.hypot(endX - controlX, endZ - controlZ);

        return Math.max(CURVE_SAMPLES, (int) Math.ceil(first + second));
    }

    private static void addPoint(ArrayList<PathPoint> points, PathPoint point) {
        if (!points.isEmpty()) {
            var last = points.get(points.size() - 1);

            if (last.voxelY() == point.voxelY() && distance(last, point) <= EPSILON)
                return;
        }

        points.add(point);
    }

    private static double distance(PathPoint a, PathPoint b) {
        var dx = a.x() - b.x();

        var dz = a.z() - b.z();

        return Math.sqrt(dx * dx + dz * dz);
    }
}
