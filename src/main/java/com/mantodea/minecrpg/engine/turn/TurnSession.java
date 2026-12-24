package com.mantodea.minecrpg.engine.turn;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mantodea.minecrpg.engine.event.RuleEvents;

import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;

public class TurnSession<T extends TurnParticipantState> {
    private final String id;

    private final IEventBus events = BusBuilder.builder().build();

    private final LinkedHashMap<String, T> participants;

    private final ArrayList<T> order;

    private final ArrayList<T> pendingJoins = new ArrayList<>();

    private ArrayList<TurnGroup> groups = new ArrayList<>();

    private final ArrayList<Runnable> finishListeners = new ArrayList<>();

    private final HashSet<String> endedMembers = new HashSet<>();

    private final HashSet<String> begunMembers = new HashSet<>();

    private int currentGroupIndex;

    private int round = 1;

    private boolean active;

    private boolean finished;

    protected boolean rebuildGroupsEachRound;

    public TurnSession(String id, List<TurnGroup> groups, Map<String, T> participants) {
        this(id, orderFromGroups(groups, participants), participants, true);

        if (groups == null || groups.isEmpty())
            throw new IllegalArgumentException("Turn session needs at least one group");

        this.groups = new ArrayList<>(groups);
    }

    protected TurnSession(String id, List<T> order, Map<String, T> participants, boolean orderedParticipants) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Turn session id cannot be blank");

        if (order == null || order.isEmpty())
            throw new IllegalArgumentException("Turn session needs participants");

        if (participants == null || participants.isEmpty())
            throw new IllegalArgumentException("Turn session needs participants");

        this.id = id;
        this.participants = new LinkedHashMap<>(participants);
        this.order = new ArrayList<>(order);

        for (var participant : this.order)
            if (!this.participants.containsKey(participant.characterId()))
                throw new IllegalArgumentException("Unknown turn participant: " + participant.characterId());

        for (var group : this.groups) {
            for (var participantId : group.participantIds()) {
                if (!this.participants.containsKey(participantId))
                    throw new IllegalArgumentException("Unknown turn participant: " + participantId);
            }
        }
    }

    private static <T extends TurnParticipantState> List<T> orderFromGroups(
        List<TurnGroup> groups,
        Map<String, T> participants
    ) {
        if (groups == null || groups.isEmpty() || participants == null)
            return List.of();

        var result = new ArrayList<T>();

        for (var group : groups) {
            for (var participantId : group.participantIds()) {
                var participant = participants.get(participantId);

                if (participant == null)
                    throw new IllegalArgumentException("Unknown turn participant: " + participantId);

                result.add(participant);
            }
        }

        return result;
    }

    public String id() {
        return id;
    }

    public IEventBus events() {
        return events;
    }

    public int round() {
        return round;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isFinished() {
        return finished;
    }

    public ArrayList<T> order() {
        return new ArrayList<>(order);
    }

    public Optional<T> findParticipant(String characterId) {
        return Optional.ofNullable(participants.get(characterId));
    }

    public T participant(String characterId) {
        var participant = participants.get(characterId);

        if (participant == null)
            throw new IllegalArgumentException("Unknown turn participant: " + characterId);

        return participant;
    }

    public ArrayList<String> participantIds() {
        return new ArrayList<>(participants.keySet());
    }

    public TurnGroup currentGroup() {
        if (groups.isEmpty() || currentGroupIndex >= groups.size())
            return new TurnGroup("empty", TurnGroupMode.SINGLE, List.of("__empty"));

        return groups.get(currentGroupIndex);
    }

    public ArrayList<T> currentParticipants() {
        var result = new ArrayList<T>();

        for (var participantId : currentGroup().participantIds()) {
            var participant = participants.get(participantId);

            if (participant != null)
                result.add(participant);
        }

        return result;
    }

    public ArrayList<String> currentParticipantIds() {
        var result = new ArrayList<String>();

        for (var participantId : currentGroup().participantIds()) {
            if (participants.containsKey(participantId) && !endedMembers.contains(participantId))
                result.add(participantId);
        }

        return result;
    }

    public boolean isWorldTurn() {
        return active && currentGroup().isWorldTurn();
    }

    public void start() {
        if (active)
            return;

        if (finished)
            throw new IllegalStateException("finished session cannot start");

        active = true;
        round = 1;
        currentGroupIndex = 0;
        startRound();
        evaluateEndCondition();
    }

    public void addParticipant(T participant) {
        if (participant == null)
            throw new IllegalArgumentException("participant cannot be null");

        if (finished)
            throw new IllegalStateException("finished session cannot accept participants");

        if (containsParticipant(participant.characterId()))
            throw new IllegalArgumentException("Participant already in session: " + participant.characterId());

        if (!active) {
            order.add(participant);
            participants.put(participant.characterId(), participant);
            return;
        }

        pendingJoins.add(participant);
    }

    public boolean containsParticipant(String participantId) {
        return participantId != null && participants.containsKey(participantId)
            || pendingJoins.stream().anyMatch(p -> p.characterId().equals(participantId));
    }

    public void addFinishListener(Runnable listener) {
        if (listener == null)
            throw new IllegalArgumentException("finish listener cannot be null");

        if (finished) {
            listener.run();
            return;
        }

        finishListeners.add(listener);
    }

    public boolean canBeginTurn(T participant) {
        if (participant == null || !active || !currentGroup().contains(participant.characterId()))
            return false;

        if (begunMembers.contains(participant.characterId()) || endedMembers.contains(participant.characterId()))
            return false;

        return canTakeTurn(participant);
    }

    public boolean beginTurn(T participant) {
        if (participant == null || !active || !currentGroup().contains(participant.characterId()))
            return false;

        if (begunMembers.contains(participant.characterId()) || endedMembers.contains(participant.characterId()))
            return false;

        if (!canTakeTurn(participant))
            return false;

        if (!startParticipantTurn(participant)) {
            endedMembers.add(participant.characterId());
            begunMembers.remove(participant.characterId());
            advanceFinishedGroups();
            evaluateEndCondition();
            return false;
        }

        begunMembers.add(participant.characterId());
        return true;
    }

    public boolean canActNow(String participantId) {
        var participant = participants.get(participantId);
        return participant != null && canActNow(participant);
    }

    public boolean canActNow(T participant) {
        if (participant == null || !active || !currentGroup().contains(participant.characterId()))
            return false;

        var participantId = participant.characterId();

        if (endedMembers.contains(participantId))
            return false;

        if (!begunMembers.contains(participantId) && !beginTurn(participant))
            return false;

        return true;
    }

    public boolean endTurn(String participantId) {
        if (!active || participantId == null || !currentGroup().contains(participantId))
            return false;

        if (endedMembers.contains(participantId))
            return false;

        endedMembers.add(participantId);
        begunMembers.remove(participantId);
        events.post(new RuleEvents.TurnEnded(participantId, round));
        advanceFinishedGroups();
        evaluateEndCondition();
        return true;
    }

    public boolean endTurn(T participant) {
        return participant != null && endTurn(participant.characterId());
    }

    public void finish() {
        if (finished)
            return;

        active = false;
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

    protected void startRound() {
        if (!pendingJoins.isEmpty()) {
            order.addAll(pendingJoins);
            for (var participant : pendingJoins)
                participants.put(participant.characterId(), participant);
            pendingJoins.clear();
        }

        for (var participant : order)
            startParticipantRound(participant);

        if (groups.isEmpty() || rebuildGroupsEachRound)
            groups = new ArrayList<>(createGroups(order));

        currentGroupIndex = 0;
        endedMembers.clear();
        begunMembers.clear();

        if (groups.isEmpty()) {
            finish();
            return;
        }

        beginGroup();
    }

    protected List<TurnGroup> createGroups(List<T> order) {
        return new ArrayList<>(groups);
    }

    protected void beginGroup() {
        endedMembers.clear();
        begunMembers.clear();

        for (var participantId : currentGroup().participantIds()) {
            var participant = participants.get(participantId);

            if (participant == null || !canTakeTurn(participant)) {
                endedMembers.add(participantId);
                continue;
            }

            if (!startParticipantTurn(participant)) {
                endedMembers.add(participantId);
                continue;
            }

            begunMembers.add(participantId);
        }

        if (currentParticipantIds().isEmpty()) {
            if (checkEndCondition()) {
                finish();
                return;
            }

            advanceGroup();
        }
    }

    protected void startParticipantRound(T participant) {
    }

    protected boolean startParticipantTurn(T participant) {
        participant.beginTurn();
        events.post(new RuleEvents.TurnStarted(participant.characterId(), round));
        return true;
    }

    protected boolean canTakeTurn(T participant) {
        return true;
    }

    protected boolean checkEndCondition() {
        return false;
    }

    protected void onFinished() {
    }

    private void advanceGroup() {
        if (!active)
            return;

        currentGroupIndex++;

        if (currentGroupIndex >= groups.size()) {
            currentGroupIndex = 0;
            round++;
            startRound();
            return;
        }

        beginGroup();
    }

    private void advanceFinishedGroups() {
        while (active && currentParticipantIds().isEmpty()) {
            currentGroupIndex++;

            if (currentGroupIndex >= groups.size()) {
                currentGroupIndex = 0;
                round++;
                startRound();
                return;
            }

            beginGroup();
        }
    }

    private void evaluateEndCondition() {
        if (!finished && active && checkEndCondition())
            finish();
    }
}
