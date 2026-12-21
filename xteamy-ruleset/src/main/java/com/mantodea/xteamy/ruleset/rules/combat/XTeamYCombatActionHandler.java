package com.mantodea.xteamy.ruleset.rules.combat;

import com.mantodea.xteamy.ruleset.rules.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionRequestHandler;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class XTeamYCombatActionHandler implements ActionRequestHandler {
    @Override
    public void handleAction(ServerPlayer player, ResourceLocation actionId, int targetEntityId, int pathId) {
        if (!ActionDefinitions.NORMAL_ATTACK_ID.equals(actionId))
            return;

        if (targetEntityId == -1) {
            MinecraftCombatBridge.executeEmptyAttack(player);
            return;
        }

        var entity = player.level().getEntity(targetEntityId);

        if (entity instanceof NpcEntity npc && npc.isAlive())
            MinecraftCombatBridge.requestNormalAttack(player, npc, pathId);
    }

    @Override
    public boolean isTurnLocked(ServerPlayer player) {
        return MinecraftCombatBridge.isPlayerInCombat(player);
    }

    @Override
    public boolean endTurnOverride(ServerPlayer player) {
        if (!MinecraftCombatBridge.isPlayerInCombat(player))
            return false;

        MinecraftCombatBridge.endCombatTurn(player);
        return true;
    }
}
