package com.mantodea.minecrpg.rules.dice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Random;

import org.junit.jupiter.api.Test;

class StandardDiceExpressionTypeTest {
    @Test
    void parsesAndEvaluatesDiceWithLiteralModifier() {
        var expression = new StandardDiceExpressionType().parse("2d6+3").orElseThrow();

        var result = expression.evaluate(RollContext.of(new Random(1L)));

        assertEquals(1, result.groups().size());

        var group = result.groups().get(0);

        assertEquals(2, group.count());

        assertEquals(6, group.sides());

        assertEquals(2, group.values().size());

        assertEquals(group.values().stream().mapToInt(Integer::intValue).sum() + 3, result.total());

        assertEquals(3, result.modifier());
    }

    @Test
    void parsesAttributeModifierVariant() {
        var expression = new StandardDiceExpressionType().parse("1d20-@str_mod").orElseThrow();

        var context = new RollContext(new Random(1L), Map.of("str_mod", 2));

        var result = expression.evaluate(context);

        assertEquals(result.groups().get(0).values().get(0) - 2, result.total());

        assertEquals(-2, result.modifier());
    }

    @Test
    void defaultsMissingCountToOne() {
        var expression = new StandardDiceExpressionType().parse("d20").orElseThrow();

        var result = expression.evaluate(RollContext.of(new Random(1L)));

        assertEquals(1, result.groups().get(0).count());
    }

    @Test
    void rejectsInvalidExpressions() {
        var type = new StandardDiceExpressionType();

        assertTrue(type.parse("").isEmpty());

        assertTrue(type.parse("0d6").isEmpty());

        assertTrue(type.parse("2d6+foo").isEmpty());

        assertTrue(type.parse("not dice").isEmpty());
    }
}
