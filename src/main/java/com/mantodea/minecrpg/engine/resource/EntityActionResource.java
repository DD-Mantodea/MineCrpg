package com.mantodea.minecrpg.engine.resource;

import java.util.Objects;

import com.mantodea.minecrpg.engine.action.ActionResource;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public final class EntityActionResource implements ActionResource {
    private final Entity entity;

    private final ResourceLocation id;

    public EntityActionResource(Entity entity, ResourceLocation id) {
        this.entity = Objects.requireNonNull(entity, "entity cannot be null");

        this.id = Objects.requireNonNull(id, "id cannot be null");
    }

    public Entity entity() {
        return entity;
    }

    public ResourceLocation id() {
        return id;
    }

    @Override
    public boolean canSpend(double amount) {
        if (!Double.isFinite(amount) || amount < 0.0)
            return false;

        return ResourceAccess.getCurrent(entity, id) >= amount;
    }

    @Override
    public boolean spend(double amount) {
        if (!canSpend(amount))
            return false;

        ResourceAccess.consume(entity, id, amount);

        return true;
    }

    @Override
    public void restore(double amount) {
        if (!Double.isFinite(amount) || amount < 0.0)
            throw new IllegalArgumentException("amount must be finite and non-negative");

        ResourceAccess.restore(entity, id, amount);
    }
}
