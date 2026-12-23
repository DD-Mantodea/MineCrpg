package com.mantodea.minecrpg.engine.ai.combat;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

public final class NpcCombatProfile {
    private final ResourceLocation id;

    private final List<Supplier<? extends NpcCombatModule>> modules;

    public NpcCombatProfile(ResourceLocation id, List<Supplier<? extends NpcCombatModule>> modules) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.modules = List.copyOf(modules);
    }

    public ResourceLocation id() {
        return id;
    }

    public List<Supplier<? extends NpcCombatModule>> modules() {
        return modules;
    }
}
