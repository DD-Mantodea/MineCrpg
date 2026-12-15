package com.mantodea.minecrpg.engine.runtime;

public final class ResourcePool {
    private int current;

    private int maximum;

    public ResourcePool(int maximum) {
        this(maximum, maximum);
    }

    public ResourcePool(int current, int maximum) {
        if (maximum < 0)
            throw new IllegalArgumentException("maximum cannot be negative");

        if (current < 0 || current > maximum)
            throw new IllegalArgumentException("current must be between 0 and maximum");

        this.current = current;

        this.maximum = maximum;
    }

    public boolean canSpend(int amount) {
        validateAmount(amount);

        return current >= amount;
    }

    public boolean spend(int amount) {
        validateAmount(amount);

        if (current < amount)
            return false;

        current -= amount;

        return true;
    }

    public void restore(int amount) {
        validateAmount(amount);

        current = Math.min(maximum, current + amount);
    }

    public void restoreToMax() {
        current = maximum;
    }

    public int current() {
        return current;
    }

    public int maximum() {
        return maximum;
    }

    private void validateAmount(int amount) {
        if (amount < 0)
            throw new IllegalArgumentException("amount cannot be negative");
    }
}
