package com.mantodea.minecrpg.rules.dice;

import static com.mantodea.minecrpg.rules.dice.DiceExpression.DiceExpressionType;

import java.util.Optional;
import java.util.regex.Pattern;

public final class StandardDiceExpressionType implements DiceExpressionType {
    private static final Pattern PATTERN = Pattern.compile(
        "^\\s*(\\d*)\\s*[dD]\\s*(\\d+)\\s*(?:(\\+|-)\\s*(?:(\\d+)|@([A-Za-z_][A-Za-z0-9_.:-]*)))?\\s*$"
    );

    @Override
    public Optional<DiceExpression> parse(String expression) {
        if (expression == null)
            return Optional.empty();

        var matcher = PATTERN.matcher(expression);

        if (!matcher.matches())
            return Optional.empty();

        try {
            var countText = matcher.group(1);

            var count = countText.isEmpty() ? 1 : Integer.parseInt(countText);

            var sides = Integer.parseInt(matcher.group(2));

            if (count <= 0 || sides <= 0)
                return Optional.empty();

            var signText = matcher.group(3);

            var sign = "-".equals(signText) ? -1 : 1;

            var modifierText = matcher.group(4);

            var modifier = modifierText == null ? 0 : Integer.parseInt(modifierText);

            var attributeId = matcher.group(5);

            return Optional.of(new StandardDiceExpression(count, sides, sign, modifier, attributeId));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
}
