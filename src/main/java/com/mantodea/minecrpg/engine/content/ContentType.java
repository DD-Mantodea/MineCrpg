package com.mantodea.minecrpg.engine.content;

import java.util.Objects;
import java.util.function.Function;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

public final class ContentType<T> {
    private final ResourceLocation id;

    private final String directory;

    private final Function<JsonObject, T> parser;

    public ContentType(ResourceLocation id, String directory, Function<JsonObject, T> parser) {
        this.id = Objects.requireNonNull(id, "id cannot be null");

        if (directory == null || directory.isBlank())
            throw new IllegalArgumentException("directory cannot be blank");

        this.directory = directory;

        this.parser = Objects.requireNonNull(parser, "parser cannot be null");
    }

    public ResourceLocation id() {
        return id;
    }

    public String directory() {
        return directory;
    }

    public Function<JsonObject, T> parser() {
        return parser;
    }
}
