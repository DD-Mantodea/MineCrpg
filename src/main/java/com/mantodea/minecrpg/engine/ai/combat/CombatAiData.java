package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiStage;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class CombatAiData {
    private final UUID actorId;
    private final long calculationStartNanos;
    private final List<CombatAiAction> actions = new ArrayList<>();
    private final List<CombatAiAction> fallbackActions = new ArrayList<>();
    private final List<CombatAiAction> seekActions = new ArrayList<>();
    private final List<CombatActionRuntime> runtimes = new ArrayList<>();
    private CombatAiStage stage = CombatAiStage.INIT;
    private CombatAiAction plan;
    private int nextRuntimeIndex;
    private int nextTargetIndex;

    public CombatAiData(UUID actorId) {
        this.actorId = actorId;
        this.calculationStartNanos = System.nanoTime();
    }

    public UUID actorId() {
        return actorId;
    }

    public long calculationStartNanos() {
        return calculationStartNanos;
    }

    public List<CombatAiAction> actions() {
        return actions;
    }

    public List<CombatAiAction> fallbackActions() {
        return fallbackActions;
    }

    public List<CombatAiAction> seekActions() {
        return seekActions;
    }

    public List<CombatActionRuntime> runtimes() {
        return runtimes;
    }

    public int nextRuntimeIndex() {
        return nextRuntimeIndex;
    }

    public int nextTargetIndex() {
        return nextTargetIndex;
    }

    public void setNextRuntimeIndex(int value) {
        nextRuntimeIndex = value;
    }

    public void setNextTargetIndex(int value) {
        nextTargetIndex = value;
    }

    public void addAction(CombatAiAction action) {
        actions.add(action);
    }

    public CombatAiStage stage() {
        return stage;
    }

    public void setStage(CombatAiStage value) {
        stage = value == null ? CombatAiStage.INIT : value;
    }

    public CombatAiAction plan() {
        return plan;
    }

    public void setPlan(CombatAiAction value) {
        plan = value;
    }
}
