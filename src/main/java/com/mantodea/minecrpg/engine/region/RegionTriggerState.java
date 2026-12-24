package com.mantodea.minecrpg.engine.region;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.util.INBTSerializable;

public final class RegionTriggerState implements INBTSerializable<CompoundTag> {
    private static final String FIRED_ONCE_KEY = "fired_once";

    private final HashSet<ResourceLocation> firedOnce = new HashSet<>();

    public boolean isFiredOnce(ResourceLocation triggerId) {
        return firedOnce.contains(triggerId);
    }

    public void markFiredOnce(ResourceLocation triggerId) {
        firedOnce.add(triggerId);
    }

    public void clearFiredOnce(ResourceLocation triggerId) {
        firedOnce.remove(triggerId);
    }

    public void clear() {
        firedOnce.clear();
    }

    public Set<ResourceLocation> firedOnce() {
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
            var triggerId = ResourceLocation.tryParse(list.getString(i));

            if (triggerId != null)
                firedOnce.add(triggerId);
        }
    }
}
