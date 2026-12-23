package com.mantodea.minecrpg.rules.dice;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

public interface DiceExpression {
    DiceResult evaluate(RollContext context);

    public interface DiceExpressionType {
        Optional<DiceExpression> parse(String expression);
    }

    public record DiceGroup(int count, int sides, ArrayList<Integer> values) {}

    public record DiceResult(int total, int modifier, ArrayList<DiceGroup> groups) {}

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
}
