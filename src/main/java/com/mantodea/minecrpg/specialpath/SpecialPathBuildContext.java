package com.mantodea.minecrpg.specialpath;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.world.CollisionSource;

public record SpecialPathBuildContext(CollisionSource source, AgentProfile profile) {}
