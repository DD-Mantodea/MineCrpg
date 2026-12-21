package com.mantodea.xteamy.ruleset.rules.combat;

public final class MovementBudget {
    private final int baseAllowance;

    private int remaining;

    public MovementBudget(int baseAllowance) {
        if (baseAllowance < 0)
            throw new IllegalArgumentException("baseAllowance cannot be negative");

        this.baseAllowance = baseAllowance;

        this.remaining = baseAllowance;
    }

    public boolean spend(int cost) {
        if (cost < 0)
            throw new IllegalArgumentException("cost cannot be negative");

        if (remaining < cost)
            return false;

        remaining -= cost;

        return true;
    }

    public void reset() {
        remaining = baseAllowance;
    }

    public int remaining() {
        return remaining;
    }

    public int baseAllowance() {
        return baseAllowance;
    }
}
