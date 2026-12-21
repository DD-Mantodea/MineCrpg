package com.mantodea.minecrpg.engine.characterdata;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.mantodea.minecrpg.engine.derived.DerivedStatAccess;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class CharacterDataAccess {
    @FunctionalInterface
    public interface Listener {
        void onChanged(Entity entity, ResourceLocation id);
    }

    private static final String STORAGE_KEY = "minecrpg_character_data";

    private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

    private CharacterDataAccess() {}

    public static void addListener(Listener listener) {
        if (listener != null && !LISTENERS.contains(listener))
            LISTENERS.add(listener);
    }

    public static void removeListener(Listener listener) {
        LISTENERS.remove(listener);
    }

    public static Object get(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        var tag = storage(entity);
        var key = definition.id().toString();

        if (!tag.contains(key))
            return definition.defaultValue();

        return readValue(definition, tag);
    }

    public static double getNumber(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);

        if (definition.type() != CharacterDataType.NUMBER
            && definition.type() != CharacterDataType.PERCENT)
            throw new IllegalArgumentException("character data is not numeric: " + id);

        var value = get(entity, id);
        return ((Number) value).doubleValue();
    }

    public static String getText(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);

        if (definition.type() != CharacterDataType.TEXT
            && definition.type() != CharacterDataType.LOCALIZED_TEXT)
            throw new IllegalArgumentException("character data is not text: " + id);

        return (String) get(entity, id);
    }

    public static void set(Entity entity, ResourceLocation id, Object value) {
        var definition = applicable(entity, id);
        CharacterDataDefinition.validateValue(definition.type(), value);
        var tag = storage(entity);
        var key = definition.id().toString();

        if (definition.type() == CharacterDataType.NUMBER
            || definition.type() == CharacterDataType.PERCENT) {
            tag.putDouble(key, ((Number) value).doubleValue());
        } else {
            tag.putString(key, (String) value);
        }

        for (var listener : LISTENERS)
            listener.onChanged(entity, id);

        if (entity instanceof LivingEntity living) {
            DerivedStatAccess.invalidate(living);
            CharacterDataSyncService.broadcastDerived(living);
        }

        CharacterDataSyncService.broadcastData(entity, id);
    }

    public static void reset(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        set(entity, id, definition.defaultValue());
    }

    public static boolean has(Entity entity, ResourceLocation id) {
        var definition = applicable(entity, id);
        return storage(entity).contains(definition.id().toString());
    }

    public static boolean isVisible(Entity entity, ResourceLocation id) {
        if (entity == null || id == null)
            return false;

        var definition = CharacterDataRegistry.get(id).orElse(null);

        if (definition == null)
            return false;

        return definition.visibleWhen().test(entity);
    }

    private static CharacterDataDefinition applicable(Entity entity, ResourceLocation id) {
        if (entity == null || id == null)
            throw new IllegalArgumentException("entity and character data id are required");

        var definition = CharacterDataRegistry.require(id);

        if (!definition.appliesTo().test(entity))
            throw new IllegalArgumentException("character data is not applicable to this entity: " + id);

        return definition;
    }

    private static CompoundTag storage(Entity entity) {
        var root = entity.getPersistentData();

        if (!root.contains(STORAGE_KEY, 10))
            root.put(STORAGE_KEY, new CompoundTag());

        return root.getCompound(STORAGE_KEY);
    }

    private static Object readValue(CharacterDataDefinition definition, CompoundTag tag) {
        var key = definition.id().toString();

        if (definition.type() == CharacterDataType.NUMBER
            || definition.type() == CharacterDataType.PERCENT)
            return tag.getDouble(key);

        return tag.getString(key);
    }
}
