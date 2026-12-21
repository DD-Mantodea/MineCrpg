package com.mantodea.minecrpg.animation;

import com.mantodea.minecrpg.client.animation.ClientAnimationDispatcher;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class AnimationNetwork {
    private AnimationNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            EntityAnimationPayload.TYPE,
            EntityAnimationPayload.STREAM_CODEC,
            (payload, context) -> context.enqueueWork(() -> ClientAnimationDispatcher.handle(payload))
        );
    }
}
