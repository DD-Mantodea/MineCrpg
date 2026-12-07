package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.movement.navigation.NavigationPath;
import net.minecraft.client.multiplayer.ClientLevel;

public final class PathPreviewState {
    private ClientLevel level;

    private NavigationPath path;

    public void setPath(ClientLevel level, NavigationPath path) {
        if (level == null || path == null)
            throw new IllegalArgumentException("Level and path cannot be null");

        this.level = level;
        this.path = path;
    }

    public NavigationPath getPath(ClientLevel level) {
        if (level == null || this.level != level)
            return null;

        return path;
    }

    public void clear() {
        level = null;
        path = null;
    }
}
