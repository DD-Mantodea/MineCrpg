package com.mantodea.minecrpg.engine.action;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceLocation;
import com.mantodea.minecrpg.engine.character.CharacterSyncStore;

/**
 * Race -> default normal attack action. Rulesets register their mappings;
 * the framework only provides the unchanged generic fallback.
 */
public final class RacialActions {
    private static final Map<String, ResourceLocation> DEFAULTS = new HashMap<>();

    private RacialActions() {}

    public static void register(String raceId, ResourceLocation actionId) {
        if (raceId != null && actionId != null)
            DEFAULTS.put(raceId, actionId);
    }

    public static ResourceLocation defaultAttack(String raceId) {
        if (raceId == null)
            return ActionDefinitions.UNARMED_ATTACK_ID;

        return DEFAULTS.getOrDefault(raceId, ActionDefinitions.UNARMED_ATTACK_ID);
    }

    public static ResourceLocation defaultAttackForCurrentRace() {
        var profile = CharacterSyncStore.get();

        if (profile != null && profile.raceId != null)
            return defaultAttack(profile.raceId);

        return defaultAttack(null);
    }
}
