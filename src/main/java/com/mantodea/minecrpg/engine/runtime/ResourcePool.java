package com.mantodea.minecrpg.engine.runtime;

import com.mantodea.minecrpg.engine.action.ActionResource;

public final class ResourcePool implements ActionResource {
    private double current;

    private double maximum;

    public ResourcePool(double maximum) {
        this(maximum, maximum);
    }

    public ResourcePool(double current, double maximum) {
        if (!Double.isFinite(maximum) || maximum < 0.0)
            throw new IllegalArgumentException("maximum must be finite and non-negative");

        if (!Double.isFinite(current) || current < 0.0 || current > maximum)
            throw new IllegalArgumentException("current must be finite and between 0 and maximum");

        this.current = current;

        this.maximum = maximum;
    }

    public boolean canSpend(double amount) {
        validateAmount(amount);

        return current >= amount;
    }

    public boolean spend(double amount) {
        validateAmount(amount);

        if (current < amount)
            return false;

        current -= amount;

        return true;
    }

    public void restore(double amount) {
        validateAmount(amount);

        current = Math.min(maximum, current + amount);
    }

    public void restoreToMax() {
        current = maximum;
    }

    public double current() {
        return current;
    }

    public double maximum() {
        return maximum;
    }

    private void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount < 0.0)
            throw new IllegalArgumentException("amount must be finite and non-negative");
    }
}
