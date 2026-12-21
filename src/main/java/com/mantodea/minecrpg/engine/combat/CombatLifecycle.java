package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public abstract class CombatLifecycle<T> {
    private final String id;

    protected final RandomGenerator random;

    private final ArrayList<T> order = new ArrayList<>();

    private final ArrayList<T> pendingJoins = new ArrayList<>();

    private final ArrayList<ArrayList<T>> groups = new ArrayList<>();

    private final HashSet<String> endedMembers = new HashSet<>();

    private final HashSet<String> begunMembers = new HashSet<>();

    private final ArrayList<Runnable> finishListeners = new ArrayList<>();

    private int round = 1;

    private int groupIndex;

    private boolean started;

    private boolean finished;

    protected CombatLifecycle(String id, List<T> participants, RandomGenerator random) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("id cannot be blank");

        Objects.requireNonNull(participants, "participants cannot be null");

        Objects.requireNonNull(random, "random cannot be null");

        if (participants.isEmpty())
            throw new IllegalArgumentException("participants cannot be empty");

        var ids = new HashSet<String>();

        for (var participant : participants) {
            Objects.requireNonNull(participant, "participant cannot be null");

            var participantId = participantId(participant);

            if (participantId == null || participantId.isBlank())
                throw new IllegalArgumentException("participant id cannot be blank");

            if (!ids.add(participantId))
                throw new IllegalArgumentException("Duplicate combatant id: " + participantId);
        }

        this.id = id;

        this.random = random;

        order.addAll(participants);
    }

    protected abstract String participantId(T participant);

    protected abstract void sortOrder(List<T> order);

    protected abstract List<List<T>> createGroups(List<T> order);

    protected abstract void startParticipantRound(T participant);

    protected abstract boolean startParticipantTurn(T participant);

    protected abstract boolean canTakeTurn(T participant);

    protected abstract boolean checkEndCondition();

    protected void onFinished() {
    }

    protected final void initializeOrder() {
        sortOrder(order);
    }

    public final String id() {
        return id;
    }

    public final int round() {
        return round;
    }

    public final boolean isActive() {
        return started && !finished;
    }

    public final boolean isFinished() {
        return finished;
    }

    public final int pendingJoinCount() {
        return pendingJoins.size();
    }

    public final ArrayList<T> order() {
        return new ArrayList<>(order);
    }

    public final ArrayList<T> currentGroup() {
        if (groups.isEmpty() || groupIndex >= groups.size())
            return new ArrayList<>();

        return new ArrayList<>(groups.get(groupIndex));
    }

    public final void start() {
        if (started)
            return;

        if (finished)
            throw new IllegalStateException("finished session cannot start");

        started = true;

        startRound();

        evaluateEndCondition();
    }

    public final void addParticipant(T participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        if (finished)
            throw new IllegalStateException("finished session cannot accept participants");

        var participantId = participantId(participant);

        if (containsParticipant(participantId))
            throw new IllegalArgumentException("Participant already in session: " + participantId);

        if (!started) {
            order.add(participant);

            sortOrder(order);

            return;
        }

        pendingJoins.add(participant);
    }

    public final void addFinishListener(Runnable listener) {
        Objects.requireNonNull(listener, "listener cannot be null");

        if (finished) {
            listener.run();

            return;
        }

        finishListeners.add(listener);
    }

    public final boolean containsParticipant(String participantId) {
        if (participantId == null)
            return false;

        for (var participant : order)
            if (participantId.equals(participantId(participant)))
                return true;

        for (var participant : pendingJoins)
            if (participantId.equals(participantId(participant)))
                return true;

        return false;
    }

    public final boolean canBeginTurn(T participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        if (!isActive() || !currentGroup().contains(participant))
            return false;

        if (begunMembers.contains(participantId(participant)))
            return false;

        return canTakeTurn(participant);
    }

    public final boolean beginTurn(T participant) {
        if (!canBeginTurn(participant))
            return false;

        var participantId = participantId(participant);

        if (!startParticipantTurn(participant)) {
            endedMembers.add(participantId);

            begunMembers.remove(participantId);

            advanceFinishedGroups();

            evaluateEndCondition();

            return false;
        }

        begunMembers.add(participantId);

        return true;
    }

    public final boolean canActNow(T participant) {
        if (!isActive() || participant == null)
            return false;

        var participantId = participantId(participant);

        if (!begunMembers.contains(participantId) && !beginTurn(participant))
            return false;

        return isCurrentActor(participantId);
    }

    protected final boolean isCurrentActor(String participantId) {
        for (var participant : currentGroup())
            if (participantId.equals(participantId(participant)))
                return true;

        return false;
    }

    public final boolean endTurn(T participant) {
        Objects.requireNonNull(participant, "participant cannot be null");

        var participantId = participantId(participant);

        if (!isActive() || !currentGroup().contains(participant) || endedMembers.contains(participantId))
            return false;

        endedMembers.add(participantId);

        begunMembers.remove(participantId);

        advanceFinishedGroups();

        evaluateEndCondition();

        return true;
    }

    public final void finish() {
        if (finished)
            return;

        started = false;

        finished = true;

        groups.clear();

        pendingJoins.clear();

        endedMembers.clear();

        begunMembers.clear();

        onFinished();

        var listeners = new ArrayList<>(finishListeners);

        finishListeners.clear();

        for (var listener : listeners)
            listener.run();
    }

    private void startRound() {
        if (!pendingJoins.isEmpty()) {
            order.addAll(pendingJoins);

            pendingJoins.clear();
        }

        for (var participant : order)
            startParticipantRound(participant);

        groups.clear();

        for (var group : createGroups(order))
            groups.add(new ArrayList<>(group));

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
                if (!endedMembers.contains(participantId(participant)) && canTakeTurn(participant)) {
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
        if (!finished && checkEndCondition())
            finish();
    }
}
