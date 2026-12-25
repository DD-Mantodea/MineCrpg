package com.mantodea.minecrpg.engine.script;

import java.util.Objects;
import java.util.UUID;

import org.luaj.vm2.LuaValue;

public final class ScriptHandle {
    public enum Kind {
        ENTITY,
        TEMPLATE
    }

    private final Kind kind;
    private final UUID guid;

    private ScriptHandle(Kind kind, UUID guid) {
        this.kind = Objects.requireNonNull(kind, "kind cannot be null");
        this.guid = Objects.requireNonNull(guid, "guid cannot be null");
    }

    public static ScriptHandle entity(UUID entityGuid) {
        return new ScriptHandle(Kind.ENTITY, entityGuid);
    }

    public static ScriptHandle template(UUID templateGuid) {
        return new ScriptHandle(Kind.TEMPLATE, templateGuid);
    }

    public Kind kind() {
        return kind;
    }

    public UUID guid() {
        return guid;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ScriptHandle handle
            && kind == handle.kind
            && guid.equals(handle.guid);
    }

    @Override
    public int hashCode() {
        return 31 * kind.hashCode() + guid.hashCode();
    }

    public LuaValue toLua() {
        return LuaValue.userdataOf(this);
    }

    public static ScriptHandle from(LuaValue value, Kind expected) {
        if (value == null || !value.isuserdata())
            return null;

        var object = value.touserdata();

        if (!(object instanceof ScriptHandle handle) || handle.kind != expected)
            return null;

        return handle;
    }
}
