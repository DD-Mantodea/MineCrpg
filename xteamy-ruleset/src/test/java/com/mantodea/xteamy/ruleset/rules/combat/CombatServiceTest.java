package com.mantodea.xteamy.ruleset.rules.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSide;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;

class CombatServiceTest {
    @Test
    void supportsIndependentSessionsAndParticipantExclusivity() {
        var service = new CombatService();

        var a = combatant("a");

        var b = combatant("b");

        var c = combatant("c");

        var first = service.start(request("north", a, enemy("north-enemy")));

        var second = service.start(request("south", b, enemy("south-enemy")));

        assertEquals(2, service.activeSessionCount());

        assertTrue(service.addParticipant(first.id(), c));

        assertFalse(service.addParticipant(second.id(), c));

        assertEquals(1, first.pendingJoinCount());

        assertTrue(service.finish("north"));

        assertEquals(1, service.activeSessionCount());

        assertTrue(service.session("north").isEmpty());

        assertTrue(service.session("south").isPresent());
    }

    @Test
    void acceptsUnifiedTriggerSources() {
        var service = new CombatService();

        var request = new CombatStartRequest(
            "scripted",
            CombatTriggerSource.SCRIPT,
            new ArrayList<>(List.of(combatant("x"), enemy("scripted-enemy")))
        );

        var session = service.start(request);

        assertEquals("scripted", session.id());

        assertTrue(session.isActive());
    }

    private CombatStartRequest request(String id, CombatantState participant, CombatantState enemy) {
        return new CombatStartRequest(
            id,
            CombatTriggerSource.NPC_ALERT,
            new ArrayList<>(List.of(participant, enemy))
        );
    }

    private CombatantState combatant(String id) {
        return new CombatantState(id, CombatSide.PARTY, 10, 10, 10, 1, 1);
    }

    private CombatantState enemy(String id) {
        return new CombatantState(id, CombatSide.ENEMY, 8, 10, 10, 1, 1);
    }
}
