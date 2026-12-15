package com.mantodea.minecrpg.client.navigation;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

public final class ClientNavDataBuilder {
    public ClientNavData build(ClientLevel level, BlockPos min, BlockPos max) {
        var reader = new ClientCollisionReader();

        reader.start(level, min, max);

        while (true) {
            var snapshot = reader.tick();

            if (snapshot.isPresent())
                return new ClientNavData(snapshot.get(), reader.getDynamicBlockBoxes(), reader.getSpecialPathBlocks());
        }
    }
}
