package com.mantodea.minecrpg.engine.ai.combat;

import net.minecraft.world.phys.Vec3;

public record CombatActionTarget(String id, Vec3 position, double healthRatio) {
    public CombatActionTarget(String id, Vec3 position) {
        this(id, position, 1.0);
    }

    public CombatActionTarget {
        if (id == null || id.isBlank() || position == null)
            throw new IllegalArgumentException("combat action target id and position are required");

        if (!Double.isFinite(healthRatio) || healthRatio < 0.0)
            throw new IllegalArgumentException("combat action target health ratio is invalid");
    }
}
