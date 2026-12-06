package com.mantodea.minecrpg.camera;

import java.util.ArrayList;
import java.util.Comparator;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CameraCollisionResolver {
    private static final double COLLISION_RADIUS = 0.15;

    private static final double COLLISION_MARGIN = 0.05;
    
    private static final double START_IGNORE_DISTANCE = 0.5;

    private static final double EPSILON = 1.0E-7;

    private CameraCollisionResolver() {}

    public static double resolveDistance(BlockGetter level, Entity entity, Vec3 focusPosition, Vec3 desiredPosition, double desiredDistance) {
        if (!(level instanceof CollisionGetter collisionGetter))
            return desiredDistance;

        if (desiredDistance <= START_IGNORE_DISTANCE)
            return desiredDistance;

        var direction = desiredPosition.subtract(focusPosition).normalize();

        var start = focusPosition.add(
            direction.scale(START_IGNORE_DISTANCE)
        );

        var end = desiredPosition;

        var searchBounds = new AABB(
            Math.min(start.x, end.x),
            Math.min(start.y, end.y),
            Math.min(start.z, end.z),
            Math.max(start.x, end.x),
            Math.max(start.y, end.y),
            Math.max(start.z, end.z)
        ).inflate(COLLISION_RADIUS);

        var segmentLength = desiredDistance - START_IGNORE_DISTANCE;

        var collisionIntervals = new ArrayList<Interval>();

        for (var shape : collisionGetter.getBlockCollisions(entity, searchBounds)) {
            for (var obstacle : shape.toAabbs()) {
                if (!intersectsSphere(start, obstacle, COLLISION_RADIUS))
                    continue;

                collisionIntervals.addAll(
                    getCollisionIntervals(start, end, obstacle, COLLISION_RADIUS)
                );
            }
        }

        if (collisionIntervals.isEmpty())
            return desiredDistance;

        var safeBoundary = findConnectedBoundary(collisionIntervals);

        if (safeBoundary < 0.0)
            return desiredDistance;

        var safeDistance = START_IGNORE_DISTANCE + safeBoundary * segmentLength;

        return Math.max(0, 
            Math.min(desiredDistance, safeDistance - COLLISION_MARGIN)
        );
    }

    private static boolean intersectsSphere(Vec3 center, AABB box, double radius) {
        var closestX = clamp(center.x, box.minX, box.maxX);
        var closestY = clamp(center.y, box.minY, box.maxY);
        var closestZ = clamp(center.z, box.minZ, box.maxZ);

        var dx = center.x - closestX;
        var dy = center.y - closestY;
        var dz = center.z - closestZ;

        return dx * dx + dy * dy + dz * dz <= radius * radius;
    }

    private static ArrayList<Interval> getCollisionIntervals(Vec3 start, Vec3 end, AABB box, double radius) {
        var movement = end.subtract(start);

        var cuts = new ArrayList<Double>();

        cuts.add(0.0);
        cuts.add(1.0);

        addAxisCrossing(cuts, start.x, movement.x, box.minX, box.maxX);
        addAxisCrossing(cuts, start.y, movement.y, box.minY, box.maxY);
        addAxisCrossing(cuts, start.z, movement.z, box.minZ, box.maxZ);

        cuts.sort(Double::compare);

        var intervals = new ArrayList<Interval>();

        for (var i = 0; i < cuts.size() - 1; i++) {
            var from = cuts.get(i);
            var to = cuts.get(i + 1);

            if (to - from <= EPSILON)
                continue;

            var middle = (from + to) * 0.5;

            var a = 0.0;
            var b = 0.0;
            var c = -radius * radius;

            var coefficlients = getAxisCoefficients(start.x, movement.x, middle, box.minX, box.maxX);

            a += coefficlients[0];
            b += coefficlients[1];
            c += coefficlients[2];

            coefficlients = getAxisCoefficients(start.y, movement.y, middle, box.minY, box.maxY);
            
            a += coefficlients[0];
            b += coefficlients[1];
            c += coefficlients[2];

            coefficlients = getAxisCoefficients(start.z, movement.z, middle, box.minZ, box.maxZ);
            
            a += coefficlients[0];
            b += coefficlients[1];
            c += coefficlients[2];

            if (a <= EPSILON) {
                if (c <= EPSILON)
                    intervals.add(new Interval(from, to));

                continue;
            }

            var discriminant = b * b - 4.0 * a * c;

            if (discriminant < 0.0)
                continue;

            var sqrt = Math.sqrt(discriminant);

            var root1 = (-b - sqrt) / (2.0 * a);
            var root2 = (-b + sqrt) / (2.0 * a);

            var intervalStart = Math.max(from, root1);
            var intervalEnd = Math.min(to, root2);

            if (intervalStart < intervalEnd + EPSILON)
                intervals.add(
                    new Interval(intervalStart, intervalEnd)
                );
        }

        return intervals;
    }

    private static void addAxisCrossing(ArrayList<Double> cuts, double origin, double movement, double min, double max) {
        if (Math.abs(movement) <= EPSILON)
            return;

        var tMin = (min - origin) / movement;
        var tMax = (max - origin) / movement;

        if (tMin > EPSILON && tMin < 1.0 - EPSILON)
            cuts.add(tMin);

        if (tMax > EPSILON && tMax < 1.0 - EPSILON)
            cuts.add(tMax);
    }

    private static double[] getAxisCoefficients(double origin, double movement, double t, double min, double max) {
        var position = origin + movement * t;

        if (position < min) {
            var constant = min - origin;

            return new double[] { 
                movement * movement,
                -2 * movement * constant,
                constant * constant
            };
        }

        if (position > max) {
            var constant = origin - max;

            return new double[] {
                movement * movement,
                2 * movement * constant,
                constant * constant
            };
        }

        return new double[] {0, 0, 0};
    }

    private static double findConnectedBoundary(ArrayList<Interval> intervals) {
        intervals.sort(Comparator.comparingDouble(Interval::start));

        var mergedStart = intervals.get(0).start;
        var mergedEnd = intervals.get(0).end;

        var endpointBoundary = -1.0;

        for (int i = 1; i < intervals.size(); i++) {
            var next = intervals.get(i);

            if (next.start <= mergedEnd + EPSILON) {
                mergedEnd = Math.max(mergedEnd, next.end);
            } else {
                if (mergedEnd >= 1.0 - EPSILON)
                    endpointBoundary = mergedStart;

                mergedStart = next.start;
                mergedEnd = next.end;
            }
        }

        if (mergedEnd >= 1.0 - EPSILON)
            endpointBoundary = mergedStart;

        return endpointBoundary;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(value, max));
    }

    private record Interval(double start, double end) {}
}
