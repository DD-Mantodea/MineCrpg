package com.mantodea.minecrpg.engine.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.event.RuleEvents;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;

class CombatSessionEventTest {
    @Test
    void postsCombatStartAndEndEvents() {
        var participant = new TurnParticipantState("actor", 6.0, 1, 0);
        var session = new CombatSession<>(
            "combat_test",
            List.of(participant),
            Map.of("actor", participant)
        );
        var events = new ArrayList<String>();

        session.events().addListener(RuleEvents.CombatStarted.class, event -> events.add("started"));
        session.events().addListener(RuleEvents.CombatEnded.class, event -> events.add("ended"));

        session.start();
        session.finish();

        assertEquals(List.of("started", "ended"), events);
    }
}
