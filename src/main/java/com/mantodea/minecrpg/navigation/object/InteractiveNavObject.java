package com.mantodea.minecrpg.navigation.object;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public interface InteractiveNavObject {
    int id();

    long version();

    ArrayList<VoxelBox> boxes(AgentProfile profile);

    default ArrayList<NavConnector> connectors(AgentProfile profile) {
        return new ArrayList<>();
    }

    default ArrayList<NavPoint> interactionPoints() {
        return new ArrayList<>();
    }
}
