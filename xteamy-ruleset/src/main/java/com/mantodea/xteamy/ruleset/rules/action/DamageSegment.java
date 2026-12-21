package com.mantodea.xteamy.ruleset.rules.action;

public record DamageSegment(int amount, String damageType) {
    public DamageSegment {
        if (amount < 0)
            throw new IllegalArgumentException("amount cannot be negative");

        if (damageType == null || damageType.isBlank())
            throw new IllegalArgumentException("damageType cannot be blank");
    }
}
