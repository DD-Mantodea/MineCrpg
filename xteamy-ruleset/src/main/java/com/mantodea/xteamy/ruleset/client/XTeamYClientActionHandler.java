package com.mantodea.xteamy.ruleset.client;

import com.mantodea.minecrpg.client.action.ClientActionHandler;
import com.mantodea.xteamy.ruleset.rules.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.inventory.ManagedInventoryService;
import com.mantodea.xteamy.ruleset.rules.combat.NpcAttackController;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

public final class XTeamYClientActionHandler implements ClientActionHandler {
    @Override
    public void requestAttack(NpcEntity npc) {
        NpcAttackController.requestAttack(npc);
    }

    @Override
    public void requestGroundAttack(ClientLevel level, Vec3 target) {
        NpcAttackController.requestGroundAttack(level, target);
    }

    @Override
    public void requestEmptyAttack() {
        ActionNetwork.request(ActionDefinitions.NORMAL_ATTACK_ID, -1, 0);
    }
}
