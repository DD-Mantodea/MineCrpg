package com.mantodea.minecrpg.camera;

import java.util.ArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class CameraCollisionResolver {
    private static final double COLLISION_RADIUS = 0.15;
    
    private static final double START_IGNORE_DISTANCE = 0.5;

    private static final double COLLISION_MARGIN = 0.05;

    private static final double EPSILON = 1.0E-6;

    private static final int MAX_ITERATIONS = 32;

    private CameraCollisionResolver() {}

    public static double resolveDistance(BlockGetter level, Entity entity, Vec3 focusPosition, Vec3 desiredPosition, double desiredDistance) {
        if (!(level instanceof CollisionGetter collisionGetter))
            return desiredDistance;

        if (desiredDistance <= START_IGNORE_DISTANCE)
            return desiredDistance;

        var direction = desiredPosition.subtract(focusPosition).normalize();

        var start = focusPosition.add(direction.scale(START_IGNORE_DISTANCE));

        var end = desiredPosition;

        var searchBounds = new AABB(
            Math.min(start.x, end.x),
            Math.min(start.y, end.y),
            Math.min(start.z, end.z),
            Math.max(start.x, end.x),
            Math.max(start.y, end.y),
            Math.max(start.z, end.z)
        ).inflate(COLLISION_RADIUS);

        var obstacles = new ArrayList<AABB>();

        for (var shape : collisionGetter.getBlockCollisions(entity, searchBounds))
            obstacles.addAll(shape.toAabbs());

        if (obstacles.isEmpty())
            return desiredDistance;

        var nearestHit = Double.POSITIVE_INFINITY;

        for (var obstacle : obstacles) {
            var hit = sweepSphereAgainstAABB(start, end, COLLISION_RADIUS, obstacle);

            nearestHit = Math.min(nearestHit, hit);

            if (nearestHit <= 0)
                break;
        }

        if (nearestHit == Double.POSITIVE_INFINITY)
            return desiredDistance;

        var sweepLength = start.distanceTo(end);

        var hitDistance = START_IGNORE_DISTANCE + nearestHit * sweepLength;

        return Math.max(0, 
            Math.min(desiredDistance, hitDistance - COLLISION_MARGIN)
        );
    }

    private static double sweepSphereAgainstAABB(Vec3 start, Vec3 end, double radius, AABB box) {
        var movement = end.subtract(start);

        var movementLength = movement.length();

        if (movementLength < EPSILON)
            return Double.POSITIVE_INFINITY;

        var t = 0.0;

        var radiusSquared = radius * radius;

        for (var i = 0; i < MAX_ITERATIONS; i++) {
            var position = start.add(movement.scale(t));

            var closestX = clamp(position.x, box.minX, box.maxX);
            var closestY = clamp(position.y, box.minY, box.maxY);
            var closestZ = clamp(position.z, box.minZ, box.maxZ);

            var dx = position.x - closestX;
            var dy = position.y - closestY;
            var dz = position.z - closestZ;

            var distanceSquared = dx * dx + dy * dy + dz * dz;

            if (distanceSquared <= radiusSquared + EPSILON)
                return t;
            
            var distance = Math.sqrt(distanceSquared);

            var advance = (distance - radius) / movementLength;

            if (advance <= EPSILON)
                return t;

            t += advance;

            if (t > 1.0)
                return Double.POSITIVE_INFINITY;
        }

        return t <= 1.0
            ? t
            : Double.POSITIVE_INFINITY;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
