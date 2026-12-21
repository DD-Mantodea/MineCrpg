package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.HashMap;

import com.mantodea.xteamy.ruleset.rules.combat.CombatantState;
import com.mantodea.xteamy.ruleset.rules.combat.CombatSession;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public final class CombatService {
    private final HashMap<String, CombatSession> sessions = new HashMap<>();

    private final HashMap<String, String> participantSessions = new HashMap<>();

    public CombatSession start(CombatStartRequest request) {
        Objects.requireNonNull(request, "request cannot be null");

        if (sessions.containsKey(request.sessionId()))
            throw new IllegalArgumentException("Session already exists: " + request.sessionId());

        for (var participant : request.participants()) {
            var existing = participantSessions.get(participant.id());

            if (existing != null)
                throw new IllegalArgumentException(
                    "Participant " + participant.id() + " already belongs to session " + existing
                );
        }

        var session = new CombatSession(
            request.sessionId(),
            request.participants(),
            ThreadLocalRandom.current()
        );

        session.start();

        sessions.put(session.id(), session);

        for (var participant : request.participants())
            participantSessions.put(participant.id(), session.id());

        return session;
    }

    public Optional<CombatSession> session(String sessionId) {
        Objects.requireNonNull(sessionId, "sessionId cannot be null");

        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean addParticipant(String sessionId, CombatantState participant) {
        Objects.requireNonNull(sessionId, "sessionId cannot be null");

        Objects.requireNonNull(participant, "participant cannot be null");

        var session = sessions.get(sessionId);

        if (session == null || !session.isActive())
            return false;

        if (participantSessions.containsKey(participant.id()))
            return false;

        session.addParticipant(participant);

        participantSessions.put(participant.id(), sessionId);

        return true;
    }

    public boolean finish(String sessionId) {
        var session = sessions.remove(sessionId);

        if (session == null)
            return false;

        session.finish();

        participantSessions.values().removeIf(id -> id.equals(sessionId));

        return true;
    }

    public int activeSessionCount() {
        return sessions.size();
    }

    public ArrayList<CombatSession> activeSessions() {
        return new ArrayList<>(sessions.values());
    }
}
