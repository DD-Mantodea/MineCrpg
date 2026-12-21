package com.mantodea.minecrpg.client.navigation;

import java.util.Optional;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

public final class ClientNavDataBuilder {
    private ClientCollisionReader reader;

    private boolean active;

    public void start(ClientLevel level, BlockPos min, BlockPos max) {
        reader = new ClientCollisionReader();
        reader.start(level, min, max);
        active = true;
    }

    public Optional<ClientNavData> tick() {
        if (!active || reader == null)
            return Optional.empty();

        var snapshot = reader.tick();

        if (snapshot.isPresent()) {
            active = false;
            return Optional.of(new ClientNavData(
                snapshot.get(),
                reader.getDynamicBlockBoxes(),
                reader.getSpecialPathBlocks()
            ));
        }

        return Optional.empty();
    }

    public boolean isActive() {
        return active;
    }

    public void cancel() {
        active = false;
        reader = null;
    }

}
