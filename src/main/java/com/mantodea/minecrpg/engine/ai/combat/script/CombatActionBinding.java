package com.mantodea.minecrpg.engine.ai.combat.script;

import com.mantodea.minecrpg.engine.ai.combat.CombatActionDescriptor;
import com.mantodea.minecrpg.engine.ai.combat.CombatActionRuntime;

public record CombatActionBinding(
    CombatActionDescriptor descriptor,
    CombatActionRuntime runtime
) {
    public CombatActionBinding {
        if (descriptor == null || runtime == null)
            throw new IllegalArgumentException("combat action binding is incomplete");
    }
}
