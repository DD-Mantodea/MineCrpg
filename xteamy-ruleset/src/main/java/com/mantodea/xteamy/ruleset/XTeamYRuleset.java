package com.mantodea.xteamy.ruleset;

import com.mojang.logging.LogUtils;

import com.mantodea.xteamy.ruleset.client.XTeamYClientEvents;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.content.item.ItemActionDefaults;
import com.mantodea.xteamy.ruleset.content.npc.NpcContent;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActions;
import com.mantodea.xteamy.ruleset.rules.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionRequestRouter;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudNetwork;
import com.mantodea.xteamy.ruleset.rules.combat.CombatTurnService;
import com.mantodea.xteamy.ruleset.rules.combat.CombatHudSync;
import com.mantodea.xteamy.ruleset.rules.combat.XTeamYCombatActionHandler;
import com.mantodea.xteamy.ruleset.rules.damage.SlashingTraitRules;
import com.mantodea.xteamy.ruleset.rules.turn.XTeamYTurnRules;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod("xteamy_ruleset")
public final class XTeamYRuleset {
    public static final String MODID = "xteamy_ruleset";

    public XTeamYRuleset(IEventBus modEventBus) {
        NpcContent.register(modEventBus);
        ActionDefinitions.register(XTeamYActions.REGISTRY);
        ItemActionDefaults.register();
        SlashingTraitRules.register();
        XTeamYTurnRules.register();
        CombatTurnService.register();
        ActionRequestRouter.register(new XTeamYCombatActionHandler());
        modEventBus.addListener(CombatHudNetwork::register);
        NeoForge.EVENT_BUS.addListener(CombatHudSync::onServerTick);
        XTeamYCharacterFields.register();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            modEventBus.addListener(XTeamYClientEvents::registerPayloads);
            XTeamYClientEvents.registerHudLayers();
        }

        LogUtils.getLogger().info("XTeamY ruleset addon loaded");
    }
}
