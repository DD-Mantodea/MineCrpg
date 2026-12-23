package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class CombatAiDataTest {
    @Test
    void startsAtInitAndTracksActionsAndStage() {
        var data = new CombatAiData(UUID.randomUUID());

        assertEquals(CombatAiTypes.CombatAiStage.INIT, data.stage());
        assertNull(data.plan());

        data.setStage(CombatAiTypes.CombatAiStage.EVALUATE_ACTIONS);

        assertEquals(CombatAiTypes.CombatAiStage.EVALUATE_ACTIONS, data.stage());
    }

    @Test
    void nullStageFallsBackToInit() {
        var data = new CombatAiData(UUID.randomUUID());

        data.setStage(null);

        assertEquals(CombatAiTypes.CombatAiStage.INIT, data.stage());
    }
}
