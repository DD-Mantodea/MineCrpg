package com.mantodea.xteamy.ruleset.rules.action;

import java.util.ArrayList;
import java.util.HashMap;

import com.mantodea.minecrpg.engine.damage.DamagePipeline;
import com.mantodea.minecrpg.engine.damage.DamageSegment;

public final class DamageResolver {
    private DamageResolver() {}

    public static int resolve(
        ArrayList<DamageSegment> segments,
        HashMap<String, Double> typeMultipliers
    ) {
        if (typeMultipliers == null)
            throw new IllegalArgumentException("typeMultipliers cannot be null");

        return DamagePipeline.resolve(segments, (all, segment) -> {
            var multiplier = typeMultipliers.getOrDefault(segment.damageType(), 1.0);

            if (!Double.isFinite(multiplier) || multiplier < 0)
                throw new IllegalArgumentException("invalid damage multiplier");

            if (multiplier == 0)
                return 0;

            var value = (int) Math.round(segment.amount() * multiplier);

            return Math.max(1, value);
        });
    }
}
