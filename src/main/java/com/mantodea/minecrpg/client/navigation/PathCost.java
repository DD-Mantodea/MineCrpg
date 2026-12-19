package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.Path3D;

/**
 * Path length and turn-based movement cost helpers.
 */
public final class PathCost {
    private PathCost() {}

    public static double length(Path3D path) {
        return path == null ? 0.0 : path.length();
    }

    public static double length(ArrayList<NavPoint> points) {
        if (points == null || points.size() < 2)
            return 0.0;

        var total = 0.0;

        for (var index = 0; index < points.size() - 1; index++) {
            var a = points.get(index);
            var b = points.get(index + 1);
            var dx = (b.x() - a.x()) / 16.0;
            var dy = (b.y() - a.y()) / 16.0;
            var dz = (b.z() - a.z()) / 16.0;
            total += Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        return total;
    }

    public static double movementCost(Path3D path) {
        return path == null ? 0.0 : Math.max(0.0, path.actionPoints());
    }

    /**
     * Cuts a path at the movement budget. The returned path ends exactly at
     * the last reachable point, so clicking beyond the budget walks as far as
     * the remaining movement allows.
     */
    public static Path3D trimToBudget(Path3D path, double budget) {
        if (path == null || path.points().isEmpty() || budget <= 0.0)
            return null;

        if (path.actionPoints() <= budget + 1.0E-6)
            return path;

        var costPerBlock = path.length() > 1.0E-9 ? path.actionPoints() / path.length() : 1.0;
        var maxLength = budget / costPerBlock;
        var result = new ArrayList<NavPoint>();
        result.add(path.points().get(0));

        var total = 0.0;

        for (var index = 0; index < path.points().size() - 1; index++) {
            var a = path.points().get(index);
            var b = path.points().get(index + 1);
            var dx = (b.x() - a.x()) / 16.0;
            var dy = (b.y() - a.y()) / 16.0;
            var dz = (b.z() - a.z()) / 16.0;
            var segment = Math.sqrt(dx * dx + dy * dy + dz * dz);

            if (segment <= 1.0E-9)
                continue;

            if (total + segment <= maxLength + 1.0E-6) {
                result.add(b);
                total += segment;
                continue;
            }

            var fraction = Math.max(0.0, Math.min(1.0, (maxLength - total) / segment));
            result.add(new NavPoint(
                a.x() + (b.x() - a.x()) * fraction,
                a.y() + (b.y() - a.y()) * fraction,
                a.z() + (b.z() - a.z()) * fraction
            ));
            total += segment * fraction;
            break;
        }

        if (result.size() < 2)
            return null;

        return new Path3D(result, total, total * costPerBlock, new ArrayList<>(), path.flying());
    }
}
