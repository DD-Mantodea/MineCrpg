package com.mantodea.minecrpg.engine.ai.combat.script;

import org.luaj.vm2.LuaTable;

import net.minecraft.resources.ResourceLocation;

public record LuaCombatScript(
    ResourceLocation id,
    LuaTable table,
    CombatActionBindingResolver resolver
) {
    public LuaCombatScript {
        if (id == null || table == null || resolver == null)
            throw new IllegalArgumentException("lua combat script is incomplete");
    }
}
