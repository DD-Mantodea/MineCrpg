package com.mantodea.minecrpg.engine.ai.combat.script;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

public final class LuaAiStateStore {
    private static final Map<UUID, CompoundTag> STATES = new HashMap<>();

    private LuaAiStateStore() {}

    public static LuaAiState state(UUID entityId, ResourceLocation profileId) {
        if (entityId == null || profileId == null)
            return new LuaAiState(new CompoundTag());

        var root = STATES.computeIfAbsent(entityId, ignored -> new CompoundTag());
        var key = profileId.toString();
        var state = root.getCompound(key);

        if (!root.contains(key))
            root.put(key, state);

        return new LuaAiState(state);
    }

    public static void write(UUID entityId, CompoundTag target) {
        if (entityId == null || target == null)
            return;

        var state = STATES.get(entityId);

        if (state != null)
            target.put("LuaAiState", state.copy());
    }

    public static void read(UUID entityId, CompoundTag target) {
        if (entityId == null || target == null)
            return;

        if (target.contains("LuaAiState"))
            STATES.put(entityId, target.getCompound("LuaAiState").copy());
    }

    public static void clearAll() {
        STATES.clear();
    }
}
