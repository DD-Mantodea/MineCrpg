package com.mantodea.xteamy.ruleset.rules.action;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.jupiter.api.Test;
import com.mantodea.xteamy.ruleset.rules.action.DamageSegment;

class DamageResolverTest {
    @Test
    void resolvesSegmentsIndependently() {
        var segments = new ArrayList<DamageSegment>();

        segments.add(new DamageSegment(10, "fire"));

        segments.add(new DamageSegment(10, "water"));

        var multipliers = new HashMap<String, Double>();

        multipliers.put("fire", 0.5);

        multipliers.put("water", 1.5);

        assertEquals(20, DamageResolver.resolve(segments, multipliers));
    }

    @Test
    void immunityDealsZeroAndNonImmuneSegmentsHaveMinimumOne() {
        var segments = new ArrayList<DamageSegment>();

        segments.add(new DamageSegment(10, "fire"));

        segments.add(new DamageSegment(1, "bludgeoning"));

        var multipliers = new HashMap<String, Double>();

        multipliers.put("fire", 0.0);

        multipliers.put("bludgeoning", 0.1);

        assertEquals(1, DamageResolver.resolve(segments, multipliers));
    }

    @Test
    void roundsFinalSegmentDamage() {
        var segments = new ArrayList<DamageSegment>();

        segments.add(new DamageSegment(10, "fire"));

        var multipliers = new HashMap<String, Double>();

        multipliers.put("fire", 0.33);

        assertEquals(3, DamageResolver.resolve(segments, multipliers));
    }
}
