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

    




    public boolean isReady(ClientLevel level, Player player) {
        var pos = player.blockPosition();
        var minChunkX = (pos.getX() - HORIZONTAL_RADIUS) >> 4;
        var maxChunkX = (pos.getX() + HORIZONTAL_RADIUS) >> 4;
        var minChunkZ = (pos.getZ() - HORIZONTAL_RADIUS) >> 4;
        var maxChunkZ = (pos.getZ() + HORIZONTAL_RADIUS) >> 4;

        for (var chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (var chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!level.getChunkSource().hasChunk(chunkX, chunkZ))
                    return false;
            }
        }

        return true;
    }

    public void initialize(ClientLevel level, Player player) {
        var pos = player.blockPosition();

        var min = new BlockPos(pos.getX() - HORIZONTAL_RADIUS, pos.getY() - VERTICAL_RADIUS, pos.getZ() - HORIZONTAL_RADIUS);

        var max = new BlockPos(pos.getX() + HORIZONTAL_RADIUS, pos.getY() + VERTICAL_RADIUS, pos.getZ() + HORIZONTAL_RADIUS);

        runtime.startNavMeshBuild(level, min, max);
    }
}
