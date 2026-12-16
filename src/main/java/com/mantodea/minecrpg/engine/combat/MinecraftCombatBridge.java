package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.List;

import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class MinecraftCombatBridge {
    private static final CombatService COMBAT_SERVICE = new CombatService();

    private static int nextEncounterId = 1;

    private MinecraftCombatBridge() {}

    public static boolean startEncounter(NpcEntity enemy, ServerPlayer player) {
        if (enemy == null || player == null)
            return false;

        var sessionId = "encounter-" + enemy.getStringUUID() + "-" + nextEncounterId++;

        var playerState = new CombatantState(
            player.getStringUUID(),
            CombatSide.PARTY,
            0,
            maxHp(player),
            ac(player),
            1,
            1,
            0
        );

        var enemyState = new CombatantState(
            enemy.getStringUUID(),
            CombatSide.ENEMY,
            0,
            maxHp(enemy),
            ac(enemy),
            1,
            1,
            0
        );

        var participants = new ArrayList<CombatantState>();

        participants.add(playerState);

        participants.add(enemyState);

        try {
            var session = COMBAT_SERVICE.start(new CombatStartRequest(
                sessionId,
                CombatTriggerSource.NPC_ALERT,
                participants
            ));

            player.sendSystemMessage(Component.literal("Combat started: " + session.id()));

            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public static int activeSessionCount() {
        return COMBAT_SERVICE.activeSessionCount();
    }

    public static void finishAllSessions() {
        for (var session : new ArrayList<>(COMBAT_SERVICE.activeSessions()))
            COMBAT_SERVICE.finish(session.id());
    }

    private static int maxHp(net.minecraft.world.entity.LivingEntity entity) {
        return Math.max(1, (int) Math.ceil(entity.getAttributeValue(Attributes.MAX_HEALTH)));
    }

    private static int ac(net.minecraft.world.entity.LivingEntity entity) {
        return 9 + (int) Math.floor(entity.getAttributeValue(Attributes.ARMOR));
    }
}
