package com.mantodea.minecrpg.movement.navigation;

import java.util.ArrayList;
import com.mantodea.minecrpg.movement.GroundDetector;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NavigationNeighborGenerator {
    private static final double CLEARANCE = 1.0E-4;

    private final GroundDetector groundDetector;

    public NavigationNeighborGenerator(GroundDetector groundDetector) {
        if (groundDetector == null)
            throw new IllegalArgumentException("Ground detector cannot be null");

        this.groundDetector = groundDetector;
    }

    public NavigationNeighborGenerator() {
        this(new GroundDetector());
    }

    public ArrayList<Vec3> generateCandidatePositions(CollisionGetter level, NavigationNode current, Vec3 target, NavigationSettings settings, double searchRadius) {
        if (level == null || current == null || target == null || settings == null)
            throw new IllegalArgumentException("Navigation input cannot be null");

        if (!Double.isFinite(searchRadius) || searchRadius <= 0)
            throw new IllegalArgumentException("Search radius must be finite and positive");

        if (!Double.isFinite(target.x)
            || !Double.isFinite(target.y)
            || !Double.isFinite(target.z)
        )
            throw new IllegalArgumentException("Target position must be finite");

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

        addIfInRange(candidates, new Vec3(target.x, position.y, target.z), position, searchRadius);

        for (var shape : level.getBlockCollisions(null, bounds))
            for (var box : shape.toAabbs()) {
                if (box.maxY <= position.y + CLEARANCE)
                    continue;

                addObstacleCorners(candidates, box, position.y, settings.halfWidth(), settings.halfDepth(), position, searchRadius);
            
                var topCenter = new Vec3((box.minX + box.maxX) * 0.5, position.y, (box.minZ + box.maxZ) * 0.5);

                addIfInRange(candidates, topCenter, position, searchRadius);
            }
    
        return candidates;
    }

    public ArrayList<NavigationEdge> generateNeighbors(CollisionGetter level, NavigationNode current, Vec3 target, NavigationSettings settings, double searchRadius) {
        if (level == null || current == null || target == null || settings == null)
            throw new IllegalArgumentException("Navigation input cannot be null");

        if (!Double.isFinite(target.x)
            || !Double.isFinite(target.y)
            || !Double.isFinite(target.z)
        )
            throw new IllegalArgumentException("Target position must be finite");

        var candidates = generateCandidatePositions(level, current, target, settings, searchRadius);

        var neighbors = new ArrayList<NavigationEdge>();

        for (var candidate : candidates) {
            var supports = groundDetector.findSupports(level, candidate, settings.halfWidth(), settings.halfDepth(), settings.maxRise(), settings.maxDrop());
        
            for (var support : supports) {
                if (support.supportRatio() + 1.0E-7 < settings.minSupportRatio())
                    continue;

                var position = new Vec3(candidate.x, support.height(), candidate.z);

                if (position.distanceToSqr(current.position()) < 1.0E-8)
                    continue;

                if (!groundDetector.canOccupy(level, position, settings.halfWidth(), settings.height(), settings.halfDepth()))
                    continue;

                if (!hasClearMovement(level, current.position(), position, settings))
                    continue;

                var dY = position.y - current.y();

                var movementType = Math.abs(dY) <= 1.0E-7
                    ? NavigationMovementType.WALK
                    : dY > 0 
                        ? NavigationMovementType.RISE 
                        : NavigationMovementType.DROP;
                
                var cost = current.position().distanceTo(position);

                if (movementType == NavigationMovementType.RISE)
                    cost += settings.riseCost();
                else if (movementType == NavigationMovementType.DROP)
                    cost += settings.dropCost();

                var node = new NavigationNode(position);

                var duplicate = false;

                for (var neighbor : neighbors) {
                    if (neighbor.to().equals(node)) {
                        duplicate = true;

                        break;
                    }
                }

                if (!duplicate)
                    neighbors.add(
                        new NavigationEdge(current, node, movementType, cost)
                    );
            }
        }

        return neighbors;
    }

    private boolean hasClearMovement(CollisionGetter level, Vec3 start, Vec3 end, NavigationSettings settings) {
        var dY = end.y - start.y;

        if (Math.abs(dY) < 1.0E-7)
            return hasClearSegment(level, start, end, settings);

        if (dY > 0) {
            var raisedStart = new Vec3(start.x, end.y, start.z);

            return hasClearSegment(level, raisedStart, end, settings)
                && hasClearSegment(level, start, raisedStart, settings);
        }

        var loweredEnd = new Vec3(end.x, start.y, end.z);

        return hasClearSegment(level, start, loweredEnd, settings)
            && hasClearSegment(level, loweredEnd, end, settings);
    }

    private boolean hasClearSegment(CollisionGetter level, Vec3 start, Vec3 end, NavigationSettings settings) {
    var bounds = new AABB(
        Math.min(start.x, end.x) - settings.halfWidth(),
        Math.min(start.y, end.y),
        Math.min(start.z, end.z) - settings.halfDepth(),
        Math.max(start.x, end.x) + settings.halfWidth(),
        Math.max(start.y, end.y) + settings.height(),
        Math.max(start.z, end.z) + settings.halfDepth()
    );

    var minFootY = Math.min(start.y, end.y);

    for (var shape : level.getBlockCollisions(null, bounds))
        for (var box : shape.toAabbs()) {
            if (box.maxY <= minFootY + 1.0E-7)
                continue;

            var expanded = new AABB(
                box.minX - settings.halfWidth(),
                box.minY - settings.height(),
                box.minZ - settings.halfDepth(),
                box.maxX + settings.halfWidth(),
                box.maxY,
                box.maxZ + settings.halfDepth()
            );

            if (segmentIntersectsAABB(start, end, expanded))
                return false;
        }

    return true;
}

    private boolean segmentIntersectsAABB(Vec3 start, Vec3 end, AABB box) {
        var starts = new double[] {
            start.x,
            start.y,
            start.z
        };

        var deltas = new double[] {
            end.x - start.x,
            end.y - start.y,
            end.z - start.z
        };

        var mins = new double[] {
            box.minX,
            box.minY,
            box.minZ
        };

        var maxs = new double[] {
            box.maxX,
            box.maxY,
            box.maxZ
        };

        var minT = 0.0;
        var maxT = 1.0;

        for (var i = 0; i < 3; i++) {
            if (Math.abs(deltas[i]) < 1.0E-10) {
                if (starts[i] <= mins[i] || starts[i] >= maxs[i])
                    return false;

                continue;
            }

            var t1 = (mins[i] - starts[i]) / deltas[i];
            var t2 = (maxs[i] - starts[i]) / deltas[i];

            if (t1 > t2) {
                var temp = t1;

                t1 = t2;

                t2 = temp;
            }

            minT = Math.max(minT, t1);
            maxT = Math.min(maxT, t2);

            if (minT >= maxT)
                return false;
        }

        return maxT > 0.0 && minT < 1.0 && minT < maxT;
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
