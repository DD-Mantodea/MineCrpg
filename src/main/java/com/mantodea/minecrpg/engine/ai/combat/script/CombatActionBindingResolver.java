package com.mantodea.minecrpg.engine.ai.combat.script;

import java.util.List;
import java.util.Optional;

import net.minecraft.resources.ResourceLocation;

public interface CombatActionBindingResolver {
    Optional<CombatActionBinding> resolve(ResourceLocation actionId);

    List<ResourceLocation> actionIds();
}
