package com.mantodea.minecrpg.rules.dice;

import java.util.Map;
import java.util.Objects;
import java.util.random.RandomGenerator;

public record RollContext(RandomGenerator random, Map<String, Integer> attributes) {
    public RollContext {
        Objects.requireNonNull(random, "random cannot be null");

        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }

    public static RollContext of(RandomGenerator random) {
        return new RollContext(random, Map.of());
    }

    public int attribute(String id) {
        var value = attributes.get(id);

        if (value == null)
            throw new IllegalArgumentException("Unknown attribute: " + id);

        return value;
    }
}
