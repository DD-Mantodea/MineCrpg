package com.mantodea.minecrpg.engine.script;

import java.util.UUID;

import net.minecraft.server.level.ServerLevel;

public record ScriptActionContext(
    ServerLevel level,
    UUID entityGuid,
    UUID actorGuid,
    String event
) {
}
