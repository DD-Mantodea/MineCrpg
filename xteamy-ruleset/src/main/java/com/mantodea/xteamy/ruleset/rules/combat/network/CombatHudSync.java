package com.mantodea.xteamy.ruleset.rules.combat.network;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.HashSet;
import java.util.UUID;

import com.google.gson.Gson;
import com.mantodea.minecrpg.engine.turn.TurnModeService;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.turn.TurnRules;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudEntry;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudSnapshot;
import com.mantodea.xteamy.ruleset.rules.combat.CombatTurnService;
import com.mantodea.xteamy.ruleset.rules.combat.CombatViewFactory;
import com.mantodea.xteamy.ruleset.rules.combat.XTeamYCombatController;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class CombatHudSync {
    private static final Gson GSON = new Gson();

    private static final int SYNC_INTERVAL_TICKS = 1;

    private static int tickCounter;

    private static final Map<UUID, String> LAST_SENT = new ConcurrentHashMap<>();

    private CombatHudSync() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter % SYNC_INTERVAL_TICKS != 0)
            return;

        var server = event.getServer();

        for (var player : server.getPlayerList().getPlayers()) {
            var snapshot = captureFor(server, player);
            var json = GSON.toJson(snapshot);

            if (json.equals(LAST_SENT.get(player.getUUID())))
                continue;

            LAST_SENT.put(player.getUUID(), json);
            PacketDistributor.sendToPlayer(player, new CombatHudPayload(json));
        }
    }

    public static void clearAll() {
        LAST_SENT.clear();
        tickCounter = 0;
    }

    private static CombatHudSnapshot captureFor(MinecraftServer server, ServerPlayer player) {
        var session = XTeamYCombatController.findActiveSessionFor(player);

        if (session == null)
            return captureStandalone(server, player);

        var view = CombatViewFactory.snapshot(session);
        var currentIds = new HashSet<>(view.currentGroup());
        var entries = new ArrayList<CombatHudEntry>();

        for (var combatant : view.order()) {
            entries.add(new CombatHudEntry(
                combatant.id(),
                nameFor(server, combatant.id(), combatant.dying()),
                combatant.side().name(),
                combatant.hp(),
                combatant.maxHp(),
                combatant.dying(),
                currentIds.contains(combatant.id()),
                0,
                combatant.majorActions(),
                combatant.minorActions()
            ));
            entries.get(entries.size() - 1).movementRemaining =
                CombatTurnService.remainingMovement(session.id(), combatant.id());
        }

        var snapshot = new CombatHudSnapshot(view.sessionId(), view.round(), view.active(), entries);
        snapshot.turnModeActive = true;
        return snapshot;
    }

    private static CombatHudSnapshot captureStandalone(MinecraftServer server, ServerPlayer viewer) {
        var inactive = CombatHudSnapshot.inactive();
        var session = TurnModeService.sessionFor(viewer);
        inactive.turnModeActive = session != null;
        inactive.turnCooldownTicks = TurnModeService.remainingCooldownTicks(server, viewer.getUUID());
        inactive.turnCooldownTotalTicks = TurnRules.exitCooldownTicks();

        if (session == null)
            return inactive;

        inactive.sessionId = session.id();
        inactive.round = session.round();
        var currentIds = new HashSet<>(session.currentParticipantIds());

        for (var participantId : session.participantIds()) {
            if ("world".equals(participantId)) {
                inactive.order.add(new CombatHudEntry(
                    "world",
                    "",
                    "WORLD",
                    0,
                    0,
                    false,
                    currentIds.contains("world"),
                    0,
                    0,
                    0
                ));
                continue;
            }

            try {
                var uuid = UUID.fromString(participantId);
                var player = server.getPlayerList().getPlayer(uuid);

                if (player == null)
                    continue;

                var state = session.findParticipant(participantId).orElseThrow();

                inactive.order.add(new CombatHudEntry(
                    participantId,
                    player.getGameProfile().getName(),
                    "PARTY",
                    (int) player.getHealth(),
                    (int) player.getMaxHealth(),
                    false,
                    currentIds.contains(participantId),
                    (int) Math.floor(state.movementRemaining()),
                    state.majorActions(),
                    state.minorActions()
                ));
                inactive.order.get(inactive.order.size() - 1).movementRemaining = state.movementRemaining();
            } catch (IllegalArgumentException ignored) {
            }
        }

        return inactive;
    }

    private static String nameFor(MinecraftServer server, String id, boolean dying) {
        try {
            var uuid = UUID.fromString(id);
            var player = server.getPlayerList().getPlayer(uuid);

            if (player != null)
                return player.getGameProfile().getName();

            for (var level : server.getAllLevels()) {
                var entity = level.getEntities().get(uuid);

                if (entity == null)
                    continue;

                if (entity.hasCustomName())
                    return entity.getCustomName().getString();

                if (entity instanceof NpcEntity npc)
                    return npc.combatDisplayName(dying);

                return entity.getName().getString();
            }
        } catch (IllegalArgumentException ignored) {
        }

        return id.length() <= 8 ? id : id.substring(0, 8);
    }


}
