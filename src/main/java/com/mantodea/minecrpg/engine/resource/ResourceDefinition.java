package com.mantodea.minecrpg.engine.resource;

import java.util.function.Predicate;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public record ResourceDefinition(
    ResourceLocation id,
    String nameKey,
    String descriptionKey,
    double defaultValue,
    ValueProvider maxProvider,
    boolean allowNegative,
    boolean syncable,
    Predicate<LivingEntity> appliesTo,
    ResourceBehavior behavior
) {
    public ResourceDefinition {
        if (id == null)
            throw new IllegalArgumentException("resource id is required");
        if (nameKey == null || nameKey.isBlank())
            throw new IllegalArgumentException("resource name key is required");
        if (descriptionKey == null || descriptionKey.isBlank())
            throw new IllegalArgumentException("resource description key is required");
        if (Double.isNaN(defaultValue) || Double.isInfinite(defaultValue))
            throw new IllegalArgumentException("resource default value must be finite");
        if (maxProvider == null)
            throw new IllegalArgumentException("resource max provider is required");
        if (appliesTo == null)
            throw new IllegalArgumentException("resource entity predicate is required");
        if (behavior == null)
            throw new IllegalArgumentException("resource behavior is required");
        if (!allowNegative && defaultValue < 0.0)
            throw new IllegalArgumentException("negative resource default is disabled");
    }

    public double minValue() {
        return allowNegative ? -Double.MAX_VALUE : 0.0;
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final ResourceLocation id;

        private String nameKey;

        private String descriptionKey;

        private double defaultValue;

        private ValueProvider maxProvider;

        private boolean allowNegative;

        private boolean syncable;

        private Predicate<LivingEntity> appliesTo = entity -> true;

        private ResourceBehavior behavior = new ResourceBehavior() {};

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

        public Builder defaultValue(double defaultValue) {
            this.defaultValue = defaultValue;
            return this;
        }

        public Builder maxProvider(ValueProvider maxProvider) {
            this.maxProvider = maxProvider;
            return this;
        }

        public Builder fixedMax(double maxValue) {
            return maxProvider(new FixedValueProvider(maxValue));
        }

        public Builder allowNegative(boolean allowNegative) {
            this.allowNegative = allowNegative;
            return this;
        }

        public Builder syncable(boolean syncable) {
            this.syncable = syncable;
            return this;
        }

        public Builder appliesTo(Predicate<LivingEntity> appliesTo) {
            this.appliesTo = appliesTo;
            return this;
        }

        public Builder behavior(ResourceBehavior behavior) {
            this.behavior = behavior;
            return this;
        }

        public ResourceDefinition build() {
            return new ResourceDefinition(
                id,
                nameKey,
                descriptionKey,
                defaultValue,
                maxProvider,
                allowNegative,
                syncable,
                appliesTo,
                behavior
            );
        }
    }
}
