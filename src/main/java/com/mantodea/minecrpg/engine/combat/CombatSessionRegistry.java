package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Objects;

import com.mantodea.minecrpg.engine.turn.TurnSession;

public final class CombatSessionRegistry<S extends TurnSession<?>> {
    private final LinkedHashMap<String, S> sessions = new LinkedHashMap<>();

    private final HashMap<String, String> participantSessions = new HashMap<>();

    public void register(String sessionId, S session, Collection<String> participantIds) {
        if (sessionId == null || sessionId.isBlank())
            throw new IllegalArgumentException("sessionId cannot be blank");

        Objects.requireNonNull(session, "session cannot be null");

        Objects.requireNonNull(participantIds, "participantIds cannot be null");

        if (sessions.containsKey(sessionId))
            throw new IllegalArgumentException("Session already exists: " + sessionId);

        for (var participantId : participantIds) {
            if (participantId == null || participantId.isBlank())
                throw new IllegalArgumentException("participantId cannot be blank");

            var existing = participantSessions.get(participantId);

            if (existing != null)
                throw new IllegalArgumentException(
                    "Participant " + participantId + " already belongs to session " + existing
                );
        }

        sessions.put(sessionId, session);

        for (var participantId : participantIds)
            participantSessions.put(participantId, sessionId);

        session.addFinishListener(() -> {
            if (sessions.get(sessionId) == session)
                remove(sessionId);
        });
    }

    public S get(String sessionId) {
        return sessionId == null ? null : sessions.get(sessionId);
    }

    public S forParticipant(String participantId) {
        var sessionId = participantId == null ? null : participantSessions.get(participantId);

        return sessionId == null ? null : sessions.get(sessionId);
    }

    public boolean hasParticipant(String participantId) {
        return participantId != null && participantSessions.containsKey(participantId);
    }

    public boolean attach(String sessionId, String participantId) {
        if (sessionId == null || !sessions.containsKey(sessionId))
            return false;

        if (participantId == null || participantId.isBlank())
            return false;

        if (participantSessions.containsKey(participantId))
            return false;

        participantSessions.put(participantId, sessionId);

        return true;
    }

    public boolean remove(String sessionId) {
        if (sessionId == null || sessions.remove(sessionId) == null)
            return false;

        participantSessions.values().removeIf(id -> id.equals(sessionId));

        return true;
    }

    public ArrayList<S> all() {
        return new ArrayList<>(sessions.values());
    }

    public int size() {
        return sessions.size();
    }

    public void clear() {
        sessions.clear();

        participantSessions.clear();
    }
}
