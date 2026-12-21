package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.Entity;

public record ResourceContext(
    Entity entity,
    ResourceDefinition definition,
    double currentValue,
    double maxValue
) {}
