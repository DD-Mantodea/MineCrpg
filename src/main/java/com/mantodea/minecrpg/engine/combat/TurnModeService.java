package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.mantodea.minecrpg.engine.turn.TurnGroup;
import com.mantodea.minecrpg.engine.turn.TurnGroupMode;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnRules;
import com.mantodea.minecrpg.engine.turn.TurnSession;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class TurnModeService {
    private static final AtomicInteger NEXT_ID = new AtomicInteger();

    private static final ConcurrentHashMap<String, TurnSession> LOCAL_SESSIONS =
        new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, String> PLAYER_LOCAL_SESSIONS =
        new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<String, TurnSession> COMBAT_SESSIONS =
        new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, String> PLAYER_COMBAT_SESSIONS =
        new ConcurrentHashMap<>();

    private static final ConcurrentHashMap<UUID, Long> PLAYER_COOLDOWN_END_TICKS =
        new ConcurrentHashMap<>();

    private TurnModeService() {}

    public static boolean isActive() {
        return !LOCAL_SESSIONS.isEmpty() || !COMBAT_SESSIONS.isEmpty();
    }

    public static boolean isStandaloneActive() {
        return !LOCAL_SESSIONS.isEmpty();
    }

    public static TurnSession combatSession(String combatSessionId) {
        return combatSessionId == null ? null : COMBAT_SESSIONS.get(combatSessionId);
    }

    public static TurnSession sessionFor(ServerPlayer player) {
        return player == null ? null : sessionForPlayer(player.getUUID());
    }

    public static void enterTurnMode(ServerPlayer player) {
        if (player == null)
            return;

        if (sessionForPlayer(player.getUUID()) != null)
            return;

        var server = player.server;
        var center = player.position();
        var participants = new LinkedHashMap<String, TurnParticipantState>();
        var playerIds = new ArrayList<String>();

        for (var candidate : server.getPlayerList().getPlayers()) {
            var localRadius = TurnRules.localTurnRadius();

            if (candidate != player && candidate.distanceToSqr(center) > localRadius * localRadius)
                continue;

            var id = candidate.getStringUUID();
            participants.put(id, new TurnParticipantState(
                id,
                TurnRules.defaultMovement(),
                TurnRules.baseMajorActions(),
                TurnRules.baseMinorActions()
            ));
            playerIds.add(id);
        }

        var worldId = "world";
        participants.put(worldId, new TurnParticipantState(worldId, 0.0, 0, 0));

        var groups = new ArrayList<TurnGroup>();

        if (!playerIds.isEmpty())
            groups.add(new TurnGroup("party", TurnGroupMode.FREE_ORDER, playerIds));

        groups.add(new TurnGroup("world", TurnGroupMode.WORLD, List.of(worldId)));

        var session = new TurnSession(
            "local-" + NEXT_ID.incrementAndGet(),
            groups,
            participants
        );
        session.start();

        LOCAL_SESSIONS.put(session.id(), session);

        for (var id : playerIds) {
            var uuid = UUID.fromString(id);
            PLAYER_LOCAL_SESSIONS.put(uuid, session.id());
            PLAYER_COOLDOWN_END_TICKS.remove(uuid);
        }
    }

    public static void startCombat(MinecraftServer server, CombatSession combatSession) {
        if (combatSession == null || !combatSession.isActive())
            return;

        var participants = new LinkedHashMap<String, TurnParticipantState>();
        var groups = new ArrayList<List<String>>();
        CombatSide lastSide = null;

        for (var combatant : combatSession.order()) {
            participants.put(
                combatant.id(),
                new TurnParticipantState(
                    combatant.id(),
                    TurnRules.defaultMovement(),
                    TurnRules.baseMajorActions(),
                    TurnRules.baseMinorActions()
                )
            );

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
            "combat-" + combatSession.id() + "-" + NEXT_ID.incrementAndGet(),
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

    public static void exitTurnMode(ServerPlayer player) {
        if (player == null)
            return;

        var sessionId = PLAYER_LOCAL_SESSIONS.get(player.getUUID());

        if (sessionId == null)
            return;

        var session = LOCAL_SESSIONS.remove(sessionId);

        if (session == null)
            return;

        var endTick = (long) player.server.getTickCount() + TurnRules.exitCooldownTicks();

        for (var participantId : session.participantIds()) {
            try {
                var uuid = UUID.fromString(participantId);
                PLAYER_LOCAL_SESSIONS.remove(uuid, sessionId);
                PLAYER_COOLDOWN_END_TICKS.put(uuid, endTick);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public static int remainingCooldownTicks(MinecraftServer server, UUID playerId) {
        if (sessionForPlayer(playerId) != null)
            return 0;

        var end = PLAYER_COOLDOWN_END_TICKS.get(playerId);
        return end == null ? 0 : (int) Math.max(0L, end - server.getTickCount());
    }

    public static boolean isOnCooldown(MinecraftServer server, UUID playerId) {
        return remainingCooldownTicks(server, playerId) > 0;
    }

    public static int round() {
        return 0;
    }

    public static boolean endTurn(ServerPlayer player) {
        if (player == null)
            return false;

        var session = sessionForPlayer(player.getUUID());

        if (session == null)
            return false;

        var ended = session.endTurn(player.getStringUUID());

        if (ended && LOCAL_SESSIONS.containsValue(session) && session.isWorldTurn())
            scheduleWorldTurnEnd(player.server, session);

        return ended;
    }

    private static void scheduleWorldTurnEnd(MinecraftServer server, TurnSession currentSession) {
        ServerDelayedTasks.schedule(server, 20, () -> {
            if (LOCAL_SESSIONS.containsValue(currentSession) && currentSession.isWorldTurn()) {
                for (var participantId : currentSession.currentParticipantIds())
                    currentSession.endTurn(participantId);
            }
        });
    }

    public static boolean isCurrent(String characterId) {
        var session = sessionForCharacterId(characterId);
        return session != null && session.currentParticipantIds().contains(characterId);
    }

    public static boolean isWorldTurn() {
        for (var session : LOCAL_SESSIONS.values()) {
            if (session.isWorldTurn())
                return true;
        }

        return false;
    }

    public static ArrayList<String> currentParticipantIds() {
        var result = new ArrayList<String>();

        for (var session : LOCAL_SESSIONS.values())
            result.addAll(session.currentParticipantIds());

        return result;
    }

    public static void resetAll(Collection<? extends ServerPlayer> players) {
    }

    public static int majorActions(String characterId) {
        var session = sessionForCharacterId(characterId);

        if (session == null)
            return 1;

        var state = session.findParticipant(characterId);
        return state.isPresent() ? state.get().majorActions() : 1;
    }

    public static int minorActions(String characterId) {
        var session = sessionForCharacterId(characterId);

        if (session == null)
            return 1;

        var state = session.findParticipant(characterId);
        return state.isPresent() ? state.get().minorActions() : 1;
    }

    public static double remainingMovement(UUID id) {
        var session = sessionForPlayer(id);

        if (session != null) {
            var participant = session.findParticipant(id.toString());
            if (participant.isPresent())
                return participant.get().movementRemaining();
        }

        return TurnRules.defaultMovement();
    }

    public static double remainingMovement(String combatSessionId, String characterId) {
        var session = combatSessionId == null
            ? sessionForCharacterId(characterId)
            : COMBAT_SESSIONS.get(combatSessionId);

        if (session == null)
            return TurnRules.defaultMovement();

        var state = session.findParticipant(characterId);
        return state.isPresent() ? state.get().movementRemaining() : TurnRules.defaultMovement();
    }

    public static boolean spendMovement(UUID id, double cost) {
        if (cost < 0.0)
            return false;

        var session = sessionForPlayer(id);

        if (session == null)
            return false;

        var state = session.findParticipant(id.toString());
        return state.isPresent() && state.get().spendMovement(cost);
    }

    private static TurnSession sessionForPlayer(UUID id) {
        var combatSessionId = PLAYER_COMBAT_SESSIONS.get(id);

        if (combatSessionId != null) {
            var combatTurn = COMBAT_SESSIONS.get(combatSessionId);

            if (combatTurn != null)
                return combatTurn;
        }

        var localSessionId = PLAYER_LOCAL_SESSIONS.get(id);

        if (localSessionId != null) {
            var localTurn = LOCAL_SESSIONS.get(localSessionId);

            if (localTurn != null)
                return localTurn;
        }

        return null;
    }

    private static TurnSession sessionForCharacterId(String characterId) {
        if (characterId == null)
            return null;

        try {
            var playerSession = sessionForPlayer(UUID.fromString(characterId));
            if (playerSession != null)
                return playerSession;
        } catch (IllegalArgumentException ignored) {
        }

        for (var session : COMBAT_SESSIONS.values()) {
            if (session.findParticipant(characterId).isPresent())
                return session;
        }

        for (var session : LOCAL_SESSIONS.values()) {
            if (session.findParticipant(characterId).isPresent())
                return session;
        }

        return null;
    }
}
