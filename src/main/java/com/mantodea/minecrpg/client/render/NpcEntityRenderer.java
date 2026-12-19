package com.mantodea.minecrpg.client.render;

import java.util.HashMap;
import java.util.Map;

import com.mantodea.minecrpg.client.animation.NpcAnimationClient;
import com.mantodea.minecrpg.engine.npc.NpcAnimationMode;
import com.mantodea.minecrpg.engine.npc.NpcEntities;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

/**
 * Switches between the Better Combat/custom humanoid model and a vanilla
 * entity renderer for NpcTypes configured with VANILLA_MOB. The latter is what
 * lets EMF/Fresh Animations apply vanilla mob packs to npc entities.
 */
public final class NpcEntityRenderer extends MobRenderer<NpcEntity, NpcAnimationModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace(
        "textures/entity/player/wide/steve.png"
    );

    private final Map<Integer, Entity> vanillaDummies = new HashMap<>();

    public NpcEntityRenderer(EntityRendererProvider.Context context) {
        super(context, new NpcAnimationModel(context.bakeLayer(ModelLayers.PLAYER)), 0.5F);
    }

    @Override
    public void render(
        NpcEntity entity,
        float entityYaw,
        float partialTicks,
        PoseStack poseStack,
        MultiBufferSource buffer,
        int packedLight
    ) {
        var vanillaType = resolveVanillaType(entity);

        if (vanillaType != null) {
            var dummy = vanillaDummy(entity, vanillaType);

            if (dummy != null) {
                syncDummy(dummy, entity, partialTicks);

                if (NpcAnimationClient.consumeVanillaSwing(entity.getId())
                    && dummy instanceof LivingEntity living)
                    living.swing(InteractionHand.MAIN_HAND);

                @SuppressWarnings("unchecked")
                var renderer = (EntityRenderer<Entity>) Minecraft.getInstance()
                    .getEntityRenderDispatcher()
                    .getRenderer(dummy);

                renderer.render(dummy, entityYaw, partialTicks, poseStack, buffer, packedLight);
                return;
            }
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static EntityType<?> resolveVanillaType(NpcEntity entity) {
        var profile = entity.getNpcType().animationProfile();

        if (profile.mode() != NpcAnimationMode.VANILLA_MOB)
            return null;

        var type = BuiltInRegistries.ENTITY_TYPE.get(profile.animationId());

        if (type == null || type == NpcEntities.NPC.get())
            return null;

        return type;
    }

    private Entity vanillaDummy(NpcEntity entity, EntityType<?> type) {
        var existing = vanillaDummies.get(entity.getId());

        if (existing != null && existing.getType() == type)
            return existing;

        var created = type.create(entity.level());

        if (created == null)
            return null;

        vanillaDummies.put(entity.getId(), created);
        return created;
    }

    private static void syncDummy(Entity dummy, NpcEntity entity, float partialTicks) {
        dummy.setPos(entity.getX(), entity.getY(), entity.getZ());
        dummy.setYRot(entity.getYRot());
        dummy.setXRot(entity.getXRot());
        dummy.setYHeadRot(entity.getYHeadRot());
        dummy.setDeltaMovement(entity.getDeltaMovement());
        dummy.tickCount = entity.tickCount;

        if (!(dummy instanceof LivingEntity living))
            return;

        living.yBodyRot = entity.yBodyRot;
        living.yBodyRotO = entity.yBodyRotO;
        living.yHeadRot = entity.yHeadRot;
        living.yHeadRotO = entity.yHeadRotO;
        living.swingTime = entity.swingTime;
        living.hurtTime = entity.hurtTime;
        living.deathTime = entity.deathTime;
        living.attackAnim = entity.attackAnim;
        living.oAttackAnim = entity.oAttackAnim;

        living.walkAnimation.setSpeed(entity.walkAnimation.speed());
        living.walkAnimation.update(0.0F, 1.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(NpcEntity entity) {
        return TEXTURE;
    }
}
