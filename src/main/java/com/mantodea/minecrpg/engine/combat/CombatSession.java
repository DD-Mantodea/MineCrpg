package com.mantodea.minecrpg.engine.combat;

import java.util.List;
import java.util.Map;

import com.mantodea.minecrpg.engine.event.RuleEvents;
import com.mantodea.minecrpg.engine.script.RuleScriptBridge;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnSession;

public class CombatSession<T extends TurnParticipantState> extends TurnSession<T> {
    public CombatSession(String id, List<T> order, Map<String, T> participants) {
        super(id, order, participants, true);
        RuleScriptBridge.install(events());
    }

    protected CombatSession(String id, List<T> order, Map<String, T> participants, boolean orderedParticipants) {
        super(id, order, participants, orderedParticipants);
        RuleScriptBridge.install(events());
    }

    @Override
    public void start() {
        if (!isActive() && !isFinished())
            events().post(new RuleEvents.CombatStarted(id(), participantIds()));

        try {
            super.start();
        } catch (RuntimeException exception) {
            if (!isFinished())
                events().post(new RuleEvents.CombatEnded(id(), participantIds()));
            throw exception;
        }
    }

    @Override
    public void finish() {
        if (!isFinished())
            events().post(new RuleEvents.CombatEnded(id(), participantIds()));

        super.finish();
    }
}
