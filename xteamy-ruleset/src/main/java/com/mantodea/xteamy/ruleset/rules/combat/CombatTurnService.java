package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mantodea.minecrpg.engine.turn.TurnGroup;
import com.mantodea.minecrpg.engine.turn.TurnGroupMode;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnRules;
import com.mantodea.minecrpg.engine.turn.TurnSession;
import com.mantodea.minecrpg.engine.turn.TurnSessionProvider;
import com.mantodea.minecrpg.engine.turn.TurnSessionResettable;
import com.mantodea.minecrpg.engine.turn.TurnSessionStore;

import net.minecraft.server.MinecraftServer;

public final class CombatTurnService implements TurnSessionProvider, TurnSessionResettable {
    private static final ConcurrentHashMap<String, TurnSession> COMBAT_SESSIONS = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, String> PLAYER_COMBAT_SESSIONS = new ConcurrentHashMap<>();

    private CombatTurnService() {}

    public static void register() {
        TurnSessionStore.register(new CombatTurnService());
    }

    public static TurnSession combatSession(String combatSessionId) {
        return combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);
    }

    public static void startCombat(MinecraftServer server, CombatSession combatSession) {
        if (combatSession == null || !combatSession.isActive())
            return;

        var participants = new LinkedHashMap<String, TurnParticipantState>();
        var groups = new ArrayList<List<String>>();
        CombatSide lastSide = null;

        for (var combatant : combatSession.order()) {
            var participantState = new TurnParticipantState(
                combatant.id(),
                TurnRules.defaultMovement(),
                TurnRules.baseMajorActions(),
                TurnRules.baseMinorActions()
            );

            participants.put(combatant.id(), participantState);
            combatant.bindActionCounts(participantState.actionCounts());

            try {
                var playerId = UUID.fromString(combatant.id());
                if (server.getPlayerList().getPlayer(playerId) != null)
                    PLAYER_COMBAT_SESSIONS.put(playerId, combatSession.id());
            } catch (IllegalArgumentException ignored) {
            }

            if (combatant.side() == CombatSide.PARTY && lastSide == CombatSide.PARTY
                && !groups.isEmpty()) {
                groups.get(groups.size() - 1).add(combatant.id());
            } else {
                var group = new ArrayList<String>();
                group.add(combatant.id());
                groups.add(group);
            }

            lastSide = combatant.side();
        }

        var turnGroups = new ArrayList<TurnGroup>();
        var groupIndex = 0;

        for (var group : groups) {
            var mode = group.size() == 1 ? TurnGroupMode.SINGLE : TurnGroupMode.FREE_ORDER;
            turnGroups.add(new TurnGroup("combat-" + groupIndex++, mode, group));
        }

        var session = new TurnSession(
            "combat-" + combatSession.id() + "-" + System.nanoTime(),
            turnGroups,
            participants
        );
        session.start();

        COMBAT_SESSIONS.put(combatSession.id(), session);
    }

    public static void endCombat(String combatSessionId) {
        if (combatSessionId == null)
            return;

        COMBAT_SESSIONS.remove(combatSessionId);
        PLAYER_COMBAT_SESSIONS.values().removeIf(id -> id.equals(combatSessionId));
    }

    public static double remainingMovement(UUID playerId) {
        var session = new CombatTurnService().forPlayer(playerId);

        if (session == null)
            return TurnRules.defaultMovement();

        var state = session.findParticipant(playerId.toString());
        return state.isPresent() ? state.get().movementRemaining() : TurnRules.defaultMovement();
    }

    public static double remainingMovement(String combatSessionId, String characterId) {
        var session = combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);

        if (session == null)
            return TurnRules.defaultMovement();

        var state = session.findParticipant(characterId);
        return state.isPresent() ? state.get().movementRemaining() : TurnRules.defaultMovement();
    }

    @Override
    public TurnSession forPlayer(UUID playerId) {
        var combatSessionId = PLAYER_COMBAT_SESSIONS.get(playerId);
        return combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);
    }

    @Override
    public TurnSession forCharacter(String characterId) {
        if (characterId == null)
            return null;

        try {
            var session = forPlayer(UUID.fromString(characterId));
            if (session != null)
                return session;
        } catch (IllegalArgumentException ignored) {
        }

        for (var session : COMBAT_SESSIONS.values()) {
            if (session.findParticipant(characterId).isPresent())
                return session;
        }

        return null;
    }

    @Override
    public boolean isActive() {
        return !COMBAT_SESSIONS.isEmpty();
    }

    @Override
    public List<TurnSession> sessions() {
        return new ArrayList<>(COMBAT_SESSIONS.values());
    }

    public static void clearAll() {
        COMBAT_SESSIONS.clear();
        PLAYER_COMBAT_SESSIONS.clear();
    }

    @Override
    public void reset() {
        clearAll();
    }
}
