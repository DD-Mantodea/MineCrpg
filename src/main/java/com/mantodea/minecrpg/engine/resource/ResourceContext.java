package com.mantodea.minecrpg.engine.resource;

import net.minecraft.world.entity.LivingEntity;

public record ResourceContext(
    LivingEntity entity,
    ResourceDefinition definition,
    double currentValue,
    double maxValue
) {}
