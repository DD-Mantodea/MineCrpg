package com.mantodea.minecrpg.navigation.object;

import java.util.ArrayList;
import java.util.Objects;

import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

public final class DoorObject implements InteractiveNavObject {
    private final int id;

    private final ArrayList<VoxelBox> closedBoxes;

    private final ArrayList<VoxelBox> openBoxes;

    private boolean open;

    private long version;

    public DoorObject(int id, ArrayList<VoxelBox> closedBoxes, ArrayList<VoxelBox> openBoxes, boolean open) {
        this.id = id;
        this.closedBoxes = new ArrayList<>(Objects.requireNonNull(closedBoxes, "closedBoxes cannot be null."));
        this.openBoxes = new ArrayList<>(Objects.requireNonNull(openBoxes, "openBoxes cannot be null."));
        this.open = open;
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
        return open ? new ArrayList<>(openBoxes) : new ArrayList<>(closedBoxes);
    }

    public boolean isOpen() {
        return open;
    }

    public void setOpen(boolean open) {
        if (this.open != open) {
            this.open = open;

            version++;
        }
    }
}
