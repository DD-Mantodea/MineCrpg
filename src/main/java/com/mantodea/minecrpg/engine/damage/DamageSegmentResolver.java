package com.mantodea.minecrpg.engine.damage;

import java.util.List;

@FunctionalInterface
public interface DamageSegmentResolver {
    int resolve(List<DamageSegment> segments, DamageSegment segment);
}
