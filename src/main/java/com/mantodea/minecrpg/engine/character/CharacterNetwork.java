package com.mantodea.minecrpg.engine.character;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class CharacterNetwork {
    private CharacterNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
            CharacterSyncPayload.TYPE,
            CharacterSyncPayload.STREAM_CODEC,
            CharacterNetwork::handleSync
        );
    }

    public static void sendSync(ServerPlayer player) {
        var profile = CharacterStore.get(player);

        if (profile == null)
            return;

        PacketDistributor.sendToPlayer(player, new CharacterSyncPayload(profile.toJson()));
    }

    private static void handleSync(CharacterSyncPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> CharacterSyncStore.update(payload.json()));
    }
}
