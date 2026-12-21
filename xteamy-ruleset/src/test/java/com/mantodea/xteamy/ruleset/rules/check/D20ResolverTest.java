package com.mantodea.xteamy.ruleset.rules.check;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.List;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

class D20ResolverTest {
    private final D20Resolver resolver = new D20Resolver(5, 4);

    @Test
    void resolvesFourOutcomeBands() {
        assertEquals(D20Resolver.Outcome.SUCCESS, resolver.resolveCheck(fixed(15), 0, 15).outcome());

        assertEquals(D20Resolver.Outcome.SUCCESS_WITH_COST, resolver.resolveCheck(fixed(11), 0, 15).outcome());

        assertEquals(D20Resolver.Outcome.FAILURE, resolver.resolveCheck(fixed(10), 0, 15).outcome());

        assertEquals(D20Resolver.Outcome.STRONG_SUCCESS, resolver.resolveCheck(fixed(20), -100, 99).outcome());
    }

    @Test
    void naturalOneAlwaysFails() {
        var result = resolver.resolveCheck(fixed(1), 100, 0);

        assertTrue(result.naturalFailure());

        assertEquals(D20Resolver.Outcome.FAILURE, result.outcome());
    }

    @Test
    void naturalTwentyAlwaysHits() {
        assertTrue(resolver.resolveAttack(fixed(20), -100, 99).hit());

        assertFalse(resolver.resolveAttack(fixed(1), 100, 0).hit());
    }

    @Test
    void contestUsesTiePolicyAndNaturalOverrides() {
        assertEquals(1, resolver.resolveContest(fixed(10, 10), 0, 0, true));

        assertEquals(-1, resolver.resolveContest(fixed(10, 10), 0, 0, false));

        assertEquals(1, resolver.resolveContest(fixed(20, 1), 0, 0, false));

        assertEquals(1, resolver.resolveContest(fixed(20, 20), 5, -5, true));

        assertEquals(-1, resolver.resolveContest(fixed(1, 1), 0, 0, false));
    }

    private RandomGenerator fixed(Integer... rolls) {
        var queue = new ArrayDeque<>(List.of(rolls));

        return new RandomGenerator() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public int nextInt(int bound) {
                return queue.remove() - 1;
            }
        };
    }
}
