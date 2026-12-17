package com.mantodea.minecrpg.engine.character;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.server.level.ServerPlayer;

public final class CharacterService {
    private CharacterService() {}

    public static CharacterProfile get(ServerPlayer player) {
        return CharacterStore.get(player);
    }

    public static CharacterProfile ensureFixed(ServerPlayer player) {
        var profile = CharacterRules.fixedProfile(
            player.getUUID(),
            player.getGameProfile().getName()
        );

        CharacterStore.save(player, profile);

        MineCrpg.LOGGER.info(
            "[MineCrpg-Character] fixed profile name={} race={} level={} attributes={}",
            profile.name,
            profile.raceId,
            profile.level,
            profile.attributes()
        );

        return profile;
    }
}
