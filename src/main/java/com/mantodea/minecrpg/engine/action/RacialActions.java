package com.mantodea.minecrpg.engine.action;

import java.util.Map;

import com.mantodea.minecrpg.engine.character.CharacterRules;

import net.minecraft.resources.ResourceLocation;
import com.mantodea.minecrpg.engine.character.CharacterSyncStore;

/**
 * Race -> default normal attack action. New races can be added without
 * changing the action registry or the equipment scanner.
 */
public final class RacialActions {
    private static final Map<String, ResourceLocation> DEFAULTS = Map.of(
        "werewolf", ActionDefinitions.CLAW_ATTACK_ID,
        "minecrpg:werewolf", ActionDefinitions.CLAW_ATTACK_ID,
        "狼人", ActionDefinitions.CLAW_ATTACK_ID
    );

    private RacialActions() {}

    public static ResourceLocation defaultAttack(String raceId) {
        if (raceId == null)
            return ActionDefinitions.UNARMED_ATTACK_ID;

        return DEFAULTS.getOrDefault(raceId, ActionDefinitions.UNARMED_ATTACK_ID);
    }

    public static ResourceLocation defaultAttackForCurrentRace() {
        var profile = CharacterSyncStore.get();

        if (profile != null && profile.raceId != null)
            return defaultAttack(profile.raceId);

        return defaultAttack(CharacterRules.FIXED_RACE_ID);
    }
}
