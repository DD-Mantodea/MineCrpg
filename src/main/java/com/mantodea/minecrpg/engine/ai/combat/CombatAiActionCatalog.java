package com.mantodea.minecrpg.engine.ai.combat;

import java.util.List;

public interface CombatAiActionCatalog {
    List<CombatActionRuntime> actions(NpcCombatContext context);
}
