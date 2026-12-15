package com.mantodea.minecrpg.rules.dice;

public interface DiceExpression {
    DiceResult evaluate(RollContext context);
}
