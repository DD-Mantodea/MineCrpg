package com.mantodea.xteamy.ruleset.rules.combat;

public record CombatBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
    public CombatBox {
        if (minX >= maxX || minY >= maxY || minZ >= maxZ)
            throw new IllegalArgumentException("box must have positive volume");
    }
}
