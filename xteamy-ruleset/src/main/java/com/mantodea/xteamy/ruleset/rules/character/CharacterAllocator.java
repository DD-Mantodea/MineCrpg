package com.mantodea.xteamy.ruleset.rules.character;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;

public final class CharacterAllocator {
    private CharacterAllocator() {}

    public static AttributeSheet allocate(
        ArrayList<String> attributes,
        int base,
        int maximum,
        int points,
        HashMap<String, Integer> classBonuses,
        HashMap<String, Integer> allocation
    ) {
        if (attributes == null || attributes.isEmpty())
            throw new IllegalArgumentException("attributes cannot be empty");

        if (base < 0 || maximum < base || points < 0)
            throw new IllegalArgumentException("Invalid creation bounds");

        if (classBonuses == null || allocation == null)
            throw new IllegalArgumentException("bonuses and allocation cannot be null");

        var names = new HashSet<>(attributes);

        if (names.size() != attributes.size())
            throw new IllegalArgumentException("Duplicate attribute names");

        for (var name : attributes) {
            if (name == null || name.isBlank())
                throw new IllegalArgumentException("attribute name cannot be blank");
        }

        validateKeys(classBonuses, names, "class bonus");

        validateKeys(allocation, names, "allocation");

        var sum = 0;

        for (var amount : allocation.values()) {
            if (amount == null || amount < 0)
                throw new IllegalArgumentException("allocation cannot be negative");

            sum += amount;
        }

        if (sum != points)
            throw new IllegalArgumentException("Allocation must use exactly " + points + " points");

        var values = new HashMap<String, Integer>();

        for (var name : attributes) {
            var bonus = classBonuses.getOrDefault(name, 0);

            var allocated = allocation.getOrDefault(name, 0);

            if (bonus < 0)
                throw new IllegalArgumentException("class bonus cannot be negative");

            var value = base + bonus + allocated;

            if (value > maximum)
                throw new IllegalArgumentException("Attribute exceeds creation maximum: " + name);

            values.put(name, value);
        }

        return new AttributeSheet(values);
    }

    private static void validateKeys(HashMap<String, Integer> map, HashSet<String> names, String label) {
        for (var entry : map.entrySet()) {
            if (!names.contains(entry.getKey()))
                throw new IllegalArgumentException("Unknown attribute in " + label + ": " + entry.getKey());

            if (entry.getValue() == null)
                throw new IllegalArgumentException("null value in " + label + ": " + entry.getKey());
        }
    }
}
