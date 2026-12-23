package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mantodea.minecrpg.engine.turn.TurnRules;
import com.mantodea.minecrpg.engine.turn.TurnSession;
import com.mantodea.minecrpg.engine.turn.TurnSessionProvider;
import com.mantodea.minecrpg.engine.turn.TurnSessionResettable;
import com.mantodea.minecrpg.engine.turn.TurnSessionStore;

import net.minecraft.server.MinecraftServer;

public final class CombatTurnService implements TurnSessionProvider, TurnSessionResettable {
    private static final ConcurrentHashMap<String, CombatSession<?>> COMBAT_SESSIONS = new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, String> PLAYER_COMBAT_SESSIONS = new ConcurrentHashMap<>();

    private CombatTurnService() {}

    public static void register() {
        TurnSessionStore.register(new CombatTurnService());
    }

    public static CombatSession<?> combatSession(String combatSessionId) {
        return combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);
    }

    public static void startCombat(MinecraftServer server, CombatSession<?> combatSession) {
        if (server == null || combatSession == null || !combatSession.isActive())
            return;

        COMBAT_SESSIONS.put(combatSession.id(), combatSession);

        for (var combatant : combatSession.order()) {
            try {
                var playerId = UUID.fromString(combatant.characterId());

                if (server.getPlayerList().getPlayer(playerId) != null)
                    PLAYER_COMBAT_SESSIONS.put(playerId, combatSession.id());
            } catch (IllegalArgumentException ignored) {
            }
        }

        combatSession.addFinishListener(() -> {
            if (COMBAT_SESSIONS.get(combatSession.id()) == combatSession)
                endCombat(combatSession.id());
        });
    }

    public static void endCombat(String combatSessionId) {
        if (combatSessionId == null)
            return;

        COMBAT_SESSIONS.remove(combatSessionId);
        PLAYER_COMBAT_SESSIONS.values().removeIf(id -> id.equals(combatSessionId));
    }

    public static double remainingMovement(UUID playerId) {
        var combatSessionId = playerId == null ? null : PLAYER_COMBAT_SESSIONS.get(playerId);
        return remainingMovement(combatSessionId, playerId == null ? null : playerId.toString());
    }

    public static double remainingMovement(String combatSessionId, String characterId) {
        var session = combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);

        if (session == null)
            return TurnRules.defaultMovement();

        var state = session.findParticipant(characterId);
        return state.isPresent() ? state.get().movementRemaining() : TurnRules.defaultMovement();
    }

    @Override
    public CombatSession<?> forPlayer(UUID playerId) {
        var combatSessionId = playerId == null ? null : PLAYER_COMBAT_SESSIONS.get(playerId);
        return combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);
    }

    @Override
    public CombatSession<?> forCharacter(String characterId) {
        if (characterId == null)
            return null;

        try {
            var session = forPlayer(UUID.fromString(characterId));

            if (session != null)
                return session;
        } catch (IllegalArgumentException ignored) {
        }

        for (var session : COMBAT_SESSIONS.values())
            if (session.findParticipant(characterId).isPresent())
                return session;

        return null;
    }

    @Override
    public boolean isActive() {
        return !COMBAT_SESSIONS.isEmpty();
    }

    @Override
    public List<TurnSession<?>> sessions() {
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
