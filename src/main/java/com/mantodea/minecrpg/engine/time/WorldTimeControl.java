package com.mantodea.minecrpg.engine.time;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class WorldTimeControl {
    private static final Map<ResourceKey<Level>, Long> FROZEN_DAY_TIME = new HashMap<>();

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

            if (level instanceof ServerLevel serverLevel) {
                var frozen = FROZEN_DAY_TIME.computeIfAbsent(
                    level.dimension(),
                    ignored -> level.getDayTime()
                );

                if (serverLevel.getDayTime() != frozen)
                    serverLevel.setDayTime(frozen);

                serverLevel.setWeatherParameters(6000, 0, false, false);
            }
        }
    }

    public static void setDayTime(ServerLevel level, long dayTime) {
        if (level == null)
            throw new IllegalArgumentException("level is required");
        if (dayTime < 0)
            throw new IllegalArgumentException("dayTime cannot be negative");

        FROZEN_DAY_TIME.put(level.dimension(), dayTime);
        level.setDayTime(dayTime);
    }

    public static long frozenDayTime(ServerLevel level) {
        if (level == null)
            return 0;

        return FROZEN_DAY_TIME.getOrDefault(level.dimension(), level.getDayTime());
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
