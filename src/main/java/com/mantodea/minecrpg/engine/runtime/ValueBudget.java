package com.mantodea.minecrpg.engine.runtime;

public final class ValueBudget {
    private final double baseAllowance;

    private double remaining;

    public ValueBudget(double baseAllowance) {
        if (!Double.isFinite(baseAllowance) || baseAllowance < 0.0)
            throw new IllegalArgumentException("baseAllowance cannot be negative");

        this.baseAllowance = baseAllowance;

        this.remaining = baseAllowance;
    }

    public boolean spend(double cost) {
        if (!Double.isFinite(cost) || cost < 0.0)
            throw new IllegalArgumentException("cost cannot be negative");

        if (remaining + 1.0E-9 < cost)
            return false;

        remaining = Math.max(0.0, remaining - cost);

        return true;
    }

    public void reset() {
        remaining = baseAllowance;
    }

    public double remaining() {
        return remaining;
    }

    public double baseAllowance() {
        return baseAllowance;
    }
}
