package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.UUID;
import java.util.UUID;

import com.google.gson.Gson;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class CombatHudSync {
    private static final Gson GSON = new Gson();

    private static final int SYNC_INTERVAL_TICKS = 1;

    private static int tickCounter;

    private static String lastLoggedSignature = "";

    private CombatHudSync() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        if (++tickCounter % SYNC_INTERVAL_TICKS != 0)
            return;

        var snapshot = capture(event.getServer());

        logChanges(snapshot);

        PacketDistributor.sendToAllPlayers(new CombatHudPayload(GSON.toJson(snapshot)));
    }

    private static CombatHudSnapshot capture(MinecraftServer server) {
        var session = MinecraftCombatBridge.firstActiveSession();

        if (session == null) {
            var inactive = CombatHudSnapshot.inactive();
            inactive.turnModeActive = TurnModeService.isActive();

            if (inactive.turnModeActive) {
                for (var player : server.getPlayerList().getPlayers()) {
                    var entry = new CombatHudEntry(
                        player.getStringUUID(),
                        player.getGameProfile().getName(),
                        "PARTY",
                        (int) player.getHealth(),
                        (int) player.getMaxHealth(),
                        false,
                        true,
                        (int) Math.floor(TurnModeService.remainingMovement(player.getUUID())),
                        1,
                        1
                    );
                    entry.movementRemaining = TurnModeService.remainingMovement(player.getUUID());
                    inactive.order.add(entry);
                }
            }

            return inactive;
        }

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
            entries.get(entries.size() - 1).movementRemaining = movementFor(server, combatant.id());
        }

        var snapshot = new CombatHudSnapshot(view.sessionId(), view.round(), view.active(), entries);
        snapshot.turnModeActive = true;
        return snapshot;
    }

    private static double movementFor(MinecraftServer server, String id) {
        try {
            var uuid = UUID.fromString(id);
            var player = server.getPlayerList().getPlayer(uuid);

            if (player != null)
                return TurnModeService.remainingMovement(uuid);
        } catch (IllegalArgumentException ignored) {
        }

        return TurnModeService.BASE_MOVEMENT;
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

    private static void logChanges(CombatHudSnapshot snapshot) {
        var signature = GSON.toJson(snapshot);

        if (signature.equals(lastLoggedSignature))
            return;

        lastLoggedSignature = signature;
    }
}
