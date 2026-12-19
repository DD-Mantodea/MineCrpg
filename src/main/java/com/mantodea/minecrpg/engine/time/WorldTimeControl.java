package com.mantodea.minecrpg.engine.time;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.minecraft.server.MinecraftServer;

public final class WorldTimeControl {
    private WorldTimeControl() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();

        for (var level : server.getAllLevels()) {
            var rules = level.getGameRules();

            disable(rules, GameRules.RULE_DAYLIGHT, server);
            disable(rules, GameRules.RULE_DOMOBSPAWNING, server);
            disable(rules, GameRules.RULE_DO_PATROL_SPAWNING, server);
            disable(rules, GameRules.RULE_DO_TRADER_SPAWNING, server);
            disable(rules, GameRules.RULE_DO_WARDEN_SPAWNING, server);
            disable(rules, GameRules.RULE_DOINSOMNIA, server);
            disable(rules, GameRules.RULE_WEATHER_CYCLE, server);

            if (level instanceof ServerLevel serverLevel)
                serverLevel.setWeatherParameters(6000, 0, false, false);
        }
    }

    private static void disable(
        GameRules rules,
        GameRules.Key<GameRules.BooleanValue> key,
        MinecraftServer server
    ) {
        var rule = rules.getRule(key);

        if (rule.get())
            rule.set(false, server);
    }
}
