package com.mantodea.xteamy.ruleset.rules.interaction;

import com.mantodea.minecrpg.interaction.block.BlockInteractionHandler;
import com.mantodea.minecrpg.interaction.block.BlockInteractions;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class XTeamYDoorRegistration {
    private static final DeferredRegister<BlockInteractionHandler> HANDLERS =
        DeferredRegister.create(BlockInteractions.REGISTRY_KEY, XTeamYRuleset.MODID);

    private XTeamYDoorRegistration() {}

    public static void register(IEventBus bus) {
        HANDLERS.register("door", DoorInteractionHandler::new);
        HANDLERS.register(bus);
    }
}
