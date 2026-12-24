package com.mantodea.minecrpg.engine.ai;

import java.util.HashMap;
import java.util.Map;

import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAi;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.server.level.ServerLevel;

public final class NpcMind {
    private final NpcEntity npc;

    private NpcAiProfile profile;

    private final HashMap<AiMemoryKey<?>, MemoryEntry<?>> memories = new HashMap<>();

    private final HashMap<NpcSensor, Integer> sensorTicks = new HashMap<>();

    private NpcActivity activeActivity;

    private NpcJob activeJob;

    private NpcTask activeTask;

    private int jobStep;

    private int ticks;

    private boolean paused;

    private boolean combatActive;

    private boolean interruptRequested;

    private NpcCombatAi combatAi;

    private record MemoryEntry<T>(T value, int expiresAtTick) {}

    public NpcMind(NpcEntity npc, NpcAiProfile profile) {
        this.npc = npc;
        this.profile = profile;
    }

    public NpcEntity npc() {
        return npc;
    }

    public NpcAiProfile profile() {
        return profile;
    }

    public void setProfile(NpcAiProfile profile) {
        if (this.profile == profile)
            return;

        stopJob();
        this.profile = profile;
        this.activeActivity = null;
        this.sensorTicks.clear();
    }

    public NpcActivity activeActivity() {
        return activeActivity;
    }

    public NpcJob activeJob() {
        return activeJob;
    }

    public NpcTask activeTask() {
        return activeTask;
    }

    public boolean paused() {
        return paused;
    }

    public boolean combatActive() {
        return combatActive;
    }

    public NpcCombatAi getCombatAi() {
        if (combatAi == null)
            combatAi = new NpcCombatAi(npc);

        return combatAi;
    }

    public void beginCombat() {
        combatActive = true;
        setPaused(true);
    }

    public void endCombat(com.mantodea.minecrpg.engine.ai.combat.NpcCombatContext context) {
        getCombatAi().endCombat(context);
        combatActive = false;
        setPaused(false);
    }

    public void setPaused(boolean paused) {
        if (this.paused == paused)
            return;

        if (paused) {
            stopJob();
            activeActivity = null;
        }

        this.paused = paused;
    }

    public void interrupt() {
        interruptRequested = true;
    }

    public <T> T get(AiMemoryKey<T> key) {
        var entry = memories.get(key);

        if (entry == null)
            return key.defaultValue();

        if (entry.expiresAtTick() >= 0 && npc.tickCount > entry.expiresAtTick()) {
            memories.remove(key);
            return key.defaultValue();
        }

        @SuppressWarnings("unchecked")
        var value = (T) entry.value();
        return value;
    }

    public <T> void set(AiMemoryKey<T> key, T value) {
        if (value == null)
            memories.remove(key);
        else
            memories.put(key, new MemoryEntry<>(value, -1));
    }

    public <T> void setWithExpiry(AiMemoryKey<T> key, T value, int ticksToLive) {
        if (value == null) {
            memories.remove(key);
            return;
        }

        var expiresAt = npc.tickCount + Math.max(0, ticksToLive);
        memories.put(key, new MemoryEntry<>(value, expiresAt));
    }

    public void erase(AiMemoryKey<?> key) {
        memories.remove(key);
    }

    public void tick(ServerLevel level) {
        if (paused || profile == null)
            return;

        ticks++;
        updateSensors(level);

        if (interruptRequested || (activeActivity != null && !activeActivity.canUse(this))) {
            interruptRequested = false;
            stopJob();
            activeActivity = null;
        }

        selectActivity();

        if (activeActivity == null) {
            stopJob();
            return;
        }

        tickJob(level);
    }

    private void updateSensors(ServerLevel level) {
        for (var sensor : profile.sensors()) {
            var remaining = sensorTicks.getOrDefault(sensor, 0);

            if (remaining <= 0) {
                sensor.sense(level, this);
                remaining = Math.max(1, sensor.intervalTicks());
            } else {
                remaining--;
            }

            sensorTicks.put(sensor, remaining);
        }
    }

    private void selectActivity() {
        var selected = activeActivity;

        if (selected != null && !selected.canUse(this))
            selected = null;

        for (var activity : profile.activities()) {
            if (!activity.canUse(this))
                continue;

            if (selected == null || activity.priority() > selected.priority())
                selected = activity;
        }

        if (selected == null)
            selected = profile.defaultActivity();

        if (selected == activeActivity)
            return;

        stopJob();
        activeActivity = selected;
    }

    private void tickJob(ServerLevel level) {
        if (activeJob == null) {
            activeJob = selectJob();
            jobStep = 0;

            if (activeJob == null)
                return;
        }

        if (activeTask == null) {
            if (jobStep >= activeJob.steps().size()) {
                finishJob();
                return;
            }

            var task = activeJob.createTask(jobStep);

            if (task == null || !task.canStart(this)) {
                finishJob();
                return;
            }

            activeTask = task;
            activeTask.start(this, level);
            return;
        }

        if (!activeTask.canContinue(this) || activeTask.failed(this)) {
            stopTask();
            finishJob();
            return;
        }

        if (!activeTask.tick(this, level))
            return;

        stopTask();
        jobStep++;

        if (activeJob.loop() && jobStep >= activeJob.steps().size())
            jobStep = 0;

        if (!activeJob.loop() && jobStep >= activeJob.steps().size())
            finishJob();
    }

    private NpcJob selectJob() {
        NpcJob selected = null;

        for (var job : activeActivity.jobs()) {
            if (!job.canStart(this))
                continue;

            if (selected == null || job.priority() > selected.priority())
                selected = job;
        }

        return selected;
    }

    private void stopTask() {
        if (activeTask == null)
            return;

        activeTask.stop(this);
        activeTask = null;
    }

    private void finishJob() {
        stopTask();
        activeJob = null;
        jobStep = 0;
    }

    private void stopJob() {
        stopTask();
        activeJob = null;
        jobStep = 0;
    }

    public String debugState() {
        var activity = activeActivity == null ? "none" : activeActivity.id().toString();
        var job = activeJob == null ? "none" : activeJob.id().toString();
        var task = activeTask == null ? "none" : activeTask.debugName();
        var memoryText = new StringBuilder();

        for (Map.Entry<AiMemoryKey<?>, MemoryEntry<?>> entry : memories.entrySet()) {
            if (!memoryText.isEmpty())
                memoryText.append(", ");

            memoryText.append(entry.getKey().id().getPath())
                .append('=')
                .append(entry.getValue().value());
        }

        return "activity=" + activity
            + " job=" + job
            + " step=" + jobStep
            + " task=" + task
            + " paused=" + paused
            + " memories=[" + memoryText + "]";
    }
}
