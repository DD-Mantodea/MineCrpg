package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import com.mantodea.minecrpg.engine.combat.CombatSessionRegistry;
import com.mantodea.minecrpg.engine.combat.CombatSessionStore;

public final class CombatService {
    private final CombatSessionRegistry<XTeamYCombatSession> sessions = new CombatSessionRegistry<>();

    public XTeamYCombatSession start(CombatStartRequest request) {
        Objects.requireNonNull(request, "request cannot be null");

        if (sessions.get(request.sessionId()) != null)
            throw new IllegalArgumentException("Session already exists: " + request.sessionId());

        var participantIds = new ArrayList<String>();

        for (var participant : request.participants()) {
            if (sessions.hasParticipant(participant.id()))
                throw new IllegalArgumentException("Participant already belongs to a session: " + participant.id());

            participantIds.add(participant.id());
        }

        var session = new XTeamYCombatSession(
            request.sessionId(),
            request.participants(),
            ThreadLocalRandom.current()
        );

        sessions.register(session.id(), session, participantIds);
        CombatSessionStore.register(session);

        try {
            session.start();
        } catch (RuntimeException exception) {
            session.finish();

            throw exception;
        }

        return session;
    }

    public Optional<XTeamYCombatSession> session(String sessionId) {
        Objects.requireNonNull(sessionId, "sessionId cannot be null");

        return Optional.ofNullable(sessions.get(sessionId));
    }

    public boolean addParticipant(String sessionId, CombatantState participant) {
        Objects.requireNonNull(sessionId, "sessionId cannot be null");

        Objects.requireNonNull(participant, "participant cannot be null");

        var session = sessions.get(sessionId);

        if (session == null || !session.isActive())
            return false;

        if (sessions.hasParticipant(participant.id()))
            return false;

        session.addParticipant(participant);

        sessions.attach(sessionId, participant.id());

        return true;
    }

    public boolean finish(String sessionId) {
        var session = sessions.get(sessionId);

        if (session == null)
            return false;

        session.finish();

        sessions.remove(sessionId);

        return true;
    }

    public int activeSessionCount() {
        return sessions.size();
    }

    public ArrayList<XTeamYCombatSession> activeSessions() {
        return sessions.all();
    }
}
