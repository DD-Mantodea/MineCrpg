package com.mantodea.minecrpg.engine.runtime;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EffectLedgerTest {
    @Test
    void aggregatesAdditiveAndMultiplicativeEffectsIndependently() {
        var ledger = new EffectLedger();

        ledger.add("status_a", "check.body", 2);

        ledger.add("status_b", "check.body", 1);

        ledger.addMultiplier("status_c", "damage.fire", 0.5);

        ledger.addMultiplier("status_c", "damage.fire", 2);

        assertEquals(3.0, ledger.additiveTotal("check.body"));

        assertEquals(1.0, ledger.multiplier("damage.fire"));
    }

    @Test
    void removesAllEffectsFromOneSource() {
        var ledger = new EffectLedger();

        ledger.add("status_a", "ac", 1);

        ledger.addMultiplier("status_a", "damage.fire", 0.5);

        ledger.add("status_b", "ac", 2);

        ledger.removeSource("status_a");

        assertEquals(2.0, ledger.additiveTotal("ac"));

        assertEquals(1.0, ledger.multiplier("damage.fire"));

        assertEquals(1, ledger.size());
    }

    @Test
    void missingChannelsUseNeutralValues() {
        var ledger = new EffectLedger();

        assertEquals(0.0, ledger.additiveTotal("missing"));

        assertEquals(1.0, ledger.multiplier("missing"));
    }
}
