package com.mantodea.xteamy.ruleset.rules.time;

import java.util.HashMap;
import java.util.Map;

import com.mantodea.minecrpg.engine.time.WorldTimeControl;
import com.mantodea.minecrpg.engine.time.WorldTimePolicy;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

public final class XTeamYWorldTimePolicy implements WorldTimePolicy {
    private static final Map<ResourceKey<Level>, Long> FROZEN_DAY_TIME = new HashMap<>();

    public static void register() {
        WorldTimeControl.register(new XTeamYWorldTimePolicy());
    }

    @Override
    public void onServerTick(MinecraftServer server) {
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
                var frozen = FROZEN_DAY_TIME.computeIfAbsent(level.dimension(), ignored -> level.getDayTime());

                if (serverLevel.getDayTime() != frozen)
                    serverLevel.setDayTime(frozen);

                serverLevel.setWeatherParameters(6000, 0, false, false);
            }
        }
    }

    @Override
    public void clear() {
        FROZEN_DAY_TIME.clear();
    }

    private static void disable(GameRules rules, GameRules.Key<GameRules.BooleanValue> key, MinecraftServer server) {
        var rule = rules.getRule(key);

        if (rule.get())
            rule.set(false, server);
    }
}
