package com.mantodea.minecrpg.camera;

import java.util.Objects;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntityCameraTarget implements CameraTarget {
    private final Entity entity;

    public EntityCameraTarget(Entity entity) {
        this.entity = Objects.requireNonNull(entity);
    }

    @Override
    public Vec3 getPosition() {
        return entity.position().add(0.0, entity.getBbHeight() * 0.75, 0.0);
    }

    @Override
    public boolean isValid() {
        return !entity.isRemoved();
    }

    public Entity getEntity() {
        return entity;
    }
}
