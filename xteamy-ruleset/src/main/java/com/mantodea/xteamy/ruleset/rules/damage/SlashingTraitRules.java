package com.mantodea.xteamy.ruleset.rules.damage;

import com.mantodea.xteamy.ruleset.rules.action.BonusDamageProviders;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;

import net.minecraft.resources.ResourceLocation;

public final class SlashingTraitRules {
    private SlashingTraitRules() {}

    public static void register() {
        BonusDamageProviders.register(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "slashing_trait"),
            new XTeamYSlashingBonusDamageProvider()
        );
    }
}
