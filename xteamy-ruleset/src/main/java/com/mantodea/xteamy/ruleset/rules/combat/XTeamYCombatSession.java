package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionHandler;
import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.event.RuleEvents;
import com.mantodea.minecrpg.engine.status.StatusTracker;
import com.mantodea.minecrpg.engine.turn.TurnGroup;
import com.mantodea.minecrpg.engine.turn.TurnGroupMode;
import com.mantodea.xteamy.ruleset.rules.action.ActionRuntime;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionResult;

public final class XTeamYCombatSession extends CombatSession<CombatantState> {
    private final RandomGenerator random;

    private final Predicate<XTeamYCombatSession> specialEndCondition;

    public XTeamYCombatSession(String id, ArrayList<CombatantState> participants, RandomGenerator random) {
        this(id, participants, random, session -> false);
    }

    public XTeamYCombatSession(
        String id,
        ArrayList<CombatantState> participants,
        RandomGenerator random,
        Predicate<XTeamYCombatSession> specialEndCondition
    ) {
        super(id, sortedParticipants(participants, random), participantMap(participants), true);

        this.random = random;
        this.specialEndCondition = Objects.requireNonNull(specialEndCondition, "specialEndCondition cannot be null");
        this.rebuildGroupsEachRound = true;

        for (var participant : participants) {
            participant.setDamageListener(amount -> events().post(
                new RuleEvents.DamageApplied(participant.id(), amount)
            ));
            participant.setDeathListener(() -> events().post(
                new RuleEvents.EntityDied(participant.id())
            ));
            participant.statuses().setListener(new StatusTracker.Listener() {
                @Override
                public void onAdded(String statusId, com.mantodea.minecrpg.engine.status.StatusState state) {
                    events().post(new RuleEvents.StatusAdded(participant.id(), statusId));
                }

                @Override
                public void onRemoved(String statusId, com.mantodea.minecrpg.engine.status.StatusState state) {
                    events().post(new RuleEvents.StatusRemoved(participant.id(), statusId));
                }

                @Override
                public void onExpired(String statusId, com.mantodea.minecrpg.engine.status.StatusState state) {
                    events().post(new RuleEvents.StatusExpired(participant.id(), statusId));
                }
            });
        }
    }

    private static ArrayList<CombatantState> sortedParticipants(
        ArrayList<CombatantState> participants,
        RandomGenerator random
    ) {
        Objects.requireNonNull(participants, "participants cannot be null");
        Objects.requireNonNull(random, "random cannot be null");

        var order = new ArrayList<>(participants);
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

        return order;
    }

    private static LinkedHashMap<String, CombatantState> participantMap(ArrayList<CombatantState> participants) {
        var map = new LinkedHashMap<String, CombatantState>();

        for (var participant : participants)
            map.put(participant.id(), participant);

        return map;
    }

    @Override
    protected List<TurnGroup> createGroups(List<CombatantState> order) {
        var result = new ArrayList<TurnGroup>();
        var current = new ArrayList<String>();
        CombatSide lastSide = null;
        var groupIndex = 0;

        for (var participant : order) {
            if (!participant.canTakeTurn())
                continue;

            if (participant.side() == CombatSide.PARTY && lastSide == CombatSide.PARTY && !current.isEmpty()) {
                current.add(participant.id());
                continue;
            }

            if (!current.isEmpty()) {
                result.add(new TurnGroup(
                    "combat-" + groupIndex++,
                    current.size() == 1 ? TurnGroupMode.SINGLE : TurnGroupMode.FREE_ORDER,
                    current
                ));
                current = new ArrayList<>();
            }

            current.add(participant.id());
            lastSide = participant.side();
        }

        if (!current.isEmpty()) {
            result.add(new TurnGroup(
                "combat-" + groupIndex,
                current.size() == 1 ? TurnGroupMode.SINGLE : TurnGroupMode.FREE_ORDER,
                current
            ));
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

        participant.beginTurn();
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

        var started = events().post(new RuleEvents.ActionStarted(
            context.actorId(),
            action.id(),
            context.targetId()
        ));

        if (started.isCanceled())
            return XTeamYActionResult.failed("Action cancelled by rule event");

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

        if (result.success()) {
            if (result.hit())
                events().post(new RuleEvents.AttackHit(context.actorId(), action.id(), context.targetId()));
            else
                events().post(new RuleEvents.AttackMiss(context.actorId(), action.id(), context.targetId()));

            events().post(new RuleEvents.ActionCompleted(
                context.actorId(),
                action.id(),
                context.targetId()
            ));
            refreshEndCondition();
        } else {
            events().post(new RuleEvents.ActionFailed(
                context.actorId(),
                action.id(),
                context.targetId(),
                result.message()
            ));
        }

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

        if (!currentParticipants().contains(rescuer) || !containsParticipant(target.id()))
            return false;

        if (!rescuer.actionCounts().spend(1, 0))
            return false;

        target.revive(1);
        return true;
    }
}
