package com.mantodea.minecrpg.navigation.object;

import java.util.ArrayList;
import java.util.Objects;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class BoxObject implements MovableNavObject {
    private final int id;

    private VoxelBox box;

    private NavPoint position;

    private long version;

    public BoxObject(int id, VoxelBox box) {
        this.id = id;
        this.box = Objects.requireNonNull(box, "box cannot be null.");
        this.position = new NavPoint((box.minX() + box.maxX()) / 2.0, box.minY(), (box.minZ() + box.maxZ()) / 2.0);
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
    public NavPoint position() {
        return position;
    }

    @Override
    public void setPosition(NavPoint position) {
        this.position = Objects.requireNonNull(position, "position cannot be null.");

        version++;
    }
}
