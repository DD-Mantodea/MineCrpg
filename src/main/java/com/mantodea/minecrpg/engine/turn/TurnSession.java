package com.mantodea.minecrpg.engine.turn;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Combat-independent turn state. It owns order, round, current group and
 * per-character turn resources, but never HP/AC/status or combat rules.
 */
public final class TurnSession {
    private final String id;

    private final ArrayList<TurnGroup> groups;

    private final LinkedHashMap<String, TurnParticipantState> participants;

    private int currentGroupIndex;

    private int round;

    private boolean active;

    public TurnSession(
        String id,
        List<TurnGroup> groups,
        Map<String, TurnParticipantState> participants
    ) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Turn session id cannot be blank");
        if (groups == null || groups.isEmpty())
            throw new IllegalArgumentException("Turn session needs at least one group");
        if (participants == null || participants.isEmpty())
            throw new IllegalArgumentException("Turn session needs participants");

        this.id = id;
        this.groups = new ArrayList<>(groups);
        this.participants = new LinkedHashMap<>(participants);
        this.round = 1;

        for (var group : this.groups) {
            for (var participantId : group.participantIds()) {
                if (!this.participants.containsKey(participantId))
                    throw new IllegalArgumentException("Unknown turn participant: " + participantId);
            }
        }
    }

    public String id() {
        return id;
    }

    public boolean isActive() {
        return active;
    }

    public int round() {
        return round;
    }

    public TurnGroup currentGroup() {
        return groups.get(currentGroupIndex);
    }

    public TurnParticipantState participant(String characterId) {
        var state = participants.get(characterId);

        if (state == null)
            throw new IllegalArgumentException("Unknown turn participant: " + characterId);

        return state;
    }

    public Optional<TurnParticipantState> findParticipant(String characterId) {
        return Optional.ofNullable(participants.get(characterId));
    }

    public ArrayList<String> participantIds() {
        return new ArrayList<>(participants.keySet());
    }

    public ArrayList<String> currentParticipantIds() {
        var result = new ArrayList<String>();

        for (var participantId : currentGroup().participantIds()) {
            if (!participant(participantId).ended())
                result.add(participantId);
        }

        return result;
    }

    public boolean isWorldTurn() {
        return active && currentGroup().isWorldTurn();
    }

    public void start() {
        active = true;
        round = 1;
        currentGroupIndex = 0;
        beginGroup();
    }

    /**
     * Ends the participant's turn immediately. The action currently in flight
     * is intentionally not tracked or cancelled here.
     */
    public boolean endTurn(String participantId) {
        if (!active || participantId == null || !currentGroup().contains(participantId))
            return false;

        var state = participant(participantId);

        if (state.ended())
            return false;

        state.markEnded();

        if (currentParticipantIds().isEmpty())
            advanceGroup();

        return true;
    }

    private void advanceGroup() {
        currentGroupIndex++;

        if (currentGroupIndex >= groups.size()) {
            currentGroupIndex = 0;
            round++;
        }

        beginGroup();
    }

    private void beginGroup() {
        for (var participantId : currentGroup().participantIds())
            participant(participantId).beginTurn();
    }
}
