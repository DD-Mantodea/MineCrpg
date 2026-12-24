package com.mantodea.minecrpg.engine.region;

import java.util.HashSet;
import java.util.UUID;

final class TriggerRuntime {
    final TriggerDefinition definition;
    final HashSet<UUID> occupants = new HashSet<>();
    boolean firedOnce;

    TriggerRuntime(TriggerDefinition definition, boolean firedOnce) {
        this.definition = definition;
        this.firedOnce = firedOnce;
    }
}
