package com.mantodea.minecrpg.engine.turn;

import java.util.ArrayList;
import java.util.List;

public final class TurnGroup {
    private final String id;

    private final TurnGroupMode mode;

    private final ArrayList<String> participantIds;

    public TurnGroup(String id, TurnGroupMode mode, List<String> participantIds) {
        if (id == null || id.isBlank())
            throw new IllegalArgumentException("Turn group id cannot be blank");
        if (mode == null)
            throw new IllegalArgumentException("Turn group mode cannot be null");
        if (participantIds == null || participantIds.isEmpty())
            throw new IllegalArgumentException("Turn group needs at least one participant");

        this.id = id;
        this.mode = mode;
        this.participantIds = new ArrayList<>(participantIds);

        if (this.participantIds.stream().anyMatch(value -> value == null || value.isBlank()))
            throw new IllegalArgumentException("Turn group participant id cannot be blank");
    }

    public String id() {
        return id;
    }

    public TurnGroupMode mode() {
        return mode;
    }

    public ArrayList<String> participantIds() {
        return new ArrayList<>(participantIds);
    }

    public boolean contains(String participantId) {
        return participantIds.contains(participantId);
    }

    public boolean isWorldTurn() {
        return mode == TurnGroupMode.WORLD;
    }
}
