package com.mantodea.minecrpg.engine.content;

import java.util.Objects;
import java.util.UUID;

import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;

public record RootTemplate(
    UUID guid,
    ResourceLocation type,
    UUID scriptGuid,
    JsonObject data
) {
    public RootTemplate {
        Objects.requireNonNull(guid, "guid cannot be null");
        Objects.requireNonNull(type, "type cannot be null");
    }

    public RootTemplate(UUID guid, ResourceLocation type, UUID scriptGuid) {
        this(guid, type, scriptGuid, new JsonObject());
    }

    public JsonObject data() {
        return data == null ? new JsonObject() : data;
    }
}
