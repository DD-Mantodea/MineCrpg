package com.mantodea.minecrpg.engine.characterdata;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class CharacterDataDefinition {
    private final ResourceLocation id;

    private final String nameKey;

    private final String descriptionKey;

    private final CharacterDataType type;

    private final Object defaultValue;

    private final Set<String> requiredMods;

    private final Predicate<Entity> visibleWhen;

    private final Predicate<Entity> appliesTo;

    private final boolean syncable;

    private CharacterDataDefinition(Builder builder) {
        id = builder.id;
        nameKey = builder.nameKey;
        descriptionKey = builder.descriptionKey;
        type = builder.type;
        defaultValue = builder.defaultValue;
        requiredMods = Collections.unmodifiableSet(new LinkedHashSet<>(builder.requiredMods));
        visibleWhen = builder.visibleWhen;
        appliesTo = builder.appliesTo;
        syncable = builder.syncable;

        if (id == null)
            throw new IllegalArgumentException("character data id is required");
        if (nameKey == null || nameKey.isBlank())
            throw new IllegalArgumentException("character data name key is required");
        if (descriptionKey == null || descriptionKey.isBlank())
            throw new IllegalArgumentException("character data description key is required");
        if (type == null)
            throw new IllegalArgumentException("character data type is required");
        if (visibleWhen == null || appliesTo == null)
            throw new IllegalArgumentException("character data predicates are required");

        validateValue(type, defaultValue);
    }

    public ResourceLocation id() {
        return id;
    }

    public String nameKey() {
        return nameKey;
    }

    public String descriptionKey() {
        return descriptionKey;
    }

    public CharacterDataType type() {
        return type;
    }

    public Object defaultValue() {
        return defaultValue;
    }

    public Set<String> requiredMods() {
        return requiredMods;
    }

    public Predicate<Entity> visibleWhen() {
        return visibleWhen;
    }

    public Predicate<Entity> appliesTo() {
        return appliesTo;
    }

    public boolean syncable() {
        return syncable;
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public static void validateValue(CharacterDataType type, Object value) {
        if (type == CharacterDataType.NUMBER || type == CharacterDataType.PERCENT) {
            if (!(value instanceof Number))
                throw new IllegalArgumentException("numeric character data requires a Number value");
        } else if (type == CharacterDataType.TEXT || type == CharacterDataType.LOCALIZED_TEXT) {
            if (!(value instanceof String))
                throw new IllegalArgumentException("text character data requires a String value");
        }
    }

    public static final class Builder {
        private final ResourceLocation id;

        private String nameKey;

        private String descriptionKey;

        private CharacterDataType type;

        private Object defaultValue;

        private final Set<String> requiredMods = new LinkedHashSet<>();

        private Predicate<Entity> visibleWhen = entity -> true;

        private Predicate<Entity> appliesTo = entity -> true;

        private boolean syncable;

        private Builder(ResourceLocation id) {
            this.id = id;
        }

        public Builder nameKey(String nameKey) {
            this.nameKey = nameKey;
            return this;
        }

        public Builder descriptionKey(String descriptionKey) {
            this.descriptionKey = descriptionKey;
            return this;
        }

        public Builder type(CharacterDataType type) {
            this.type = type;
            return this;
        }

        public Builder defaultValue(Object defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder requiredMods(String... mods) {
            requiredMods.clear();

            if (mods != null)
                requiredMods.addAll(Arrays.asList(mods));

            return this;
        }

        public Builder visibleWhen(Predicate<Entity> visibleWhen) {
            this.visibleWhen = visibleWhen;
            return this;
        }

        public Builder appliesTo(Predicate<Entity> appliesTo) {
            this.appliesTo = appliesTo;
            return this;
        }

        public Builder syncable(boolean syncable) {
            this.syncable = syncable;
            return this;
        }

        public CharacterDataDefinition build() {
            return new CharacterDataDefinition(this);
        }
    }
}
