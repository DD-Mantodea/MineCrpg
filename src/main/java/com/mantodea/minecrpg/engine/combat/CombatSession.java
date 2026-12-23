package com.mantodea.minecrpg.engine.combat;

import java.util.List;
import java.util.Map;

import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnSession;

public class CombatSession<T extends TurnParticipantState> extends TurnSession<T> {
    public CombatSession(String id, List<T> order, Map<String, T> participants) {
        super(id, order, participants, true);
    }

    protected CombatSession(String id, List<T> order, Map<String, T> participants, boolean orderedParticipants) {
        super(id, order, participants, orderedParticipants);
    }
}
