package com.mantodea.minecrpg.engine.region;

import net.neoforged.bus.api.Event;

public final class SpawnEvents {
    private SpawnEvents() {}

    public static final class Spawned extends Event {
        private final SpawnedEntity spawned;

        public Spawned(SpawnedEntity spawned) {
            this.spawned = spawned;
        }

        public SpawnedEntity spawned() {
            return spawned;
        }
    }

    public static final class Despawned extends Event {
        private final SpawnedEntity spawned;

        public Despawned(SpawnedEntity spawned) {
            this.spawned = spawned;
        }

        public SpawnedEntity spawned() {
            return spawned;
        }
    }
}
