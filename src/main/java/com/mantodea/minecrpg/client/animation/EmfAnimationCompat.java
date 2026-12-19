package com.mantodea.minecrpg.client.animation;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mantodea.minecrpg.mixin.EmfModelPartVanillaAccessor;
import com.mantodea.minecrpg.mixin.ModelPartAccessor;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import traben.entity_model_features.EMFAnimationApi;
import traben.entity_model_features.models.IEMFModel;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;

/**
 * EMF / Player Animator arbitration adapted from EPC's EMFCompat.
 * Only Player Animator sources are relevant to MineCrpg.
 */
public final class EmfAnimationCompat {
    private static final PlayerBodyPart[] LEGS = {PlayerBodyPart.LEFT_LEG, PlayerBodyPart.RIGHT_LEG};

    private static final Map<UUID, List<ModelPart>> FOLLOWED_PARTS = new HashMap<>();
    private static final Map<UUID, List<SavedPartPose>> BAKED_POSES = new HashMap<>();

    @Nullable
    private static FollowReference legReference;

    private EmfAnimationCompat() {}

    public static void clearCache() {
        AnimatedParts.clearCache();
        FOLLOWED_PARTS.clear();
        BAKED_POSES.clear();
        legReference = null;
    }

    public static void pause(LivingEntity entity, EntityModel<?> model) {
        if (!EMFAnimationApi.isModelAnimatedByEMF(model))
            return;

        var animatorParts = AnimatedParts.isActive(entity) ? AnimatedParts.get(entity) : Set.<PlayerBodyPart>of();

        if (animatorParts.isEmpty())
            return;

        var root = ((IEMFModel) model).emf$getEMFRootModel();

        if (root == null)
            return;

        var drivenParts = EnumSet.copyOf(animatorParts);
        var headUnclaimed = !drivenParts.contains(PlayerBodyPart.HEAD);
        var torsoDriven = drivenParts.contains(PlayerBodyPart.TORSO);

        if (headUnclaimed && torsoDriven)
            drivenParts.add(PlayerBodyPart.HEAD);

        var partsByName = partsByName(root);
        setFollowTargets(entity, drivenParts, animatorParts, partsByName);

        var partsToPause = new ArrayList<ModelPart>();

        for (var part : drivenParts)
            collectParts(partsByName, part, partsToPause);

        for (var index = partsToPause.size() - 1; index >= 0; index--)
            addDescendants(partsToPause.get(index), partsToPause);

        if (!partsToPause.isEmpty())
            EMFAnimationApi.pauseCustomAnimationsForThesePartsOfEntity(
                EMFAnimationApi.emfEntityOf(entity),
                partsToPause.toArray(ModelPart[]::new)
            );
    }

    public static void bakeFollowTransforms(LivingEntity entity) {
        legReference = null;
        var followed = FOLLOWED_PARTS.get(entity.getUUID());

        if (followed == null)
            return;

        var saved = new ArrayList<SavedPartPose>();

        for (var part : followed) {
            var bridge = (IModelPartBridge) (Object) part;
            var target = bridge.minecrpg$getFollowTarget();

            if (target != null) {
                saved.add(SavedPartPose.of(part));
                follow(part, target, bridge.minecrpg$getFollowReference());
                bridge.minecrpg$setFollowTarget(null, null);
            }
        }

        if (!saved.isEmpty())
            BAKED_POSES.put(entity.getUUID(), saved);
    }

    public static void follow(ModelPart part, ModelPart target, @Nullable FollowReference reference) {
        if (reference != null && reference.isCaptured())
            return;

        var rotation = new Quaternionf().rotationZYX(target.zRot, target.yRot, target.xRot);
        var scale = new Vector3f(target.xScale, target.yScale, target.zScale);
        var origin = new Vector3f(target.x, target.y, target.z);

        if (reference != null) {
            rotation.mul(new Quaternionf().rotationZYX(reference.zRot, reference.yRot, reference.xRot).conjugate());
            scale.set(ratio(scale.x, reference.xScale), ratio(scale.y, reference.yScale), ratio(scale.z, reference.zScale));
            origin.sub(rotation.transform(new Vector3f(reference.x, reference.y, reference.z).mul(scale)));
        }

        var pivot = rotation.transform(new Vector3f(part.x, part.y, part.z).mul(scale)).add(origin);
        part.x = pivot.x;
        part.y = pivot.y;
        part.z = pivot.z;

        var own = new Quaternionf().rotationZYX(part.zRot, part.yRot, part.xRot);

        if (reference != null && reference.recordsPackPose())
            own.mul(turnAroundVertical(own).conjugate());

        rotation.mul(own);
        var euler = eulerAnglesZYX(rotation);
        part.xRot = euler.x;
        part.yRot = euler.y;
        part.zRot = euler.z;
        part.xScale = part.xScale * scale.x;
        part.yScale = part.yScale * scale.y;
        part.zScale = part.zScale * scale.z;
    }

    public static void resume(LivingEntity entity) {
        legReference = null;
        var saved = BAKED_POSES.remove(entity.getUUID());

        if (saved != null)
            saved.forEach(SavedPartPose::restore);

        var followed = FOLLOWED_PARTS.remove(entity.getUUID());

        if (followed != null) {
            for (var part : followed)
                ((IModelPartBridge) (Object) part).minecrpg$setFollowTarget(null, null);
        }

        EMFAnimationApi.resumeAllCustomAnimationsForEntity(EMFAnimationApi.emfEntityOf(entity));
    }

    private static void setFollowTargets(
        LivingEntity entity,
        Set<PlayerBodyPart> drivenParts,
        Set<PlayerBodyPart> animatorParts,
        Map<String, EMFModelPartVanilla> partsByName
    ) {
        var body = partsByName.get("body");

        if (body == null)
            return;

        ModelPart bodyPart = body;
        var torsoDriven = drivenParts.contains(PlayerBodyPart.TORSO);
        var followed = new ArrayList<ModelPart>();
        var candidates = new ArrayList<ModelPart>();

        if (!torsoDriven) {
            for (var part : drivenParts) {
                if (part == PlayerBodyPart.HEAD || part == PlayerBodyPart.LEFT_ARM || part == PlayerBodyPart.RIGHT_ARM)
                    addFollowers(partsByName, part, bodyPart, null, followed, candidates);
            }
        }

        var legsCanFollow = !entity.isPassenger() && !entity.isVisuallySwimming() && !entity.isFallFlying();
        FollowReference reference = null;

        for (var leg : LEGS) {
            if (legsCanFollow && (torsoDriven ? !drivenParts.contains(leg) : false)) {
                if (reference == null)
                    reference = new FollowReference(bodyPart, torsoDriven);

                addFollowers(partsByName, leg, bodyPart, reference, followed, candidates);
            }
        }

        legReference = reference;

        if (!followed.isEmpty())
            FOLLOWED_PARTS.put(entity.getUUID(), followed);
    }

    private static void addFollowers(
        Map<String, EMFModelPartVanilla> partsByName,
        PlayerBodyPart part,
        ModelPart bodyPart,
        @Nullable FollowReference reference,
        List<ModelPart> followed,
        List<ModelPart> candidates
    ) {
        candidates.clear();
        collectParts(partsByName, part, candidates);

        for (var candidate : candidates) {
            if (!isDescendantOrSelf(bodyPart, candidate) && !isCovered(followed, candidate)) {
                ((IModelPartBridge) (Object) candidate).minecrpg$setFollowTarget(bodyPart, reference);
                followed.add(candidate);
            }
        }
    }

    private static boolean isCovered(List<ModelPart> followed, ModelPart candidate) {
        for (var ancestor : followed) {
            if (isDescendantOrSelf(ancestor, candidate))
                return true;
        }

        return false;
    }

    private static boolean isDescendantOrSelf(ModelPart parent, ModelPart child) {
        if (parent == child)
            return true;

        for (var part : ((ModelPartAccessor) (Object) parent).minecrpg$getChildren().values()) {
            if (isDescendantOrSelf(part, child))
                return true;
        }

        return false;
    }

    private static void addDescendants(ModelPart part, List<ModelPart> out) {
        for (var child : ((ModelPartAccessor) (Object) part).minecrpg$getChildren().values()) {
            if (!out.contains(child))
                out.add(child);

            addDescendants(child, out);
        }
    }

    private static void collectParts(
        Map<String, EMFModelPartVanilla> partsByName,
        PlayerBodyPart part,
        List<ModelPart> out
    ) {
        switch (part) {
            case HEAD -> {
                addByName(partsByName, "head", out);
                addByName(partsByName, "hat", out);
            }
            case TORSO -> {
                addByName(partsByName, "body", out);
                addByName(partsByName, "jacket", out);
            }
            case RIGHT_ARM -> {
                addByName(partsByName, "right_arm", out);
                addByName(partsByName, "right_sleeve", out);
            }
            case LEFT_ARM -> {
                addByName(partsByName, "left_arm", out);
                addByName(partsByName, "left_sleeve", out);
            }
            case RIGHT_LEG -> {
                addByName(partsByName, "right_leg", out);
                addByName(partsByName, "right_pants", out);
            }
            case LEFT_LEG -> {
                addByName(partsByName, "left_leg", out);
                addByName(partsByName, "left_pants", out);
            }
        }
    }

    private static void addByName(Map<String, EMFModelPartVanilla> partsByName, String name, List<ModelPart> out) {
        var part = partsByName.get(name);

        if (part != null && !out.contains(part))
            out.add(part);
    }

    private static Map<String, EMFModelPartVanilla> partsByName(EMFModelPartRoot root) {
        var byName = new HashMap<String, EMFModelPartVanilla>();

        for (var part : root.getAllVanillaPartsEMF())
            byName.put(((EmfModelPartVanillaAccessor) part).minecrpg$getName(), part);

        return byName;
    }

    private static Quaternionf turnAroundVertical(Quaternionf rotation) {
        var length = (float) Math.sqrt(rotation.y * rotation.y + rotation.w * rotation.w);

        return length < 1.0E-6F
            ? new Quaternionf()
            : new Quaternionf(0.0F, rotation.y / length, 0.0F, rotation.w / length);
    }

    private static float ratio(float scale, float referenceScale) {
        return referenceScale == 0.0F ? 1.0F : scale / referenceScale;
    }

    private static Vector3f eulerAnglesZYX(Quaternionf q) {
        return new Vector3f(
            (float) Math.atan2(2.0 * (q.w * q.x + q.y * q.z), 1.0 - 2.0 * (q.x * q.x + q.y * q.y)),
            (float) Math.asin(Math.max(-1.0, Math.min(1.0, 2.0 * (q.w * q.y - q.z * q.x)))),
            (float) Math.atan2(2.0 * (q.w * q.z + q.x * q.y), 1.0 - 2.0 * (q.y * q.y + q.z * q.z))
        );
    }
}
