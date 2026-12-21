package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionHandler;
import com.mantodea.minecrpg.engine.combat.CombatLifecycle;
import com.mantodea.xteamy.ruleset.rules.action.ActionRuntime;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionResult;

public final class CombatSession extends CombatLifecycle<CombatantState> {
    private final Predicate<CombatSession> specialEndCondition;

    public CombatSession(String id, ArrayList<CombatantState> participants, RandomGenerator random) {
        this(id, participants, random, session -> false);
    }

    public CombatSession(
        String id,
        ArrayList<CombatantState> participants,
        RandomGenerator random,
        Predicate<CombatSession> specialEndCondition
    ) {
        super(id, participants, random);

        this.specialEndCondition = Objects.requireNonNull(specialEndCondition, "specialEndCondition cannot be null");

        initializeOrder();
    }

    @Override
    protected String participantId(CombatantState participant) {
        return participant.id();
    }

    @Override
    protected void sortOrder(List<CombatantState> order) {
        order.sort(Comparator.comparingInt(CombatantState::agility).reversed());

        var start = 0;

        while (start < order.size()) {
            var end = start + 1;

            while (end < order.size() && order.get(end).agility() == order.get(start).agility())
                end++;

            if (end - start > 1) {
                var tieRolls = new ArrayList<Integer>();

                for (var i = start; i < end; i++)
                    tieRolls.add(random.nextInt(20) + 1);

                var tieGroup = new ArrayList<CombatantState>(order.subList(start, end));

                var indices = new ArrayList<Integer>();

                for (var i = 0; i < tieGroup.size(); i++)
                    indices.add(i);

                indices.sort(Comparator
                    .comparingInt((Integer index) -> tieRolls.get(index))
                    .reversed()
                    .thenComparing(index -> tieGroup.get(index).id()));

                for (var i = 0; i < indices.size(); i++)
                    order.set(start + i, tieGroup.get(indices.get(i)));
            }

            start = end;
        }
    }

    @Override
    protected List<List<CombatantState>> createGroups(List<CombatantState> order) {
        var result = new ArrayList<List<CombatantState>>();

        for (var participant : order) {
            if (!participant.canTakeTurn())
                continue;

            if (participant.side() == CombatSide.PARTY && !result.isEmpty()
                && result.get(result.size() - 1).get(0).side() == CombatSide.PARTY) {
                result.get(result.size() - 1).add(participant);
            } else {
                var group = new ArrayList<CombatantState>();

                group.add(participant);

                result.add(group);
            }
        }

        return result;
    }

    @Override
    protected void startParticipantRound(CombatantState participant) {
        participant.startRound();
    }

    @Override
    protected boolean startParticipantTurn(CombatantState participant) {
        if (participant.isDying()) {
            participant.rollDyingCheck(random);

            if (participant.isDead())
                return false;
        }

        participant.startTurn();

        return true;
    }

    @Override
    protected boolean canTakeTurn(CombatantState participant) {
        return participant.canTakeTurn();
    }

    @Override
    protected boolean checkEndCondition() {
        if (specialEndCondition.test(this))
            return true;

        var partyCanContinue = false;

        var enemyCanContinue = false;

        for (var participant : order()) {
            if (!participant.canAct())
                continue;

            if (participant.side() == CombatSide.PARTY)
                partyCanContinue = true;
            else
                enemyCanContinue = true;
        }

        return !partyCanContinue || !enemyCanContinue;
    }

    public XTeamYActionResult executeAction(
        CombatantState actor,
        XTeamYActionDefinition action,
        ResolvedAction resolved,
        ActionHandler handler,
        ActionContext context
    ) {
        if (!isActive() || actor == null)
            return XTeamYActionResult.failed("Combat is not active");

        if (!canActNow(actor))
            return XTeamYActionResult.failed("Actor cannot act now");

        var result = ActionRuntime.execute(
            action,
            resolved.majorCost(),
            resolved.minorCost(),
            resolved.resourceCosts(),
            actor.actionCounts(),
            actor.resources(),
            handler,
            context
        );

        if (result.success())
            refreshEndCondition();

        return result;
    }

    public void refreshEndCondition() {
        if (isActive() && checkEndCondition())
            finish();
    }

    public boolean rescue(CombatantState rescuer, CombatantState target, boolean inRange) {
        Objects.requireNonNull(rescuer, "rescuer cannot be null");

        Objects.requireNonNull(target, "target cannot be null");

        if (!isActive() || !inRange || !target.isDying() || !rescuer.canAct())
            return false;

        if (!currentGroup().contains(rescuer) || !containsParticipant(target.id()))
            return false;

        if (!rescuer.actionCounts().spend(1, 0))
            return false;

        target.revive(1);

        return true;
    }
}
