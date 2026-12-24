package com.mantodea.xteamy.ruleset;

import com.mojang.logging.LogUtils;

import com.mantodea.xteamy.ruleset.client.XTeamYClientEvents;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.content.item.ItemActionDefaults;
import com.mantodea.xteamy.ruleset.content.npc.NpcContent;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActions;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionRequestRouter;
import com.mantodea.xteamy.ruleset.rules.combat.network.CombatHudNetwork;
import com.mantodea.xteamy.ruleset.rules.combat.network.CombatHudSync;
import com.mantodea.xteamy.ruleset.rules.combat.network.CombatPathNetwork;
import com.mantodea.xteamy.ruleset.rules.combat.XTeamYCombatActionHandler;
import com.mantodea.xteamy.ruleset.rules.combat.ScriptCombatActions;
import com.mantodea.xteamy.ruleset.rules.combat.RulesetCombatActionResolver;
import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiScriptHost;
import com.mantodea.xteamy.ruleset.rules.damage.SlashingTraitRules;
import com.mantodea.xteamy.ruleset.rules.interaction.XTeamYDoorRegistration;
import com.mantodea.xteamy.ruleset.rules.navigation.XTeamYLadderRegistration;
import com.mantodea.xteamy.ruleset.rules.time.XTeamYWorldTimePolicy;
import com.mantodea.xteamy.ruleset.rules.turn.XTeamYTurnRules;
import com.mantodea.xteamy.ruleset.rules.RulesetLifecycle;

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
        XTeamYActionDefinitions.register(XTeamYActions.REGISTRY);
        ItemActionDefaults.register();
        SlashingTraitRules.register();
        XTeamYTurnRules.register();
        XTeamYWorldTimePolicy.register();
        XTeamYDoorRegistration.register(modEventBus);
        XTeamYLadderRegistration.register(modEventBus);
        ActionRequestRouter.register(new XTeamYCombatActionHandler());
        ScriptCombatActions.register();
        LuaAiScriptHost.registerResolver(new RulesetCombatActionResolver());
        modEventBus.addListener(CombatHudNetwork::register);
        modEventBus.addListener(CombatPathNetwork::register);
        NeoForge.EVENT_BUS.addListener(CombatHudSync::onServerTick);
        NeoForge.EVENT_BUS.addListener(RulesetLifecycle::onServerStopping);
        XTeamYCharacterFields.register();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            XTeamYClientEvents.registerHudLayers();
        }

        LogUtils.getLogger().info("XTeamY ruleset addon loaded");
    }
}
