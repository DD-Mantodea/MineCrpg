package com.mantodea.minecrpg.engine.derived;

import java.util.function.ToDoubleFunction;

import net.minecraft.resources.ResourceLocation;

public record DerivedStatDefinition(
    ResourceLocation id,
    String nameKey,
    String descriptionKey,
    ToDoubleFunction<DerivedStatContext> formula
) {
    public DerivedStatDefinition {
        if (id == null)
            throw new IllegalArgumentException("derived stat id is required");
        if (nameKey == null || nameKey.isBlank())
            throw new IllegalArgumentException("derived stat name key is required");
        if (descriptionKey == null || descriptionKey.isBlank())
            throw new IllegalArgumentException("derived stat description key is required");
        if (formula == null)
            throw new IllegalArgumentException("derived stat formula is required");
    }
}
