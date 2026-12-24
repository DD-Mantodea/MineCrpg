package com.mantodea.minecrpg.engine.script;

import java.util.LinkedHashMap;
import java.util.Map;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

import com.mantodea.minecrpg.MineCrpg;

public final class ScriptActions {
    private static final LinkedHashMap<String, ScriptAction> ACTIONS = new LinkedHashMap<>();

    private ScriptActions() {}

    public static void register(String name, ScriptAction action) {
        if (name == null || name.isBlank() || action == null)
            throw new IllegalArgumentException("script action name and handler are required");

        var previous = ACTIONS.putIfAbsent(name, action);

        if (previous != null)
            throw new IllegalArgumentException("script action already registered: " + name);
    }

    public static LuaValue invoke(String name, ScriptActionContext context, Varargs args) {
        var action = ACTIONS.get(name);

        if (action == null)
            return LuaValue.FALSE;

        try {
            return action.invoke(context, args);
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Script action {} failed", name, exception);
            return LuaValue.FALSE;
        }
    }

    public static Map<String, ScriptAction> all() {
        return Map.copyOf(ACTIONS);
    }

    public static void clear() {
        ACTIONS.clear();
    }
}
