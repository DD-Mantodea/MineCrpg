package com.mantodea.minecrpg.network;

import com.mantodea.minecrpg.ModState;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class ModToggleNetwork {
    private ModToggleNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(
            ModTogglePayload.TYPE,
            ModTogglePayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> ModState.setEnabled(payload.enabled()))
        );
    }
}
