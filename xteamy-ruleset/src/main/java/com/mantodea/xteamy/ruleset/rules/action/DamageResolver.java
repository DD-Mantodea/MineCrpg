package com.mantodea.xteamy.ruleset.rules.action;


import java.util.ArrayList;
import java.util.HashMap;

public final class DamageResolver {
    private DamageResolver() {}

    public static int resolve(
        ArrayList<DamageSegment> segments,
        HashMap<String, Double> typeMultipliers
    ) {
        if (segments == null || segments.isEmpty())
            throw new IllegalArgumentException("segments cannot be empty");

        if (typeMultipliers == null)
            throw new IllegalArgumentException("typeMultipliers cannot be null");

        var total = 0;

        for (var segment : segments) {
            var multiplier = typeMultipliers.getOrDefault(segment.damageType(), 1.0);

            if (!Double.isFinite(multiplier) || multiplier < 0)
                throw new IllegalArgumentException("invalid damage multiplier");

            if (multiplier == 0)
                continue;

            var value = (int) Math.round(segment.amount() * multiplier);

            total += Math.max(1, value);
        }

        return total;
    }
}
