package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.action.ClientActionHandler;
import com.mantodea.minecrpg.client.navigation.TurnMovementRules;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.inventory.ManagedInventoryService;


import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

public final class XTeamYClientActionHandler implements ClientActionHandler {
    @Override
    public void requestAttack(NpcEntity npc) {
        if (!TurnMovementRules.isLocalPlayerTurn())
            return;

        NpcAttackController.requestAttack(npc);
    }

    @Override
    public void requestGroundAttack(ClientLevel level, Vec3 target) {
        if (!TurnMovementRules.isLocalPlayerTurn())
            return;

        NpcAttackController.requestGroundAttack(level, target);
    }

    @Override
    public void requestEmptyAttack() {
        if (!TurnMovementRules.isLocalPlayerTurn())
            return;

        ActionNetwork.request(XTeamYActionDefinitions.NORMAL_ATTACK_ID, -1, 0);
    }
}
