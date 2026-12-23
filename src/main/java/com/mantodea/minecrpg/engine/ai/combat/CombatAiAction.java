package com.mantodea.minecrpg.engine.ai.combat;

import static com.mantodea.minecrpg.engine.ai.combat.CombatAiTypes.CombatAiActionType;

import java.util.List;
import java.util.Objects;

import net.minecraft.world.phys.Vec3;

public final class CombatAiAction {
    private final CombatActionRuntime runtime;
    private final CombatActionTarget target;
    private final List<CombatActionTarget> targets;
    private final CombatAiScore score;
    private final CombatAiActionType type;
    private final int flags;
    private final double distance;
    private final double distanceSquared;
    private final Vec3 targetPosition;
    private final Vec3 targetPosition2;
    private final Vec3 castPosition;
    private final Vec3 preferredPosition;
    private final Vec3 endPosition;
    private final double minRange;
    private final double preferredRange;
    private final double maxRange;
    private final int targeting;

    public CombatAiAction(
        CombatActionRuntime runtime,
        CombatActionTarget target,
        CombatAiScore score,
        CombatAiActionType type,
        int flags,
        double distance
    ) {
        this(
            runtime,
            target,
            List.of(target),
            score,
            type,
            flags,
            distance,
            target.position(),
            null,
            null,
            target.position(),
            target.position(),
            0.0,
            runtime.descriptor().range(),
            runtime.descriptor().range(),
            0
        );
    }

    public CombatAiAction(
        CombatActionRuntime runtime,
        CombatActionTarget target,
        List<CombatActionTarget> targets,
        CombatAiScore score,
        CombatAiActionType type,
        int flags,
        double distance,
        Vec3 targetPosition,
        Vec3 targetPosition2,
        Vec3 castPosition,
        Vec3 preferredPosition,
        Vec3 endPosition,
        double minRange,
        double preferredRange,
        double maxRange,
        int targeting
    ) {
        this.runtime = Objects.requireNonNull(runtime, "runtime");
        this.target = Objects.requireNonNull(target, "target");
        this.targets = List.copyOf(Objects.requireNonNull(targets, "targets"));
        this.score = Objects.requireNonNull(score, "score");
        this.type = type == null ? CombatAiActionType.SPELL : type;
        this.flags = flags;
        this.distance = distance;
        this.distanceSquared = distance * distance;
        this.targetPosition = Objects.requireNonNull(targetPosition, "targetPosition");
        this.targetPosition2 = targetPosition2;
        this.castPosition = castPosition;
        this.preferredPosition = preferredPosition;
        this.endPosition = endPosition;
        this.minRange = minRange;
        this.preferredRange = preferredRange;
        this.maxRange = maxRange;
        this.targeting = targeting;
    }

    public CombatActionRuntime runtime() {
        return runtime;
    }

    public CombatActionDescriptor descriptor() {
        return runtime.descriptor();
    }

    public CombatActionTarget target() {
        return target;
    }

    public List<CombatActionTarget> targets() {
        return targets;
    }

    public CombatAiScore score() {
        return score;
    }

    public CombatAiActionType type() {
        return type;
    }

    public int flags() {
        return flags;
    }

    public double distance() {
        return distance;
    }

    public double distanceSquared() {
        return distanceSquared;
    }

    public Vec3 targetPosition() {
        return targetPosition;
    }

    public Vec3 targetPosition2() {
        return targetPosition2;
    }

    public Vec3 castPosition() {
        return castPosition;
    }

    public Vec3 preferredPosition() {
        return preferredPosition;
    }

    public Vec3 endPosition() {
        return endPosition;
    }

    public double minRange() {
        return minRange;
    }

    public double preferredRange() {
        return preferredRange;
    }

    public double maxRange() {
        return maxRange;
    }

    public int targeting() {
        return targeting;
    }

    public double finalScore() {
        return score.finalScore();
    }
}
