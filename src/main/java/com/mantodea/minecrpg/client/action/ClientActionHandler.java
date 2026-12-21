package com.mantodea.minecrpg.client.action;

import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

public interface ClientActionHandler {
    void requestAttack(NpcEntity npc);

    void requestGroundAttack(ClientLevel level, Vec3 target);

    void requestEmptyAttack();
}
