package com.mantodea.minecrpg.engine.region;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class RegionTriggerState implements INBTSerializable<CompoundTag> {
    private static final String FIRED_ONCE_KEY = "fired_once";

    private final HashSet<UUID> firedOnce = new HashSet<>();

    public boolean isFiredOnce(UUID triggerId) {
        return firedOnce.contains(triggerId);
    }

    public void markFiredOnce(UUID triggerId) {
        firedOnce.add(triggerId);
    }

    public void clearFiredOnce(UUID triggerId) {
        firedOnce.remove(triggerId);
    }

    public void clear() {
        firedOnce.clear();
    }

    public Set<UUID> firedOnce() {
        return Set.copyOf(firedOnce);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        var tag = new CompoundTag();
        var list = new ListTag();

        for (var triggerId : firedOnce)
            list.add(StringTag.valueOf(triggerId.toString()));

        tag.put(FIRED_ONCE_KEY, list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        firedOnce.clear();

        var list = tag.getList(FIRED_ONCE_KEY, Tag.TAG_STRING);
        for (var i = 0; i < list.size(); i++) {
            var value = list.getString(i);
            if (value.startsWith("content:"))
                value = value.substring("content:".length());
            try {
                firedOnce.add(UUID.fromString(value));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }
}
