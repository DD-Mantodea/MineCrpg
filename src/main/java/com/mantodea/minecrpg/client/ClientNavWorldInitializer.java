package com.mantodea.minecrpg.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public final class ClientNavWorldInitializer {
    private static final int HORIZONTAL_RADIUS = 100;

    private static final int VERTICAL_RADIUS = 10;

    private final ClientRuntime runtime;

    public ClientNavWorldInitializer(ClientRuntime runtime) {
        this.runtime = runtime;
    }

    public void initialize(ClientLevel level, Player player) {
        var pos = player.blockPosition();

        var min = new BlockPos(pos.getX() - HORIZONTAL_RADIUS, pos.getY() - VERTICAL_RADIUS, pos.getZ() - HORIZONTAL_RADIUS);

        var max = new BlockPos(pos.getX() + HORIZONTAL_RADIUS, pos.getY() + VERTICAL_RADIUS, pos.getZ() + HORIZONTAL_RADIUS);

        runtime.buildNavMesh(level, min, max);
    }
}
