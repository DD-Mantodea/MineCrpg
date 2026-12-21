package com.mantodea.minecrpg.engine.resource;

public interface ResourceBehavior {
    default double onConsume(ResourceContext context, double amount) {
        if (amount < 0.0)
            throw new IllegalArgumentException("resource consume amount cannot be negative");
        if (context.currentValue() < amount)
            throw new IllegalArgumentException("not enough resource: " + context.definition().id());

        return context.currentValue() - amount;
    }

    default double onRestore(ResourceContext context, double amount) {
        if (amount < 0.0)
            throw new IllegalArgumentException("resource restore amount cannot be negative");
        if (context.currentValue() + amount > context.maxValue())
            throw new IllegalArgumentException("resource restore exceeds maximum: " + context.definition().id());

        return context.currentValue() + amount;
    }

    default double onMaxChanged(ResourceContext context, double newMax) {
        return Math.min(context.currentValue(), newMax);
    }
}
