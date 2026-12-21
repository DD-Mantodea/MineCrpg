package com.mantodea.xteamy.ruleset.rules.check;

import java.util.Objects;
import java.util.random.RandomGenerator;

public final class D20Resolver {
    public enum Outcome {
        FAILURE,
        SUCCESS_WITH_COST,
        SUCCESS,
        STRONG_SUCCESS
    }

    public record CheckResult(int roll, int total, Outcome outcome, boolean naturalSuccess, boolean naturalFailure) {}

    public record AttackResult(int roll, int total, boolean hit, boolean naturalSuccess, boolean naturalFailure) {}

    private final int strongSuccessMargin;

    private final int successWithCostMargin;

    public D20Resolver(int strongSuccessMargin, int successWithCostMargin) {
        if (strongSuccessMargin < 0 || successWithCostMargin < 0)
            throw new IllegalArgumentException("margins cannot be negative");

        this.strongSuccessMargin = strongSuccessMargin;

        this.successWithCostMargin = successWithCostMargin;
    }

    public CheckResult resolveCheck(RandomGenerator random, int modifier, int dc) {
        var roll = roll(random);

        var naturalSuccess = roll == 20;

        var naturalFailure = roll == 1;

        var total = roll + modifier;

        Outcome outcome;

        if (naturalSuccess)
            outcome = Outcome.STRONG_SUCCESS;
        else if (naturalFailure)
            outcome = Outcome.FAILURE;
        else if (total >= dc + strongSuccessMargin)
            outcome = Outcome.STRONG_SUCCESS;
        else if (total >= dc)
            outcome = Outcome.SUCCESS;
        else if (total >= dc - successWithCostMargin)
            outcome = Outcome.SUCCESS_WITH_COST;
        else
            outcome = Outcome.FAILURE;

        return new CheckResult(roll, total, outcome, naturalSuccess, naturalFailure);
    }

    public AttackResult resolveAttack(RandomGenerator random, int modifier, int targetAc) {
        var roll = roll(random);

        var naturalSuccess = roll == 20;

        var naturalFailure = roll == 1;

        var total = roll + modifier;

        var hit = naturalSuccess || (!naturalFailure && total >= targetAc);

        return new AttackResult(roll, total, hit, naturalSuccess, naturalFailure);
    }

    public int resolveContest(
        RandomGenerator random,
        int leftModifier,
        int rightModifier,
        boolean leftWinsTie
    ) {
        var left = roll(random);

        var right = roll(random);

        var leftNaturalSuccess = left == 20;

        var rightNaturalSuccess = right == 20;

        var leftNaturalFailure = left == 1;

        var rightNaturalFailure = right == 1;

        if (leftNaturalSuccess && rightNaturalSuccess)
            return leftWinsTie ? 1 : -1;

        if (leftNaturalFailure && rightNaturalFailure)
            return leftWinsTie ? 1 : -1;

        if (leftNaturalSuccess)
            return 1;

        if (rightNaturalSuccess)
            return -1;

        if (leftNaturalFailure)
            return -1;

        if (rightNaturalFailure)
            return 1;

        var leftTotal = left + leftModifier;

        var rightTotal = right + rightModifier;

        if (leftTotal == rightTotal)
            return leftWinsTie ? 1 : -1;

        return leftTotal > rightTotal ? 1 : -1;
    }

    private int roll(RandomGenerator random) {
        Objects.requireNonNull(random, "random cannot be null");

        return random.nextInt(20) + 1;
    }
}
