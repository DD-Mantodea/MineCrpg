package com.mantodea.minecrpg.engine.action;

import java.util.Map;
import java.util.random.RandomGenerator;

import com.mantodea.minecrpg.rules.dice.DiceExpressionRegistry;
import com.mantodea.minecrpg.rules.dice.RollContext;

import net.minecraft.util.RandomSource;

/**
 * One damage contribution of an action, item, equipment or trait. The amount
 * is a dice expression such as "1", "1d3", "2d6+2" or "1d8+@body".
 */
public record DamageComponent(String amount, String damageType, String source) {
    public DamageComponent {
        if (amount == null || amount.isBlank())
            throw new IllegalArgumentException("damage expression is required");

        if (damageType == null || damageType.isBlank())
            throw new IllegalArgumentException("damage type is required");

        if (source == null || source.isBlank())
            throw new IllegalArgumentException("damage source is required");
    }

    public DamageComponent(int amount, String damageType, String source) {
        this(Integer.toString(amount), damageType, source);
    }

    public int evaluate(RandomSource random, Map<String, Integer> attributes) {
        var parsed = DiceExpressionRegistry.parse(amount);

        if (parsed.isPresent())
            return Math.max(0, parsed.get().evaluate(
                new RollContext(toGenerator(random), attributes == null ? Map.of() : attributes)
            ).total());

        try {
            return Math.max(0, Integer.parseInt(amount.trim()));
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    public int evaluate(RandomSource random) {
        return evaluate(random, Map.of());
    }

    private static RandomGenerator toGenerator(RandomSource random) {
        return new RandomGenerator() {
            @Override
            public int nextInt() {
                return random.nextInt();
            }

            @Override
            public long nextLong() {
                return random.nextLong();
            }

            @Override
            public int nextInt(int bound) {
                return random.nextInt(bound);
            }
        };
    }
}
