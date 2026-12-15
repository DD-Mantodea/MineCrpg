package com.mantodea.minecrpg.engine.runtime;

import java.util.ArrayList;

public final class EffectLedger {
    public enum Operation {
        ADD,
        MULTIPLY
    }

    public record Effect(String source, String channel, Operation operation, double value) {}

    private final ArrayList<Effect> effects = new ArrayList<>();

    public void add(String source, String channel, double value) {
        addEffect(source, channel, Operation.ADD, value);
    }

    public void addMultiplier(String source, String channel, double value) {
        addEffect(source, channel, Operation.MULTIPLY, value);
    }

    private void addEffect(String source, String channel, Operation operation, double value) {
        if (source == null || source.isBlank())
            throw new IllegalArgumentException("source cannot be blank");

        if (channel == null || channel.isBlank())
            throw new IllegalArgumentException("channel cannot be blank");

        if (!Double.isFinite(value))
            throw new IllegalArgumentException("value must be finite");

        effects.add(new Effect(source, channel, operation, value));
    }

    public double additiveTotal(String channel) {
        var total = 0.0;

        for (var effect : effects) {
            if (effect.channel().equals(channel) && effect.operation() == Operation.ADD)
                total += effect.value();
        }

        return total;
    }

    public double multiplier(String channel) {
        var multiplier = 1.0;

        for (var effect : effects) {
            if (effect.channel().equals(channel) && effect.operation() == Operation.MULTIPLY)
                multiplier *= effect.value();
        }

        return multiplier;
    }

    public void removeSource(String source) {
        effects.removeIf(effect -> effect.source().equals(source));
    }

    public int size() {
        return effects.size();
    }

    public ArrayList<Effect> all() {
        return new ArrayList<>(effects);
    }
}
