package com.mantodea.xteamy.ruleset.rules.character;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CharacterAllocatorTest {
    @Test
    void allocatesBaseClassBonusAndFreePoints() {
        var attributes = attributes();

        var bonuses = new HashMap<String, Integer>();

        bonuses.put("body", 2);

        bonuses.put("will", 1);

        var allocation = new HashMap<String, Integer>();

        allocation.put("body", 2);

        allocation.put("agility", 2);

        allocation.put("mind", 1);

        allocation.put("will", 1);

        var sheet = CharacterAllocator.allocate(attributes, 2, 6, 6, bonuses, allocation);

        assertEquals(6, sheet.value("body"));

        assertEquals(4, sheet.value("agility"));

        assertEquals(3, sheet.value("mind"));

        assertEquals(4, sheet.value("will"));

        assertEquals(3, sheet.modifier("body", 3));
    }

    @Test
    void rejectsAllocationOutsideBudget() {
        var allocation = new HashMap<String, Integer>();

        allocation.put("body", 5);

        assertThrows(
            IllegalArgumentException.class,
            () -> CharacterAllocator.allocate(attributes(), 2, 6, 6, new HashMap<>(), allocation)
        );
    }

    @Test
    void rejectsAttributesAboveCreationMaximum() {
        var bonuses = new HashMap<String, Integer>();

        bonuses.put("body", 2);

        var allocation = new HashMap<String, Integer>();

        allocation.put("body", 6);

        assertThrows(
            IllegalArgumentException.class,
            () -> CharacterAllocator.allocate(attributes(), 2, 6, 6, bonuses, allocation)
        );
    }

    @Test
    void rejectsNegativeClassBonus() {
        var bonuses = new HashMap<String, Integer>();

        bonuses.put("body", -1);

        var allocation = new HashMap<String, Integer>();

        allocation.put("body", 6);

        assertThrows(
            IllegalArgumentException.class,
            () -> CharacterAllocator.allocate(attributes(), 2, 6, 6, bonuses, allocation)
        );
    }

    private ArrayList<String> attributes() {
        return new ArrayList<>(List.of("body", "agility", "mind", "will"));
    }
}
