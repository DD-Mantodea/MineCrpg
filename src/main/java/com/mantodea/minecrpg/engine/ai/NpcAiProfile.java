package com.mantodea.minecrpg.engine.ai;

import java.util.List;
import java.util.Objects;

import net.minecraft.resources.ResourceLocation;

public final class NpcAiProfile {
    private final ResourceLocation id;

    private final NpcActivity defaultActivity;

    private final List<NpcActivity> activities;

    private final List<NpcSensor> sensors;

    public NpcAiProfile(
        ResourceLocation id,
        NpcActivity defaultActivity,
        List<NpcActivity> activities,
        List<NpcSensor> sensors
    ) {
        this.id = Objects.requireNonNull(id, "id cannot be null");
        this.defaultActivity = defaultActivity;
        this.activities = List.copyOf(activities);
        this.sensors = List.copyOf(sensors);
    }

    public ResourceLocation id() {
        return id;
    }

    public NpcActivity defaultActivity() {
        return defaultActivity;
    }

    public List<NpcActivity> activities() {
        return activities;
    }

    public List<NpcSensor> sensors() {
        return sensors;
    }
}
