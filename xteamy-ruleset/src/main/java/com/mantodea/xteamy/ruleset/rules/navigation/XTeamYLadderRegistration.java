package com.mantodea.xteamy.ruleset.rules.navigation;

import com.mantodea.minecrpg.specialpath.SpecialNavigationHandler;
import com.mantodea.minecrpg.specialpath.SpecialNavigationRegistry;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class XTeamYLadderRegistration {
    private static final DeferredRegister<SpecialNavigationHandler> HANDLERS =
        DeferredRegister.create(SpecialNavigationRegistry.REGISTRY_KEY, XTeamYRuleset.MODID);

    private XTeamYLadderRegistration() {}

    public static void register(IEventBus bus) {
        HANDLERS.register("ladder", LadderSpecialPathHandler::new);
        HANDLERS.register(bus);
    }
}
