package com.mantodea.minecrpg.engine.character;

import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;

public final class CharacterProfile {
    private static final Gson GSON = new Gson();

    public UUID playerId;

    public String name;

    public String raceId;

    public int level;

    public int body;

    public int agility;

    public int mind;

    public int will;

    public int defense;

    public CharacterProfile() {}

    public Map<String, Integer> attributes() {
        return Map.of(
            "body", body,
            "agility", agility,
            "mind", mind,
            "will", will
        );
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static CharacterProfile fromJson(String json) {
        if (json == null || json.isBlank())
            return null;

        return GSON.fromJson(json, CharacterProfile.class);
    }
}
