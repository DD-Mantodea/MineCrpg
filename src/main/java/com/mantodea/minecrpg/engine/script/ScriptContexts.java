package com.mantodea.minecrpg.engine.script;

import org.luaj.vm2.LuaTable;
import org.luaj.vm2.LuaValue;
import org.luaj.vm2.Varargs;
import org.luaj.vm2.lib.VarArgFunction;

import com.mantodea.minecrpg.engine.content.ContentCatalog;

public final class ScriptContexts {
    private ScriptContexts() {}

    public static void installLookup(LuaTable table) {
        table.set("template", new VarArgFunction() {
            @Override
            public Varargs invoke(Varargs args) {
                var name = args.arg(1).optjstring("");
                var template = ContentCatalog.templateByName(name).orElse(null);
                return template == null ? LuaValue.NIL : ScriptHandle.template(template.guid()).toLua();
            }
        });
    }

    public static void installActions(LuaTable table, ScriptActionContext context) {
        for (var entry : ScriptActions.all().entrySet()) {
            table.set(entry.getKey(), new VarArgFunction() {
                @Override
                public Varargs invoke(Varargs args) {
                    return ScriptActions.invoke(entry.getKey(), context, args);
                }
            });
        }
    }
}
