package com.mantodea.xteamy.ruleset.rules.character;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

public final class AttributeSheet {
    private final LinkedHashMap<String, Integer> values = new LinkedHashMap<>();

    public AttributeSheet(HashMap<String, Integer> values) {
        if (values == null)
            throw new IllegalArgumentException("values cannot be null");

        for (var entry : values.entrySet()) {
            if (entry.getKey() == null || entry.getKey().isBlank())
                throw new IllegalArgumentException("attribute name cannot be blank");

            if (entry.getValue() == null)
                throw new IllegalArgumentException("attribute value cannot be null");

            this.values.put(entry.getKey(), entry.getValue());
        }
    }

    public int value(String attribute) {
        var value = values.get(attribute);

        if (value == null)
            throw new IllegalArgumentException("Unknown attribute: " + attribute);

        return value;
    }

    public int modifier(String attribute, int neutralValue) {
        return value(attribute) - neutralValue;
    }

    public boolean contains(String attribute) {
        return values.containsKey(attribute);
    }

    public ArrayList<String> attributes() {
        return new ArrayList<>(values.keySet());
    }

    public HashMap<String, Integer> values() {
        return new HashMap<>(values);
    }
}
