package com.mantodea.minecrpg.rules.dice;

import java.util.Optional;

public interface DiceExpressionType {
    Optional<DiceExpression> parse(String expression);
}
