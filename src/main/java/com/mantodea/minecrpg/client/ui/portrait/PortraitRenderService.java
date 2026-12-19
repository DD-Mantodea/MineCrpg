package com.mantodea.minecrpg.client.ui.portrait;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.UUID;

import javax.annotation.Nullable;

import com.lowdragmc.lowdraglib2.gui.texture.ITextureSize;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.LivingEntity;

import net.neoforged.neoforge.client.ClientHooks;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.HumanoidArm;

public final class PortraitRenderService {
    private static final int WIDTH = 256;

    private static final int HEIGHT = 256;

    private static final HashMap<UUID, PortraitEntry> CACHE = new HashMap<>();

    private static final HashMap<UUID, PortraitEntry> WIDE_CACHE = new HashMap<>();

    private static final HashMap<UUID, ResourceLocation> NPC_CACHE = new HashMap<>();

    private static int generation;

    private PortraitRenderService() {}

    @Nullable
    public static ResourceLocation getPortrait(AbstractClientPlayer player) {
        var entry = CACHE.get(player.getUUID());

        if (entry == null || !entry.appearanceMatches(player)) {
            entry = render(player, 1.36F, 0.75F);

            if (entry == null)
                return null;

            CACHE.put(player.getUUID(), entry);
        }

        return entry.location();
    }

    /**
     * Larger framing of the same player portrait used by the action bar:
     * same model, facing, lighting and background rules, but zoomed out so
     * more of the body is visible.
     */
    @Nullable
    public static ResourceLocation getWidePortrait(AbstractClientPlayer player) {
        var entry = WIDE_CACHE.get(player.getUUID());

        if (entry == null || !entry.appearanceMatches(player)) {
            entry = render(player, 1.28F, 0.68F);

            if (entry == null)
                return null;

            WIDE_CACHE.put(player.getUUID(), entry);
        }

        return entry.location();
    }

    @Nullable
    public static ResourceLocation getPortrait(NpcEntity entity) {
        var existing = NPC_CACHE.get(entity.getUUID());

        if (existing != null)
            return existing;

        var location = ResourceLocation.fromNamespaceAndPath(
            MineCrpg.MODID,
            "portrait/npc/" + entity.getUUID() + "/" + generation++
        );
        var rendered = renderNpc(entity, location);

        if (rendered != null)
            NPC_CACHE.put(entity.getUUID(), rendered);

        return rendered;
    }

    public static void clear() {
        CACHE.clear();
        WIDE_CACHE.clear();
        NPC_CACHE.clear();
    }

    @Nullable
    private static PortraitEntry render(AbstractClientPlayer player, float framingScale, float focusHeight) {
        var minecraft = Minecraft.getInstance();

        RenderTarget target = new TextureTarget(WIDTH, HEIGHT, true, true);

        target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);

        var mainTarget = minecraft.getMainRenderTarget();

        var projection = new Matrix4f(RenderSystem.getProjectionMatrix());

        var sorting = RenderSystem.getVertexSorting();

        var modelViewStack = RenderSystem.getModelViewStack();

        var pushedModelView = false;

        var location = ResourceLocation.fromNamespaceAndPath(
            MineCrpg.MODID,
            "portrait/" + player.getUUID() + "/" + generation++
        );

        try {
            MineCrpg.LOGGER.info(
                "[MineCrpg-Portrait] render start name={} target={}x{} main={}x{}",
                player.getGameProfile().getName(),
                WIDTH,
                HEIGHT,
                mainTarget.width,
                mainTarget.height
            );

            target.clear(true);

            target.bindWrite(true);

            RenderSystem.enableDepthTest();

            RenderSystem.setProjectionMatrix(
                new Matrix4f().setOrtho(0.0F, WIDTH, HEIGHT, 0.0F, 1000.0F, ClientHooks.getGuiFarPlane()),
                VertexSorting.ORTHOGRAPHIC_Z
            );

            modelViewStack.pushMatrix();

            pushedModelView = true;

            modelViewStack.translation(0.0F, 0.0F, 10000.0F - ClientHooks.getGuiFarPlane());

            RenderSystem.applyModelViewMatrix();

            var graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());

            var renderer = getRenderer(minecraft, player.getSkin().model() == PlayerSkin.Model.SLIM);

            graphics.pose().pushPose();

            graphics.pose().translate(0.0F, HEIGHT, 0.0F);

            graphics.pose().scale(1.0F, -1.0F, 1.0F);

            var unit = HEIGHT / 42.0F;

            graphics.pose().translate(WIDTH / 2.0F, HEIGHT - 2.0F * unit, 50.0F);

            // Head-and-neck portrait framing. The wide variant passes a
            // smaller framing scale to show more of the body.
            var portraitScale = 44.0F * unit * framingScale;

            graphics.pose().scale(portraitScale, portraitScale, -portraitScale);

            // Focus point along the body. Sidebar portraits focus on the head
            // (0.75); the wide action-bar portrait focuses lower to include
            // more torso.
            graphics.pose().translate(0.0F, player.getBbHeight() * focusHeight, 0.0F);

            graphics.pose().mulPose(new Quaternionf().rotateZ((float) Math.PI));

            Lighting.setupForEntityInInventory();

            var dispatcher = minecraft.getEntityRenderDispatcher();

            dispatcher.setRenderShadow(false);

            renderer.render(player, 0.0F, 1.0F, graphics.pose(), graphics.bufferSource(), 15728880);

            graphics.flush();

            dispatcher.setRenderShadow(true);

            graphics.pose().popPose();

            Lighting.setupFor3DItems();

            var texture = new PortraitTexture(target, location);

            minecraft.getTextureManager().register(location, texture);

            MineCrpg.LOGGER.info(
                "[MineCrpg-Portrait] render done name={} location={} textureId={} fboTexture={} pixels={}",
                player.getGameProfile().getName(),
                location,
                texture.getId(),
                target.getColorTextureId(),
                sampleTarget(target)
            );

            return new PortraitEntry(location, player.getSkin().texture(), player.getMainArm(), player.getUUID());
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to render portrait for {}", player.getGameProfile().getName(), exception);

            target.destroyBuffers();

            return null;
        } finally {
            target.unbindWrite();

            mainTarget.bindWrite(true);

            RenderSystem.setProjectionMatrix(projection, sorting);

            if (pushedModelView) {
                modelViewStack.popMatrix();

                RenderSystem.applyModelViewMatrix();
            }
        }
    }

    @Nullable
    private static ResourceLocation renderNpc(NpcEntity entity, ResourceLocation location) {
        var minecraft = Minecraft.getInstance();
        RenderTarget target = new TextureTarget(WIDTH, HEIGHT, true, true);
        target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);

        var mainTarget = minecraft.getMainRenderTarget();
        var projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        var sorting = RenderSystem.getVertexSorting();
        var modelViewStack = RenderSystem.getModelViewStack();
        var pushedModelView = false;
        var previousBodyRot = entity.yBodyRot;
        var previousBodyRotOld = entity.yBodyRotO;
        var previousHeadRot = entity.yHeadRot;
        var previousHeadRotOld = entity.yHeadRotO;

        try {
            // Match the player portrait's facing. LivingEntityRenderer normally
            // applies 180 - yBodyRot, which turns a default-oriented NPC away.
            entity.yBodyRot = 180.0F;
            entity.yBodyRotO = 180.0F;
            entity.yHeadRot = 180.0F;
            entity.yHeadRotO = 180.0F;

            target.clear(true);
            target.bindWrite(true);
            RenderSystem.enableDepthTest();
            RenderSystem.setProjectionMatrix(
                new Matrix4f().setOrtho(0.0F, WIDTH, HEIGHT, 0.0F, 1000.0F, ClientHooks.getGuiFarPlane()),
                VertexSorting.ORTHOGRAPHIC_Z
            );
            modelViewStack.pushMatrix();
            pushedModelView = true;
            modelViewStack.translation(0.0F, 0.0F, 10000.0F - ClientHooks.getGuiFarPlane());
            RenderSystem.applyModelViewMatrix();

            var graphics = new GuiGraphics(minecraft, minecraft.renderBuffers().bufferSource());
            var renderer = minecraft.getEntityRenderDispatcher().getRenderer(entity);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, HEIGHT, 0.0F);
            graphics.pose().scale(1.0F, -1.0F, 1.0F);

            var unit = HEIGHT / 42.0F;
            graphics.pose().translate(WIDTH / 2.0F, HEIGHT - 2.0F * unit, 50.0F);
            var portraitScale = 44.0F * unit * 1.36F;
            graphics.pose().scale(portraitScale, portraitScale, -portraitScale);
            graphics.pose().translate(0.0F, entity.getBbHeight() * 0.75F, 0.0F);
            graphics.pose().mulPose(new Quaternionf().rotateZ((float) Math.PI));

            Lighting.setupForEntityInInventory();
            var dispatcher = minecraft.getEntityRenderDispatcher();
            dispatcher.setRenderShadow(false);

            @SuppressWarnings({"rawtypes", "unchecked"})
            var rawRenderer = (EntityRenderer) renderer;
            rawRenderer.render(entity, 0.0F, 1.0F, graphics.pose(), graphics.bufferSource(), 15728880);

            graphics.flush();
            dispatcher.setRenderShadow(true);
            graphics.pose().popPose();
            Lighting.setupFor3DItems();

            var texture = new PortraitTexture(target, location);
            minecraft.getTextureManager().register(location, texture);
            return location;
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to render NPC portrait for {}", entity.getUUID(), exception);
            target.destroyBuffers();
            return null;
        } finally {
            entity.yBodyRot = previousBodyRot;
            entity.yBodyRotO = previousBodyRotOld;
            entity.yHeadRot = previousHeadRot;
            entity.yHeadRotO = previousHeadRotOld;
            target.unbindWrite();
            mainTarget.bindWrite(true);
            RenderSystem.setProjectionMatrix(projection, sorting);

            if (pushedModelView) {
                modelViewStack.popMatrix();
                RenderSystem.applyModelViewMatrix();
            }
        }
    }

    private static String sampleTarget(RenderTarget target) {
        var buffer = ByteBuffer.allocateDirect(WIDTH * HEIGHT * 4);

        GlStateManager._glBindFramebuffer(36160, target.frameBufferId);

        GL11.glReadPixels(0, 0, WIDTH, HEIGHT, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);

        var nonTransparent = 0;

        var maxAlpha = 0;

        for (var index = 0; index < WIDTH * HEIGHT; index++) {
            var alpha = Byte.toUnsignedInt(buffer.get(index * 4 + 3));

            if (alpha > 0)
                nonTransparent++;

            maxAlpha = Math.max(maxAlpha, alpha);
        }

        return "nonTransparent=" + nonTransparent + ",maxAlpha=" + maxAlpha;
    }

    private record PortraitEntry(
        ResourceLocation location,
        ResourceLocation skinTexture,
        HumanoidArm mainArm,
        UUID playerId
    ) {
        private boolean appearanceMatches(AbstractClientPlayer player) {
            return skinTexture.equals(player.getSkin().texture()) && mainArm == player.getMainArm();
        }
    }

    private static PortraitPlayerRenderer wideRenderer;

    private static PortraitPlayerRenderer slimRenderer;

    private static PortraitPlayerRenderer getRenderer(Minecraft minecraft, boolean slim) {
        var renderer = slim ? slimRenderer : wideRenderer;

        if (renderer != null)
            return renderer;

        var dispatcher = minecraft.getEntityRenderDispatcher();

        var context = new EntityRendererProvider.Context(
            dispatcher,
            minecraft.getItemRenderer(),
            minecraft.getBlockRenderer(),
            dispatcher.getItemInHandRenderer(),
            minecraft.getResourceManager(),
            minecraft.getEntityModels(),
            minecraft.font
        );

        renderer = new PortraitPlayerRenderer(context, slim);

        if (slim)
            slimRenderer = renderer;
        else
            wideRenderer = renderer;

        return renderer;
    }

    private static final class PortraitPlayerRenderer extends PlayerRenderer {
        private PortraitPlayerRenderer(EntityRendererProvider.Context context, boolean slim) {
            super(context, slim);

            this.model = new PortraitPlayerModel<>(
                context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER),
                slim
            );
        }

        @Override
        protected void setupRotations(
            AbstractClientPlayer entity,
            PoseStack poseStack,
            float bob,
            float yBodyRot,
            float partialTick,
            float scale
        ) {
            poseStack.mulPose(Axis.YP.rotationDegrees(0.0F));
        }
    }

    private static final class PortraitPlayerModel<T extends LivingEntity> extends PlayerModel<T> {
        private PortraitPlayerModel(ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void setupAnim(
            T entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
        ) {
            super.setupAnim(entity, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

            head.xRot = 0.0F;
            head.yRot = 0.0F;
            head.zRot = 0.0F;

            body.xRot = 0.0F;
            body.yRot = 0.0F;
            body.zRot = 0.0F;

            rightArm.xRot = -0.08F;
            rightArm.yRot = 0.0F;
            rightArm.zRot = 0.06F;

            leftArm.xRot = -0.08F;
            leftArm.yRot = 0.0F;
            leftArm.zRot = -0.06F;

            rightLeg.xRot = 0.0F;
            rightLeg.yRot = 0.0F;
            rightLeg.zRot = 0.0F;

            leftLeg.xRot = 0.0F;
            leftLeg.yRot = 0.0F;
            leftLeg.zRot = 0.0F;

            hat.copyFrom(head);
            jacket.copyFrom(body);
            rightSleeve.copyFrom(rightArm);
            leftSleeve.copyFrom(leftArm);
            rightPants.copyFrom(rightLeg);
            leftPants.copyFrom(leftLeg);
        }
    }

    private static final class PortraitTexture extends AbstractTexture implements ITextureSize {
        private final RenderTarget target;

        private PortraitTexture(RenderTarget target, ResourceLocation location) {
            this.target = target;

            this.id = target.getColorTextureId();

            setFilter(true, false);
        }

        @Override
        public void load(ResourceManager resourceManager) {
        }

        @Override
        public void close() {
        }

        @Override
        public int ldlib2$getImageWidth() {
            return WIDTH;
        }

        @Override
        public int ldlib2$getImageHeight() {
            return HEIGHT;
        }
    }
}
