package com.mantodea.minecrpg.engine.ai;

import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public final class AiMemoryKey<T> {
    private final ResourceLocation id;

    private final T defaultValue;

    private final boolean persistent;

    public AiMemoryKey(ResourceLocation id, T defaultValue, boolean persistent) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.defaultValue = defaultValue;
        this.persistent = persistent;
    }

    public static <T> AiMemoryKey<T> of(String path, T defaultValue) {
        return new AiMemoryKey<>(ResourceLocation.fromNamespaceAndPath("minecrpg", path), defaultValue, false);
    }

    public static <T> AiMemoryKey<T> persistent(String path, T defaultValue) {
        return new AiMemoryKey<>(ResourceLocation.fromNamespaceAndPath("minecrpg", path), defaultValue, true);
    }

    public ResourceLocation id() {
        return id;
    }

    public T defaultValue() {
        return defaultValue;
    }

    public boolean persistent() {
        return persistent;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof AiMemoryKey<?> key && id.equals(key.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return id.toString();
    }
}
