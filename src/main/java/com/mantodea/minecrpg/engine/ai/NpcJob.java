package com.mantodea.minecrpg.engine.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

public final class NpcJob {
    private final ResourceLocation id;

    private final int priority;

    private final Predicate<NpcMind> canStart;

    private final boolean loop;

    private final List<Supplier<? extends NpcTask>> steps;

    public NpcJob(
        ResourceLocation id,
        int priority,
        Predicate<NpcMind> canStart,
        boolean loop,
        List<Supplier<? extends NpcTask>> steps
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.priority = priority;
        this.canStart = Objects.requireNonNull(canStart, "canStart cannot be null");
        this.loop = loop;
        this.steps = List.copyOf(steps);
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public ResourceLocation id() {
        return id;
    }

    public int priority() {
        return priority;
    }

    public boolean canStart(NpcMind mind) {
        return canStart.test(mind);
    }

    public boolean loop() {
        return loop;
    }

    public List<Supplier<? extends NpcTask>> steps() {
        return steps;
    }

    public NpcTask createTask(int step) {
        if (step < 0 || step >= steps.size())
            return null;

        return steps.get(step).get();
    }

    public static final class Builder {
        private final ResourceLocation id;

        private int priority;

        private Predicate<NpcMind> canStart = mind -> true;

        private boolean loop;

        private final ArrayList<Supplier<? extends NpcTask>> steps = new ArrayList<>();

        private Builder(ResourceLocation id) {
            this.id = Objects.requireNonNull(id, "id cannot be null");
        }

        public Builder priority(int value) {
            this.priority = value;
            return this;
        }

        public Builder canStart(Predicate<NpcMind> value) {
            this.canStart = value;
            return this;
        }

        public Builder loop(boolean value) {
            this.loop = value;
            return this;
        }

        public Builder step(Supplier<? extends NpcTask> step) {
            this.steps.add(step);
            return this;
        }

        public NpcJob build() {
            return new NpcJob(id, priority, canStart, loop, steps);
        }
    }
}
