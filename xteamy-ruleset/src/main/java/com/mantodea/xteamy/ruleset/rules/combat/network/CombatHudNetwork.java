package com.mantodea.xteamy.ruleset.rules.combat.network;

import com.mantodea.xteamy.ruleset.client.CombatHudStore;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class CombatHudNetwork {
    private CombatHudNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CombatHudPayload.TYPE,
            CombatHudPayload.STREAM_CODEC,
            CombatHudNetwork::handle
        );
    }

    private static void handle(CombatHudPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> CombatHudStore.update(payload.json()));
    }
}
