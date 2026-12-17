package com.mantodea.minecrpg.engine.character;

import com.mantodea.minecrpg.MineCrpg;

public final class CharacterSyncStore {
    private static volatile CharacterProfile profile;

    private static volatile long revision;

    private CharacterSyncStore() {}

    public static CharacterProfile get() {
        return profile;
    }

    public static long revision() {
        return revision;
    }

    public static void update(String json) {
        try {
            var next = CharacterProfile.fromJson(json);

            if (next == null)
                return;

            profile = next;
            revision++;

            MineCrpg.LOGGER.info(
                "[MineCrpg-Character] synced name={} race={} level={}",
                next.name,
                next.raceId,
                next.level
            );
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-Character] failed to decode profile", exception);
        }
    }

    public static void clear() {
        profile = null;
        revision++;
    }
}
