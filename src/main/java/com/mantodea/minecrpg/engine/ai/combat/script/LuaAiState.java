package com.mantodea.minecrpg.engine.ai.combat.script;

import net.minecraft.nbt.CompoundTag;

public final class LuaAiState {
    private final CompoundTag tag;

    public LuaAiState(CompoundTag tag) {
        this.tag = tag == null ? new CompoundTag() : tag;
    }

    public Object value(String key) {
        if (key == null || !tag.contains(key))
            return null;

        return switch (tag.getTagType(key)) {
            case 1 -> tag.getBoolean(key);
            case 3 -> tag.getInt(key);
            case 6 -> tag.getDouble(key);
            case 8 -> tag.getString(key);
            default -> tag.get(key).getAsString();
        };
    }

    public boolean contains(String key) {
        return key != null && tag.contains(key);
    }

    public void setString(String key, String value) {
        if (key != null && value != null)
            tag.putString(key, value);
    }

    public void setBoolean(String key, boolean value) {
        if (key != null)
            tag.putBoolean(key, value);
    }

    public void setNumber(String key, double value) {
        if (key != null)
            tag.putDouble(key, value);
    }

    public void remove(String key) {
        if (key != null)
            tag.remove(key);
    }
}
