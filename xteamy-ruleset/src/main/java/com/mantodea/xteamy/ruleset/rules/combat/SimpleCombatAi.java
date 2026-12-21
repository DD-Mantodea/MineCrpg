package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.Objects;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;
import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;
import java.util.Optional;
import java.util.function.Predicate;

public final class SimpleCombatAi {
    private SimpleCombatAi() {}

    public static Optional<CombatantState> chooseTarget(
        CombatSession session,
        CombatantState actor,
        Predicate<CombatantState> reachable
    ) {
        Objects.requireNonNull(session, "session cannot be null");

        Objects.requireNonNull(actor, "actor cannot be null");

        Objects.requireNonNull(reachable, "reachable cannot be null");

        if (!session.isActive() || !actor.canAct())
            return Optional.empty();

        for (var participant : session.order()) {
            if (participant.side() == actor.side() || !participant.canAct())
                continue;

            if (reachable.test(participant))
                return Optional.of(participant);
        }

        return Optional.empty();
    }
}
