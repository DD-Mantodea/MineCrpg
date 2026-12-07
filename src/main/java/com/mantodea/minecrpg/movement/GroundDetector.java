package com.mantodea.minecrpg.movement;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.TreeMap;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GroundDetector {
    private static final double EPSILON = 1.0E-7;

    public GroundDetector() {}

    public ArrayList<SupportResult> findSupports(CollisionGetter level, Vec3 footPos, double halfWidth, double halfDepth, double maxRise, double maxDrop) {
        if (level == null || footPos == null)
            throw new IllegalArgumentException("Level and foot position cannot be null");

        if (halfWidth <= 0 || halfDepth <= 0 || maxRise < 0 || maxDrop < 0
            || !Double.isFinite(halfWidth)
            || !Double.isFinite(halfDepth)
            || !Double.isFinite(maxRise)
            || !Double.isFinite(maxDrop)
            || !Double.isFinite(footPos.x)
            || !Double.isFinite(footPos.y)
            || !Double.isFinite(footPos.z)
        )
            throw new IllegalArgumentException("Invalid support query dimensions");

        var minX = footPos.x - halfWidth;
        var maxX = footPos.x + halfWidth;

        var minY = footPos.y - maxDrop;
        var maxY = footPos.y + maxRise;

        var minZ = footPos.z - halfDepth;
        var maxZ = footPos.z + halfDepth;

        var searchBounds = new AABB(
            minX, minY - EPSILON, minZ,
            maxX, maxY + EPSILON, maxZ
        );

        var supportLayers = new TreeMap<Double, ArrayList<Footprint>>(
            Comparator.reverseOrder()
        );

        for (var shape : level.getBlockCollisions(null, searchBounds)) {
            for (var box : shape.toAabbs()) {
                var height = box.maxY;

                if (height > maxY + EPSILON || height < minY - EPSILON)
                    continue;

                var overlapMinX = Math.max(minX, box.minX);
                var overlapMaxX = Math.min(maxX, box.maxX);
                var overlapMinZ = Math.max(minZ, box.minZ);
                var overlapMaxZ = Math.min(maxZ, box.maxZ);

                var width = overlapMaxX - overlapMinX;
                var depth = overlapMaxZ - overlapMinZ;

                if (width <= EPSILON || depth <= EPSILON)
                    continue;

                var footprint = new Footprint(overlapMinX, overlapMaxX, overlapMinZ, overlapMaxZ);

                supportLayers.computeIfAbsent(height, k -> new ArrayList<>()).add(footprint);
            }
        }

        var footArea = halfWidth * 2 * halfDepth * 2;

        var results = new ArrayList<SupportResult>();

        for (var entry : supportLayers.entrySet()) {
            var supportedArea = calculateUnionArea(entry.getValue());

            if (supportedArea <= EPSILON)
                continue;

            var supportRatio = Math.min(1.0, supportedArea / footArea);

            results.add(new SupportResult(entry.getKey(), supportedArea, supportRatio));
        }

        return new ArrayList<>(results);
    }

    public SupportResult findSupport(CollisionGetter level, Vec3 footPos, double halfWidth, double halfDepth, double maxRise, double maxDrop) {
        var results = findSupports(level, footPos, halfWidth, halfDepth, maxRise, maxDrop);
        
        return results.isEmpty() ? null : results.get(0);
    }

    public SupportResult findSupport(CollisionGetter level, Vec3 footPos, double halfWidth, double halfDepth, double maxDrop) {
        return findSupport(level, footPos, halfWidth, halfDepth, 0.0, maxDrop);
    }

    public boolean canOccupy(CollisionGetter level, Vec3 footPos, double halfWidth, double height, double halfDepth) {
        if (level == null || footPos == null)
            throw new IllegalArgumentException("Level and foot position cannot be null");

        if (!Double.isFinite(halfWidth) || halfWidth <= 0.0
            || !Double.isFinite(height) || height <= 0.0
            || !Double.isFinite(halfDepth) || halfDepth <= 0.0
            || !Double.isFinite(footPos.x)
            || !Double.isFinite(footPos.y)
            || !Double.isFinite(footPos.z)
        )
            throw new IllegalArgumentException("Invalid occupancy parameters");

        var bounds = new AABB(
            footPos.x - halfWidth,
            footPos.y + EPSILON,
            footPos.z - halfDepth,
            footPos.x + halfWidth,
            footPos.y + height,
            footPos.z + halfDepth
        );

        return !level.getBlockCollisions(null, bounds).iterator().hasNext();
    }

    private double calculateUnionArea(ArrayList<Footprint> footprints) {
        var xCoords = new ArrayList<Double>();

        for (var footprint : footprints) {
            xCoords.add(footprint.minX());
            xCoords.add(footprint.maxX());
        }

        xCoords.sort(Double::compare);

        var area = 0.0;

        for (var i = 0; i < xCoords.size() - 1; i++) {
            var left = xCoords.get(i);
            var right = xCoords.get(i + 1);
            var width = right - left;

            if (width <= EPSILON)
                continue;

            var intervals = new ArrayList<Interval>();

            for (var footprint : footprints)
                if (footprint.minX() < right - EPSILON && footprint.maxX() > left + EPSILON)
                    intervals.add(
                        new Interval(footprint.minZ(), footprint.maxZ())
                    );

            intervals.sort(Comparator.comparingDouble(Interval::min));

            if (intervals.isEmpty())
                continue;

            var coveredDepth = 0.0;
            var currentMin = intervals.getFirst().min();
            var currentMax = intervals.getFirst().max();

            for (var j = 1; j < intervals.size(); j++) {
                var interval = intervals.get(j);

                if (interval.min() <= currentMax + EPSILON)
                    currentMax = Math.max(currentMax, interval.max());
                else {
                    coveredDepth += currentMax - currentMin;
                    
                    currentMin = interval.min();
                    
                    currentMax = interval.max();
                }
            }

            coveredDepth += currentMax - currentMin;
            
            area += width * coveredDepth;
        }

        return area;
    }

    private record Footprint(double minX, double maxX, double minZ, double maxZ) {}

    private record Interval(double min, double max) {}

    public record SupportResult(double height, double supportedArea, double supportRatio) {}
}
