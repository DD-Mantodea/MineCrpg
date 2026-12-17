package com.mantodea.minecrpg.engine.character;

import java.util.UUID;

public final class CharacterRules {
    public static final String FIXED_RACE_ID = "half_elf";

    public static final int FIXED_LEVEL = 3;

    public static final int FIXED_BODY = 4;

    public static final int FIXED_AGILITY = 3;

    public static final int FIXED_MIND = 3;

    public static final int FIXED_WILL = 4;

    public static final int FIXED_DEFENSE = 18;

    private CharacterRules() {}

    public static CharacterProfile fixedProfile(UUID playerId, String playerName) {
        var profile = new CharacterProfile();
        profile.playerId = playerId;
        profile.name = playerName;
        profile.raceId = FIXED_RACE_ID;
        profile.level = FIXED_LEVEL;
        profile.body = FIXED_BODY;
        profile.agility = FIXED_AGILITY;
        profile.mind = FIXED_MIND;
        profile.will = FIXED_WILL;
        profile.defense = FIXED_DEFENSE;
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

        return switch (raceId) {
            case FIXED_RACE_ID, "minecrpg:half_elf", "半高精灵" -> "半高精灵";
            default -> raceId;
        };
    }
}
