package com.mantodea.minecrpg.mixin;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mantodea.minecrpg.camera.CameraCollisionResolver;
import com.mantodea.minecrpg.camera.CameraPoseCalculator;
import com.mantodea.minecrpg.client.MineCrpgClient;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    @Final 
    private Vector3f forwards;

    @Shadow 
    @Final 
    private Vector3f left;

    @Shadow 
    @Final 
    private Vector3f up;

    @Shadow 
    @Final 
    private Quaternionf rotation;

    @Shadow 
    private boolean detached;

    @Shadow 
    protected abstract void setPosition(double x, double y, double z);

    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "setup", at = @At("TAIL"))
    private void minecrpg$applyCamera(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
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
        var pitch = state.getInterpolatedPitch(partialTick);
        var cameraDistance = state.getInterpolatedZoom(partialTick);
        var focus = state.getInterpolatedFocusPosition(partialTick);

        var desiredPosition = CameraPoseCalculator.calculate(focus, yaw, pitch, cameraDistance);

        var actualDistance = (float) CameraCollisionResolver.resolveDistance(level, entity, focus, desiredPosition, cameraDistance);

        var position = CameraPoseCalculator.calculate(focus, yaw, pitch, actualDistance);

        setPosition(position.x, position.y, position.z);

        setRotation(yaw, pitch);

        forwards.set(0, 0, -1.0f).rotate(rotation);
        left.set(-1.0f, 0, 0).rotate(rotation);
        up.set(0, 1.0f, 0).rotate(rotation);

        this.detached = true;
    }
}
