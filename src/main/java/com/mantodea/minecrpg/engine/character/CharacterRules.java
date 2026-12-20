package com.mantodea.minecrpg.engine.character;

import java.util.UUID;

public final class CharacterRules {
    private CharacterRules() {}

    public static CharacterProfile fixedProfile(UUID playerId, String playerName) {
        var provider = CharacterProfileProviders.provider();

        if (provider != null)
            return provider.fixedProfile(playerId, playerName);

        var profile = new CharacterProfile();
        profile.playerId = playerId;
        profile.name = playerName;
        profile.level = 1;
        profile.defense = 10;
        return profile;
    }

    public static int modifier(int attributeValue) {
        return attributeValue - 3;
    }

    public static int maxHp(CharacterProfile profile) {
        return 10 + modifier(profile.body) * 2;
    }

    public static int armorClass(CharacterProfile profile, int armorBonus) {
        return 9 + modifier(profile.agility) + armorBonus;
    }

    public static int attackBonus(
        CharacterProfile profile,
        String attributeId,
        int actionHitBonus
    ) {
        return modifier(attributeValue(profile, attributeId)) + actionHitBonus;
    }

    public static int attributeValue(CharacterProfile profile, String attributeId) {
        return switch (attributeId) {
            case "body" -> profile.body;
            case "agility" -> profile.agility;
            case "mind" -> profile.mind;
            case "will" -> profile.will;
            default -> throw new IllegalArgumentException("Unknown attribute: " + attributeId);
        };
    }

    public static String raceName(String raceId) {
        if (raceId == null)
            return "";

        var provider = CharacterProfileProviders.provider();

        if (provider != null) {
            var name = provider.raceName(raceId);

            if (name != null && !name.isBlank())
                return name;
        }

        return raceId;
    }
}
