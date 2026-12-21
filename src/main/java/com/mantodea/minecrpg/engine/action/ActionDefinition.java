package com.mantodea.minecrpg.engine.action;

import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public class ActionDefinition {
    private final ResourceLocation id;

    private final ResourceLocation parentId;

    private final String icon;

    private final ResourceLocation animation;

    private final Integer hitTick;

    public ActionDefinition(
        ResourceLocation id,
        ResourceLocation parentId,
        String icon,
        ResourceLocation animation,
        Integer hitTick
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.parentId = parentId;
        this.icon = icon;
        this.animation = animation;
        this.hitTick = hitTick;
    }

    public ResourceLocation id() {
        return id;
    }

    public ResourceLocation parentId() {
        return parentId;
    }

    public String icon() {
        return icon;
    }

    public ResourceLocation animation() {
        return animation;
    }

    public Integer hitTick() {
        return hitTick;
    }
}
