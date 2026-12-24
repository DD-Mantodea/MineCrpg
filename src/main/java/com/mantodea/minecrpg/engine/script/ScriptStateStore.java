package com.mantodea.minecrpg.engine.script;

import java.util.HashMap;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;

public final class ScriptStateStore {
    private static final HashMap<UUID, CompoundTag> STATES = new HashMap<>();

    private ScriptStateStore() {}

    public static CompoundTag state(UUID entityGuid) {
        if (entityGuid == null)
            return new CompoundTag();

        return STATES.computeIfAbsent(entityGuid, ignored -> new CompoundTag());
    }

    public static void restore(UUID entityGuid, CompoundTag state) {
        if (entityGuid == null || state == null)
            return;

        STATES.put(entityGuid, state.copy());
    }

    public static CompoundTag copy(UUID entityGuid) {
        var state = entityGuid == null ? null : STATES.get(entityGuid);
        return state == null ? new CompoundTag() : state.copy();
    }

    public static void unregister(UUID entityGuid) {
        if (entityGuid != null)
            STATES.remove(entityGuid);
    }

    public static void clear() {
        STATES.clear();
    }
}
