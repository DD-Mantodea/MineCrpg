package com.mantodea.minecrpg.navigation.object;

import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class LadderObject implements NavObject {
    private final int id;

    private final NavPoint entry;

    private final NavPoint exit;

    private final double cost;

    private long version;

    public LadderObject(int id, NavPoint entry, NavPoint exit, double cost) {
        this.id = id;
        this.entry = entry;
        this.exit = exit;
        this.cost = cost;
    }

    @Override
    public int id() {
        return id;
    }

    @Override
    public long version() {
        return version;
    }

    @Override
    public ArrayList<VoxelBox> boxes(AgentProfile profile) {
        return new ArrayList<>();
    }

    @Override
    public ArrayList<NavConnector> connectors(AgentProfile profile) {
        var result = new ArrayList<NavConnector>();

        result.add(new NavConnector(id, entry, exit, cost));

        return result;
    }
}

