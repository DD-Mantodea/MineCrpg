package com.mantodea.xteamy.ruleset.rules.combat;

public record AttackPathResult(boolean allowed, double distance, String reason) {
    public AttackPathResult {
        if (distance < 0)
            throw new IllegalArgumentException("distance cannot be negative");

        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("reason cannot be blank");
    }
}
