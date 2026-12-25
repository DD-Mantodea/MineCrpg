package com.mantodea.minecrpg.engine.ai.combat;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.combat.CombatSessionStore;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class NpcCombatAiDriver {
    private static final ConcurrentHashMap<String, Boolean> PREPARED = new ConcurrentHashMap<>();

    private NpcCombatAiDriver() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;

        var server = event.getServer();

        for (var session : CombatSessionStore.activeSessions()) {
            if (!session.isActive())
                continue;

            prepareSession(server, session);

            for (var actorId : session.currentParticipantIds()) {
                var npc = findNpc(server, actorId);

                if (npc == null)
                    continue;

                if (!session.canActNow(actorId))
                    continue;

                var ai = npc.getCombatAi();
                var context = new CombatNpcContext(npc, session);

                if (!ai.active() || ai.turnDone())
                    ai.beginTurn(context);

                ai.tick(context);

                if (ai.turnDone())
                    session.endTurn(actorId);
            }
        }
    }

    private static void prepareSession(MinecraftServer server, CombatSession<?> session) {
        if (PREPARED.putIfAbsent(session.id(), Boolean.TRUE) != null)
            return;

        for (var combatant : session.order()) {
            var npc = findNpc(server, combatant.characterId());

            if (npc != null)
                npc.getAiMind().beginCombat();
        }

        session.addFinishListener(() -> {
            for (var combatant : session.order()) {
                var npc = findNpc(server, combatant.characterId());

                if (npc == null)
                    continue;

                npc.getAiMind().endCombat(new CombatNpcContext(npc, session));
            }

            PREPARED.remove(session.id());
        });
    }

    private static NpcEntity findNpc(MinecraftServer server, String id) {
        if (server == null || id == null)
            return null;

        try {
            var uuid = UUID.fromString(id);

            for (var level : server.getAllLevels()) {
                var entity = level.getEntities().get(uuid);

                if (entity instanceof NpcEntity npc)
                    return npc;
            }
        } catch (IllegalArgumentException ignored) {
        }

        return null;
    }
}
