package com.mantodea.minecrpg.engine.ai;

import java.util.List;

import com.mantodea.minecrpg.engine.ai.combat.CombatWaitModule;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAiRegistry;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatProfile;

import net.minecraft.resources.ResourceLocation;

public final class NpcAiTestProfiles {
    private NpcAiTestProfiles() {}

    public static void register() {
        var idleJob = NpcJob.builder(id("debug_idle_job"))
            .priority(0)
            .loop(true)
            .step(() -> new WaitTask(20))
            .build();

        var idleActivity = new NpcActivity(
            id("debug_idle_activity"),
            0,
            mind -> true,
            List.of(idleJob)
        );

        NpcAiRegistry.register(new NpcAiProfile(
            id("debug_idle"),
            idleActivity,
            List.of(idleActivity),
            List.of()
        ));

        NpcCombatAiRegistry.register(new NpcCombatProfile(
            id("debug_combat"),
            List.of(() -> new CombatWaitModule(1))
        ));
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", path);
    }
}
