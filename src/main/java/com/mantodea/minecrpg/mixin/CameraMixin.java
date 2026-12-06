package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mantodea.minecrpg.client.MineCrpgClient;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

@Mixin(Camera.class)
public abstract class CameraMixin {
    private static final double CAMERA_DISTANCE = 32.0;

    @Shadow 
    private boolean detached;

    @Shadow 
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void minecrpg$applyCamera(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        var state = MineCrpgClient.getRuntime()
            .getCameraSystem()
            .getState()
            .orElse(null);

        if (state == null)
            return;

        var minecraft = Minecraft.getInstance();
        
        if (minecraft.options.getCameraType() != CameraType.THIRD_PERSON_BACK)
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);

        
        var yaw = state.getInterpolatedYaw(partialTick);
        var pitch = state.getConfig().getPitch();
        
        var yawRadians = Math.toRadians(yaw);
        var pitchRadians = Math.toRadians(pitch);

        var horizontalDistance = CAMERA_DISTANCE * Math.cos(pitchRadians);

        var focus = state.getInterpolatedFocusPosition(partialTick);

        var cameraPosition = new Vec3(
            focus.x + horizontalDistance * Math.sin(yawRadians),
            focus.y + CAMERA_DISTANCE * Math.sin(pitchRadians),
            focus.z - horizontalDistance * Math.cos(yawRadians)
        );

        setRotation(yaw, pitch);
        setPosition(cameraPosition.x, cameraPosition.y, cameraPosition.z);

        this.detached = true;
    }
}
