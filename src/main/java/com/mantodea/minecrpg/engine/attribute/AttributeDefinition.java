package com.mantodea.minecrpg.engine.attribute;

import net.minecraft.resources.ResourceLocation;






public record AttributeDefinition(
    ResourceLocation id,
    String nameKey,
    String descriptionKey,
    double defaultValue,
    double minValue,
    double maxValue,
    boolean syncable
) {
    public AttributeDefinition {
        if (id == null)
            throw new IllegalArgumentException("attribute definition id is required");
        if (nameKey == null || nameKey.isBlank())
            throw new IllegalArgumentException("attribute name key is required");
        if (descriptionKey == null || descriptionKey.isBlank())
            throw new IllegalArgumentException("attribute description key is required");
        if (Double.isNaN(defaultValue) || Double.isNaN(minValue) || Double.isNaN(maxValue))
            throw new IllegalArgumentException("attribute values cannot be NaN");
        if (minValue > maxValue)
            throw new IllegalArgumentException("attribute min value cannot exceed max value");
        if (defaultValue < minValue || defaultValue > maxValue)
            throw new IllegalArgumentException("attribute default value must be within min/max");
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public static Builder builder(String id) {
        return new Builder(ResourceLocation.parse(id));
    }

    public static final class Builder {
        private final ResourceLocation id;

        private String nameKey;

        private String descriptionKey;

        private double defaultValue;

        private double minValue = -Double.MAX_VALUE;

        private double maxValue = Double.MAX_VALUE;

        private boolean syncable = true;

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

        public Builder range(double minValue, double maxValue) {
            this.minValue = minValue;
            this.maxValue = maxValue;
            return this;
        }

        public Builder syncable(boolean syncable) {
            this.syncable = syncable;
            return this;
        }

        public AttributeDefinition build() {
            return new AttributeDefinition(
                id,
                nameKey,
                descriptionKey,
                defaultValue,
                minValue,
                maxValue,
                syncable
            );
        }
    }
}
