package com.mantodea.minecrpg.engine.character;

import net.minecraft.server.level.ServerPlayer;

public final class CharacterStore {
    private static final String PLAYER_DATA_KEY = "minecrpg_character";

    private CharacterStore() {}

    public static CharacterProfile get(ServerPlayer player) {
        var data = player.getPersistentData();

        if (!data.contains(PLAYER_DATA_KEY))
            return null;

        return CharacterProfile.fromJson(data.getString(PLAYER_DATA_KEY));
    }

    public static void save(ServerPlayer player, CharacterProfile profile) {
        player.getPersistentData().putString(PLAYER_DATA_KEY, profile.toJson());
    }
}
