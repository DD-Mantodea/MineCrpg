package com.mantodea.xteamy.ruleset;

import com.mojang.logging.LogUtils;

import com.mantodea.xteamy.ruleset.client.XTeamYClientEvents;
import com.mantodea.xteamy.ruleset.content.attribute.TemporaryAttributeFixture;
import com.mantodea.xteamy.ruleset.content.item.ItemActionDefaults;
import com.mantodea.xteamy.ruleset.content.npc.NpcContent;
import com.mantodea.xteamy.ruleset.rules.action.RacialActionRules;
import com.mantodea.xteamy.ruleset.rules.character.XTeamYCharacterRules;
import com.mantodea.xteamy.ruleset.rules.damage.SlashingTraitRules;
import com.mantodea.xteamy.ruleset.rules.turn.XTeamYTurnRules;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("xteamy_ruleset")
public final class XTeamYRuleset {
    public static final String MODID = "xteamy_ruleset";

    public XTeamYRuleset(IEventBus modEventBus) {
        NpcContent.register(modEventBus);
        ItemActionDefaults.register();
        XTeamYCharacterRules.register();
        RacialActionRules.register();
        SlashingTraitRules.register();
        XTeamYTurnRules.register();
        TemporaryAttributeFixture.register();

        if (FMLEnvironment.dist == Dist.CLIENT)
            XTeamYClientEvents.registerHudLayers();

        LogUtils.getLogger().info("XTeamY ruleset addon loaded");
    }
}
