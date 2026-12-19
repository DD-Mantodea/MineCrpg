package com.mantodea.minecrpg.client.render;

import com.mantodea.minecrpg.client.animation.NpcAnimationClient;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import dev.kosmx.playerAnim.api.layered.KeyframeAnimationPlayer;
import dev.kosmx.playerAnim.core.util.Vec3f;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Humanoid NPC model that overlays Player Animator keyframe channels (used by
 * Better Combat and project custom animations) after vanilla setup.
 */
final class NpcAnimationModel extends HumanoidModel<NpcEntity> {
    NpcAnimationModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(
        NpcEntity entity,
        float limbSwing,
        float limbSwingAmount,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        var animation = NpcAnimationClient.get(entity.getId());

        if (animation == null || !animation.isActive())
            return;

        animation.setupAnim(0.0F);

        apply(animation, "head", head);
        apply(animation, "body", body);
        apply(animation, "rightArm", rightArm);
        apply(animation, "leftArm", leftArm);
        apply(animation, "rightLeg", rightLeg);
        apply(animation, "leftLeg", leftLeg);

        hat.copyFrom(head);
    }

    private static void apply(KeyframeAnimationPlayer animation, String channel, ModelPart part) {
        var bodyPart = animation.bodyParts.get(channel);

        if (bodyPart == null)
            return;

        var rotation = bodyPart.getBodyRotation(Vec3f.ZERO);
        part.xRot += rotation.getX();
        part.yRot += rotation.getY();
        part.zRot += rotation.getZ();
    }
}
