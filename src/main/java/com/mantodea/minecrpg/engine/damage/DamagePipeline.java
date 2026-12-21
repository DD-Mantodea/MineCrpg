package com.mantodea.minecrpg.engine.damage;

import java.util.List;
import java.util.Objects;

public final class DamagePipeline {
    private DamagePipeline() {}

    public static int resolve(List<DamageSegment> segments, DamageSegmentResolver resolver) {
        if (segments == null || segments.isEmpty())
            throw new IllegalArgumentException("segments cannot be empty");

        Objects.requireNonNull(resolver, "resolver cannot be null");

        var total = 0;

        for (var segment : segments)
            total += resolver.resolve(segments, segment);

        return total;
    }
}
