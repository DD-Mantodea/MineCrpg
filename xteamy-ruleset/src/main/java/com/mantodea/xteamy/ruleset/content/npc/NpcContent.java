package com.mantodea.xteamy.ruleset.content.npc;

import com.mantodea.minecrpg.engine.npc.NpcAnimationProfile;
import com.mantodea.minecrpg.engine.npc.NpcType;
import com.mantodea.minecrpg.engine.npc.NpcTypes;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class NpcContent {
    private static final DeferredRegister<NpcType> NPC_TYPES =
        DeferredRegister.create(NpcTypes.REGISTRY_KEY, XTeamYRuleset.MODID);

    public static final ResourceLocation BANDIT_ID = id("bandit");

    public static final ResourceLocation GUARD_ID = id("guard");

    public static final ResourceLocation VILLAGER_ID = id("villager");

    static {
        NPC_TYPES.register(
            "bandit",
            () -> new NpcType(
                BANDIT_ID,
                "xteamy_ruleset.npc.bandit",
                NpcAnimationProfile.betterCombat(
                    ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
                )
            )
        );

        NPC_TYPES.register(
            "guard",
            () -> new NpcType(
                GUARD_ID,
                "xteamy_ruleset.npc.guard",
                NpcAnimationProfile.betterCombat(
                    ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right")
                )
            )
        );

        NPC_TYPES.register(
            "villager",
            () -> new NpcType(
                VILLAGER_ID,
                "xteamy_ruleset.npc.villager",
                NpcAnimationProfile.vanillaMob(ResourceLocation.withDefaultNamespace("villager"))
            )
        );
    }

    private NpcContent() {}

    public static void register(IEventBus modEventBus) {
        NPC_TYPES.register(modEventBus);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, path);
    }
}
