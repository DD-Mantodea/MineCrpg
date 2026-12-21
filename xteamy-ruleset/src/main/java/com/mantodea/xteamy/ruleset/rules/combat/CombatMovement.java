package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;

public final class CombatMovement {
    private CombatMovement() {}

    public static int totalCost(ArrayList<Integer> stepCosts) {
        if (stepCosts == null || stepCosts.isEmpty())
            throw new IllegalArgumentException("stepCosts cannot be empty");

        var total = 0;

        for (var cost : stepCosts) {
            if (cost == null || cost < 0)
                throw new IllegalArgumentException("step cost cannot be negative");

            total += cost;
        }

        return total;
    }

    public static boolean canTraverse(ArrayList<Integer> stepCosts, MovementBudget budget) {
        if (budget == null)
            throw new IllegalArgumentException("budget cannot be null");

        return budget.remaining() >= totalCost(stepCosts);
    }

    public static boolean traverse(ArrayList<Integer> stepCosts, MovementBudget budget) {
        if (budget == null)
            throw new IllegalArgumentException("budget cannot be null");

        return budget.spend(totalCost(stepCosts));
    }
}
