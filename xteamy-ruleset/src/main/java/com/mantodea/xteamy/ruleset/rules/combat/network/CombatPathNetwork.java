package com.mantodea.xteamy.ruleset.rules.combat.network;

import com.mantodea.xteamy.ruleset.client.CombatPathClientHandler;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class CombatPathNetwork {
    private CombatPathNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CombatPathPayload.TYPE,
            CombatPathPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> CombatPathClientHandler.handle(payload))
        );
    }
}
