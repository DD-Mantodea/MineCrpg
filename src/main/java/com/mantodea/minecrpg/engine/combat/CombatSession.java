package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.engine.action.ActionContext;
import com.mantodea.minecrpg.engine.action.ActionDefinition;
import com.mantodea.minecrpg.engine.action.ActionHandler;
import com.mantodea.minecrpg.engine.action.ActionResult;
import com.mantodea.minecrpg.engine.action.ActionRuntime;

public final class CombatSession {
    private final String id;

    private final RandomGenerator random;

    private final Predicate<CombatSession> specialEndCondition;

    private final ArrayList<CombatantState> order = new ArrayList<>();

    private final ArrayList<CombatantState> pendingJoins = new ArrayList<>();

    private final ArrayList<ArrayList<CombatantState>> groups = new ArrayList<>();

    private final HashSet<String> endedMembers = new HashSet<>();

    private final HashSet<String> begunMembers = new HashSet<>();

    private int round = 1;

    private int groupIndex;

    private boolean started;

    private boolean finished;

    public CombatSession(String id, ArrayList<CombatantState> participants, RandomGenerator random) {
        this(id, participants, random, session -> false);
    }

    public CombatSession(
        String id,
        ArrayList<CombatantState> participants,
        RandomGenerator random,
        Predicate<CombatSession> specialEndCondition
    ) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("id cannot be blank");

        Objects.requireNonNull(participants, "participants cannot be null");

        Objects.requireNonNull(random, "random cannot be null");

        Objects.requireNonNull(specialEndCondition, "specialEndCondition cannot be null");

        if (participants.isEmpty())
            throw new IllegalArgumentException("participants cannot be empty");

        var names = new HashSet<String>();

        for (var participant : participants) {
            Objects.requireNonNull(participant, "participant cannot be null");

            if (!names.add(participant.id()))
                throw new IllegalArgumentException("Duplicate combatant id: " + participant.id());
        }

        this.id = id;

        this.random = random;

        this.specialEndCondition = specialEndCondition;

        order.addAll(participants);

        sortInitiative();
    }

    public void start() {
        if (started)
            return;

        if (finished)
            throw new IllegalStateException("finished session cannot start");

        started = true;

        startRound();

        evaluateEndCondition();
    }

    public void addParticipant(CombatantState participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        if (finished)
            throw new IllegalStateException("finished session cannot accept participants");

        if (containsParticipant(participant.id()))
            throw new IllegalArgumentException("Participant already in session: " + participant.id());

        if (!started) {
            order.add(participant);

            sortInitiative();

            return;
        }

        pendingJoins.add(participant);
    }

    public boolean containsParticipant(String participantId) {
        for (var participant : order) {
            if (participant.id().equals(participantId))
                return true;
        }

        for (var participant : pendingJoins) {
            if (participant.id().equals(participantId))
                return true;
        }

        return false;
    }

    public String id() {
        return id;
    }

    public int round() {
        return round;
    }

    public boolean isActive() {
        return started && !finished;
    }

    public boolean isFinished() {
        return finished;
    }

    public int pendingJoinCount() {
        return pendingJoins.size();
    }

    public ArrayList<CombatantState> order() {
        return new ArrayList<>(order);
    }

    public ArrayList<CombatantState> currentGroup() {
        if (groups.isEmpty() || groupIndex >= groups.size())
            return new ArrayList<>();

        return new ArrayList<>(groups.get(groupIndex));
    }

    public boolean canBeginTurn(CombatantState participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        if (!isActive() || !currentGroup().contains(participant) || begunMembers.contains(participant.id()))
            return false;

        return participant.canTakeTurn();
    }

    public boolean beginTurn(CombatantState participant) {
        if (!canBeginTurn(participant))
            return false;

        if (participant.isDying()) {
            participant.rollDyingCheck(random);

            if (participant.isDead()) {
                endedMembers.add(participant.id());

                begunMembers.remove(participant.id());

                advanceFinishedGroups();

                evaluateEndCondition();

                return false;
            }
        }

        participant.startTurn();

        begunMembers.add(participant.id());

        return true;
    }

    public ActionResult executeAction(
        CombatantState actor,
        ActionDefinition action,
        ActionHandler handler,
        ActionContext context
    ) {
        if (!isActive() || actor == null)
            return ActionResult.failed("Combat is not active");

        if (!begunMembers.contains(actor.id()) && !beginTurn(actor))
            return ActionResult.failed("Actor cannot begin a turn");

        if (!isCurrentActor(actor.id()))
            return ActionResult.failed("Actor is not in the current turn group");

        return ActionRuntime.execute(action, actor.actionCounts(), new HashMap<>(), handler, context);
    }

    public boolean canSpendMovement(CombatantState actor, int cost) {
        if (!isActive() || actor == null || cost < 0)
            return false;

        if (!begunMembers.contains(actor.id()) && !beginTurn(actor))
            return false;

        return isCurrentActor(actor.id()) && actor.movementBudget().remaining() >= cost;
    }

    public boolean spendMovement(CombatantState actor, int cost) {
        if (!canSpendMovement(actor, cost))
            return false;

        return actor.movementBudget().spend(cost);
    }

    private boolean isCurrentActor(String id) {
        return currentGroup().stream().anyMatch(participant -> participant.id().equals(id));
    }

    public boolean endTurn(CombatantState participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        if (!isActive() || !currentGroup().contains(participant) || endedMembers.contains(participant.id()))
            return false;

        endedMembers.add(participant.id());

        begunMembers.remove(participant.id());

        advanceFinishedGroups();

        evaluateEndCondition();

        return true;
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

    public void finish() {
        started = false;

        finished = true;

        groups.clear();

        pendingJoins.clear();
    }

    private void startRound() {
        if (!pendingJoins.isEmpty()) {
            order.addAll(pendingJoins);

            pendingJoins.clear();
        }

        for (var participant : order)
            participant.startRound();

        groups.clear();

        for (var participant : order) {
            if (participant.isUnconscious() || participant.isDead())
                continue;

            if (participant.side() == CombatSide.PARTY && !groups.isEmpty()
                && groups.get(groups.size() - 1).get(0).side() == CombatSide.PARTY) {
                groups.get(groups.size() - 1).add(participant);
            } else {
                var group = new ArrayList<CombatantState>();

                group.add(participant);

                groups.add(group);
            }
        }

        groupIndex = 0;

        endedMembers.clear();

        begunMembers.clear();

        if (groups.isEmpty())
            finish();
    }

    private void advanceFinishedGroups() {
        while (groupIndex < groups.size()) {
            var group = groups.get(groupIndex);

            var finishedGroup = true;

            for (var participant : group) {
                if (!endedMembers.contains(participant.id()) && participant.canTakeTurn()) {
                    finishedGroup = false;

                    break;
                }
            }

            if (!finishedGroup)
                return;

            groupIndex++;

            endedMembers.clear();

            begunMembers.clear();

            if (groupIndex >= groups.size()) {
                round++;

                startRound();

                return;
            }
        }
    }

    private void evaluateEndCondition() {
        if (finished)
            return;

        if (specialEndCondition.test(this)) {
            finish();

            return;
        }

        var partyCanContinue = false;

        var enemyCanContinue = false;

        for (var participant : order) {
            if (!participant.canTakeTurn())
                continue;

            if (participant.side() == CombatSide.PARTY)
                partyCanContinue = true;
            else
                enemyCanContinue = true;
        }

        if (!partyCanContinue || !enemyCanContinue)
            finish();
    }

    private void sortInitiative() {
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
}
