package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

import net.minecraft.world.phys.Vec3;

public final class AttackPathResolver {
    private AttackPathResolver() {}

    public static AttackPathResult resolveMelee(
        Vec3 attacker,
        Vec3 target,
        double range,
        ArrayList<CombatBox> obstacles
    ) {
        if (range < 0)
            throw new IllegalArgumentException("range cannot be negative");

        var distance = attacker.distanceTo(target);

        if (distance > range)
            return new AttackPathResult(false, distance, "out_of_range");

        if (blocked(attacker, target, obstacles))
            return new AttackPathResult(false, distance, "blocked");

        return new AttackPathResult(true, distance, "ok");
    }

    public static AttackPathResult resolveRanged(
        Vec3 attacker,
        Vec3 target,
        ArrayList<CombatBox> obstacles
    ) {
        var distance = attacker.distanceTo(target);

        if (blocked(attacker, target, obstacles))
            return new AttackPathResult(false, distance, "blocked");

        return new AttackPathResult(true, distance, "ok");
    }

    private static boolean blocked(Vec3 start, Vec3 end, ArrayList<CombatBox> obstacles) {
        if (obstacles == null)
            throw new IllegalArgumentException("obstacles cannot be null");

        for (var obstacle : obstacles) {
            if (obstacle == null)
                throw new IllegalArgumentException("obstacle cannot be null");

            if (intersects(start, end, obstacle))
                return true;
        }

        return false;
    }

    private static boolean intersects(Vec3 start, Vec3 end, CombatBox box) {
        var minT = 0.0;

        var maxT = 1.0;

        var axes = new double[][] {
            {start.x(), end.x(), box.minX(), box.maxX()},
            {start.y(), end.y(), box.minY(), box.maxY()},
            {start.z(), end.z(), box.minZ(), box.maxZ()}
        };

        for (var axis : axes) {
            var origin = axis[0];

            var direction = axis[1] - origin;

            var min = axis[2];

            var max = axis[3];

            if (Math.abs(direction) < 1.0e-9) {
                if (origin < min || origin > max)
                    return false;

                continue;
            }

            var t1 = (min - origin) / direction;

            var t2 = (max - origin) / direction;

            if (t1 > t2) {
                var swap = t1;

                t1 = t2;

                t2 = swap;
            }

            minT = Math.max(minT, t1);

            maxT = Math.min(maxT, t2);

            if (minT > maxT)
                return false;
        }

        return true;
    }
}
