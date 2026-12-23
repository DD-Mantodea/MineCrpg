package com.mantodea.minecrpg.engine.ai.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CombatAiTypesTest {
    @Test
    void classifiesActionKinds() {
        assertEquals(
            CombatAiTypes.CombatAiActionType.FALLBACK,
            CombatAiTypes.CombatAiActionType.classify("fallback_spell")
        );
        assertEquals(
            CombatAiTypes.CombatAiActionType.SEEK,
            CombatAiTypes.CombatAiActionType.classify("seek_enemy")
        );
        assertEquals(
            CombatAiTypes.CombatAiActionType.USE_ITEM,
            CombatAiTypes.CombatAiActionType.classify("use_item")
        );
        assertEquals(
            CombatAiTypes.CombatAiActionType.SPELL,
            CombatAiTypes.CombatAiActionType.classify("normal_attack")
        );
    }

    @Test
    void parsesEvaluationTypeNames() {
        assertEquals(
            CombatAiTypes.CombatAiEvaluationType.ZONE,
            CombatAiTypes.CombatAiEvaluationType.fromName("zone")
        );
        assertEquals(
            CombatAiTypes.CombatAiEvaluationType.TARGET,
            CombatAiTypes.CombatAiEvaluationType.fromName("unknown")
        );
    }
}
