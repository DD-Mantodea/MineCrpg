package com.mantodea.xteamy.ruleset.client;

import com.google.gson.Gson;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudSnapshot;

public final class CombatHudStore {
    private static final Gson GSON = new Gson();

    private static volatile CombatHudSnapshot snapshot = CombatHudSnapshot.inactive();

    private CombatHudStore() {}

    public static CombatHudSnapshot get() {
        return snapshot;
    }

    public static void update(String json) {
        try {
            var next = GSON.fromJson(json, CombatHudSnapshot.class);

            if (next == null)
                return;

            snapshot = next;
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-CombatHUD] failed to decode snapshot", exception);
        }
    }

    public static void clear() {
        snapshot = CombatHudSnapshot.inactive();
    }
}
