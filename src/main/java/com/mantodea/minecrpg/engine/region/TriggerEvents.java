package com.mantodea.minecrpg.engine.region;

import java.util.UUID;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

public final class TriggerEvents {
    private TriggerEvents() {}

    public static final class TriggerEntered extends Event {
        private final UUID triggerId;
        private final UUID regionId;
        private final UUID entityId;
        private final ResourceLocation dimension;
        private final UUID triggerEntityGuid;
        private final UUID rootTemplateGuid;

        public TriggerEntered(
            UUID triggerId,
            UUID regionId,
            UUID entityId,
            ResourceLocation dimension
        ) {
            this(triggerId, regionId, entityId, dimension, null, null);
        }

        public TriggerEntered(
            UUID triggerId,
            UUID regionId,
            UUID entityId,
            ResourceLocation dimension,
            UUID triggerEntityGuid,
            UUID rootTemplateGuid
        ) {
            this.triggerId = triggerId;
            this.regionId = regionId;
            this.entityId = entityId;
            this.dimension = dimension;
            this.triggerEntityGuid = triggerEntityGuid;
            this.rootTemplateGuid = rootTemplateGuid;
        }

        public UUID triggerId() {
            return triggerId;
        }

        public UUID regionId() {
            return regionId;
        }

        public UUID entityId() {
            return entityId;
        }

        public ResourceLocation dimension() {
            return dimension;
        }

        public UUID triggerEntityGuid() {
            return triggerEntityGuid;
        }

        public UUID rootTemplateGuid() {
            return rootTemplateGuid;
        }
    }

    public static final class TriggerLeft extends Event {
        private final UUID triggerId;
        private final UUID regionId;
        private final UUID entityId;
        private final ResourceLocation dimension;
        private final UUID triggerEntityGuid;
        private final UUID rootTemplateGuid;

        public TriggerLeft(
            UUID triggerId,
            UUID regionId,
            UUID entityId,
            ResourceLocation dimension
        ) {
            this(triggerId, regionId, entityId, dimension, null, null);
        }

        public TriggerLeft(
            UUID triggerId,
            UUID regionId,
            UUID entityId,
            ResourceLocation dimension,
            UUID triggerEntityGuid,
            UUID rootTemplateGuid
        ) {
            this.triggerId = triggerId;
            this.regionId = regionId;
            this.entityId = entityId;
            this.dimension = dimension;
            this.triggerEntityGuid = triggerEntityGuid;
            this.rootTemplateGuid = rootTemplateGuid;
        }

        public UUID triggerId() {
            return triggerId;
        }

        public UUID regionId() {
            return regionId;
        }

        public UUID entityId() {
            return entityId;
        }

        public ResourceLocation dimension() {
            return dimension;
        }

        public UUID triggerEntityGuid() {
            return triggerEntityGuid;
        }

        public UUID rootTemplateGuid() {
            return rootTemplateGuid;
        }
    }
}
