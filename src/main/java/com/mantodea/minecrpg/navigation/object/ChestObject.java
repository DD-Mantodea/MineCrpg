package com.mantodea.minecrpg.navigation.object;

import java.util.ArrayList;
import java.util.Objects;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class ChestObject implements NavObject {
    private final int id;

    private final VoxelBox box;

    private final NavPoint interactionPoint;

    private long version;

    public ChestObject(int id, VoxelBox box, NavPoint interactionPoint) {
        this.id = id;
        this.box = Objects.requireNonNull(box, "box cannot be null.");
        this.interactionPoint = Objects.requireNonNull(interactionPoint, "interactionPoint cannot be null.");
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
        var result = new ArrayList<VoxelBox>();

        result.add(box);

        return result;
    }

    @Override
    public ArrayList<NavPoint> interactionPoints() {
        var result = new ArrayList<NavPoint>();

        result.add(interactionPoint);

        return result;
    }
}

