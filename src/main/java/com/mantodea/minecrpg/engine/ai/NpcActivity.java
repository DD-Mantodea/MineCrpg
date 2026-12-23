package com.mantodea.minecrpg.engine.ai;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

import net.minecraft.resources.ResourceLocation;

public final class NpcActivity {
    private final ResourceLocation id;

    private final int priority;

    private final Predicate<NpcMind> canUse;

    private final List<NpcJob> jobs;

    public NpcActivity(ResourceLocation id, int priority, Predicate<NpcMind> canUse, List<NpcJob> jobs) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.priority = priority;
        this.canUse = Objects.requireNonNull(canUse, "canUse cannot be null");
        this.jobs = List.copyOf(jobs);
    }

    public ResourceLocation id() {
        return id;
    }

    public int priority() {
        return priority;
    }

    public boolean canUse(NpcMind mind) {
        return canUse.test(mind);
    }

    public List<NpcJob> jobs() {
        return jobs;
    }
}
