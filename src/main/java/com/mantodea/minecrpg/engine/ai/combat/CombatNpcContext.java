package com.mantodea.minecrpg.engine.ai.combat;

import com.mantodea.minecrpg.engine.combat.CombatSession;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

public final class CombatNpcContext implements NpcCombatContext {
    private final NpcEntity npc;

    private final CombatSession<?> session;

    public CombatNpcContext(NpcEntity npc, CombatSession<?> session) {
        if (npc == null || session == null)
            throw new IllegalArgumentException("npc and combat session are required");

        this.npc = npc;
        this.session = session;
    }

    @Override
    public NpcEntity npc() {
        return npc;
    }

    @Override
    public CombatSession<?> battle() {
        return session;
    }
}
