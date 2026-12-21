package com.mantodea.minecrpg.engine.characterdata;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class CharacterDataSyncNetwork {
    private CharacterDataSyncNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CharacterDataSyncPayload.TYPE,
            CharacterDataSyncPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> CharacterDataSyncStore.update(payload.json()))
        );
    }
}
