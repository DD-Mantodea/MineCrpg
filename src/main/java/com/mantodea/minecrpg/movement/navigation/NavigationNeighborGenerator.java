package com.mantodea.minecrpg.movement.navigation;

import java.util.ArrayList;

import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NavigationNeighborGenerator {
    private static final double CLEARANCE = 1.0E-4;

    public ArrayList<Vec3> generateCandidatePositions(CollisionGetter level, NavigationNode current, Vec3 target, NavigationSettings settings, double searchRadius) {
        if (level == null || current == null || target == null)
            throw new IllegalArgumentException("Navigation input cannot be null");

        if (!Double.isFinite(searchRadius) || searchRadius <= 0)
            throw new IllegalArgumentException("Search radius must be finite and positive");

        var candidates = new ArrayList<Vec3>();

        var position = current.position();

        var bounds = new AABB(
            position.x - searchRadius,
            position.y - settings.maxDrop(),
            position.z - searchRadius,
            position.x + searchRadius,
            position.y + settings.maxRise() + settings.height(),
            position.z + searchRadius
        );

        addUnique(candidates, new Vec3(target.x, position.y, target.z));

        for (var shape : level.getBlockCollisions(null, bounds))
            for (var box : shape.toAabbs())
                addObstacleCorners(candidates, box, position.y, settings.halfWidth(), settings.halfDepth(), position, searchRadius);
    
        return candidates;
    }

    private void addObstacleCorners(ArrayList<Vec3> candidates, AABB box, double y, double halfWidth, double halfDepth, Vec3 origin, double searchRadius) {
        var minX = box.minX - halfWidth - CLEARANCE;
        var maxX = box.maxX + halfWidth + CLEARANCE;
        var minZ = box.minZ - halfDepth - CLEARANCE;
        var maxZ = box.maxZ + halfDepth + CLEARANCE;

        addIfInRange(candidates, new Vec3(minX, y, minZ), origin, searchRadius);
        addIfInRange(candidates, new Vec3(minX, y, maxZ), origin, searchRadius);
        addIfInRange(candidates, new Vec3(maxX, y, minZ), origin, searchRadius);
        addIfInRange(candidates, new Vec3(maxX, y, maxZ), origin, searchRadius);
    }

    private void addIfInRange(ArrayList<Vec3> candidates, Vec3 candidate, Vec3 origin, double searchRadius) {
        var dx = candidate.x - origin.x;
        var dz = candidate.z - origin.z;

        if (dx * dx + dz * dz > searchRadius * searchRadius)
            return;

        addUnique(candidates, candidate);
    }

    private void addUnique(ArrayList<Vec3> candidates, Vec3 candidate) {
        for (var existing : candidates)
            if (existing.distanceToSqr(candidate) < 1.0E-8)
                return;

        candidates.add(candidate);
    }
}
