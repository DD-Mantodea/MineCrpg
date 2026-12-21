package com.mantodea.minecrpg.engine.resource;

import net.minecraft.resources.ResourceLocation;

public final class ValueProviders {
    private ValueProviders() {}

    public static ValueProvider fixed(double value) {
        return new FixedValueProvider(value);
    }

    public static ValueProvider attribute(ResourceLocation attributeId) {
        return new AttributeValueProvider(attributeId);
    }

    public static ValueProvider derivedStat(ResourceLocation statId) {
        return new DerivedStatValueProvider(statId);
    }
}
