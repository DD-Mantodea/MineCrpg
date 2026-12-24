package com.mantodea.minecrpg.engine.script;

import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;

@FunctionalInterface
public interface ScriptAction {
    LuaValue invoke(ScriptActionContext context, Varargs args);
}
