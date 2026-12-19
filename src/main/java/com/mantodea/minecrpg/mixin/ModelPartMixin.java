package com.mantodea.minecrpg.mixin;

import com.mantodea.minecrpg.client.animation.EmfAnimationCompat;
import com.mantodea.minecrpg.client.animation.FollowReference;
import com.mantodea.minecrpg.client.animation.IModelPartBridge;
import com.mantodea.minecrpg.client.animation.SavedPartPose;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements IModelPartBridge {
    @Unique
    @Nullable
    private ModelPart minecrpg$followTarget;

    @Unique
    @Nullable
    private FollowReference minecrpg$followReference;

    @Unique
    @Nullable
    private SavedPartPose minecrpg$unfollowedPose;

    @Override
    public void minecrpg$setFollowTarget(@Nullable ModelPart target, @Nullable FollowReference reference) {
        this.minecrpg$followTarget = target;
        this.minecrpg$followReference = reference;
    }

    @Override
    @Nullable
    public ModelPart minecrpg$getFollowTarget() {
        return this.minecrpg$followTarget;
    }

    @Override
    @Nullable
    public FollowReference minecrpg$getFollowReference() {
        return this.minecrpg$followReference;
    }

    @Inject(method = "translateAndRotate", at = @At("HEAD"))
    private void minecrpg$applyFollowTarget(PoseStack poseStack, CallbackInfo ci) {
        var target = this.minecrpg$followTarget;

        if (target == null)
            return;

        if (this.minecrpg$followReference == null) {
            target.translateAndRotate(poseStack);
        } else {
            var self = (ModelPart) (Object) this;
            this.minecrpg$unfollowedPose = SavedPartPose.of(self);
            EmfAnimationCompat.follow(self, target, this.minecrpg$followReference);
        }
    }

    @Inject(method = "translateAndRotate", at = @At("RETURN"))
    private void minecrpg$restoreUnfollowedPose(PoseStack poseStack, CallbackInfo ci) {
        if (this.minecrpg$unfollowedPose != null) {
            this.minecrpg$unfollowedPose.restore();
            this.minecrpg$unfollowedPose = null;
        }
    }
}
