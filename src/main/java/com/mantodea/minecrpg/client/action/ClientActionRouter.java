package com.mantodea.minecrpg.client.action;

import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

public final class ClientActionRouter {
    private static volatile ClientActionHandler handler;

    private ClientActionRouter() {}

    public static void register(ClientActionHandler value) {
        if (value == null)
            throw new IllegalArgumentException("client action handler is required");
        if (handler != null)
            throw new IllegalStateException("client action handler is already registered");

        handler = value;
    }

    public static void requestAttack(NpcEntity npc) {
        var value = handler;

        if (value != null)
            value.requestAttack(npc);
    }

    public static void requestGroundAttack(ClientLevel level, Vec3 target) {
        var value = handler;

        if (value != null)
            value.requestGroundAttack(level, target);
    }

    public static void requestEmptyAttack() {
        var value = handler;

        if (value != null)
            value.requestEmptyAttack();
    }
}
