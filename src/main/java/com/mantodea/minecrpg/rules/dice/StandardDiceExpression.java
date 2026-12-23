package com.mantodea.minecrpg.rules.dice;

import static com.mantodea.minecrpg.rules.dice.DiceExpression.DiceGroup;
import static com.mantodea.minecrpg.rules.dice.DiceExpression.DiceResult;
import static com.mantodea.minecrpg.rules.dice.DiceExpression.RollContext;

import java.util.ArrayList;

final class StandardDiceExpression implements DiceExpression {
    private final int count;

    private final int sides;

    private final int sign;

    private final int literalModifier;

    private final String attributeId;

    StandardDiceExpression(int count, int sides, int sign, int literalModifier, String attributeId) {
        this.count = count;

        this.sides = sides;

        this.sign = sign;

        this.literalModifier = literalModifier;

        this.attributeId = attributeId;
    }

    @Override
    public DiceResult evaluate(RollContext context) {
        var rolled = DiceRoller.roll(context.random(), count, sides);

        var baseModifier = attributeId == null ? literalModifier : context.attribute(attributeId);

        var modifier = sign * baseModifier;

        var groups = new ArrayList<DiceGroup>();

        groups.add(new DiceGroup(count, sides, rolled.values()));

        return new DiceResult(rolled.total() + modifier, modifier, groups);
    }
}
