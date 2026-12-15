package com.mantodea.minecrpg.client;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;

public final class ClientCameraViewController {
    private CameraType previousCameraType;

    private boolean active;

    public void activate() {
        if (active)
            return;

        var minecraft = Minecraft.getInstance();

        previousCameraType = minecraft.options.getCameraType();

        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        active = true;
    }

    public void deactivate() {
        if (!active)
            return;

        Minecraft.getInstance().options.setCameraType(previousCameraType);

        previousCameraType = null;

        active = false;
    }

    public void enforceThirdPerson() {
        if (!active)
            return;

        var options = Minecraft.getInstance().options;

        if (options.getCameraType() != CameraType.THIRD_PERSON_BACK)
            options.setCameraType(CameraType.THIRD_PERSON_BACK);
    }
}
