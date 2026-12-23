package com.mantodea.minecrpg.engine.ai.combat;

import java.util.UUID;

import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.world.phys.Vec3;

public interface NpcCombatContext {
    NpcEntity npc();

    CombatSession<?> battle();

    default UUID actorId() {
        return npc().getUUID();
    }

    default Vec3 actorPosition() {
        return npc().position();
    }

    default void stopNavigation() {
        npc().getNavigation().stop();
    }

    default void moveTo(Vec3 destination) {
        npc().getNavigation().moveTo(destination.x, destination.y, destination.z, 1.0D);
    }
}
