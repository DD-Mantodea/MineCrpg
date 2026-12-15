package com.mantodea.minecrpg.rules.dice;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

public final class DiceRoller {
    private DiceRoller() {}

    public static DiceRollResult roll(int count, int sides) {
        return roll(ThreadLocalRandom.current(), count, sides);
    }

    public static DiceRollResult roll(RandomGenerator random, int count, int sides) {
        Objects.requireNonNull(random, "random cannot be null");

        if (count <= 0)
            throw new IllegalArgumentException("count must be positive");

        if (sides <= 0)
            throw new IllegalArgumentException("sides must be positive");

        var values = new ArrayList<Integer>(count);

        var total = 0;

        for (var i = 0; i < count; i++) {
            var value = random.nextInt(sides) + 1;

            values.add(value);

            total += value;
        }

        return new DiceRollResult(values, total);
    }

    public record DiceRollResult(ArrayList<Integer> values, int total) {}
}
