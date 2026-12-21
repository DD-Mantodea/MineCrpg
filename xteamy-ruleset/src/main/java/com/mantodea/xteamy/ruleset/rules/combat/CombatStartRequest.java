package com.mantodea.xteamy.ruleset.rules.combat;

import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;

import java.util.ArrayList;
import java.util.Objects;

public record CombatStartRequest(
    String sessionId,
    CombatTriggerSource source,
    ArrayList<CombatantState> participants
) {
    public CombatStartRequest {
        if (sessionId == null || sessionId.isBlank())
            throw new IllegalArgumentException("sessionId cannot be blank");

        Objects.requireNonNull(source, "source cannot be null");

        Objects.requireNonNull(participants, "participants cannot be null");

        participants = new ArrayList<>(participants);
    }
}
