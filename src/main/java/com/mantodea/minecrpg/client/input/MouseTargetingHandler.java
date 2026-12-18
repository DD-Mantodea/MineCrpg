package com.mantodea.minecrpg.client.input;

import java.util.Optional;
import org.lwjgl.glfw.GLFW;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.navigation.BlockTargetProjector;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import com.mantodea.minecrpg.client.interaction.InteractableTarget;
import com.mantodea.minecrpg.client.interaction.OutlineSelection;
import com.mantodea.minecrpg.client.interaction.WorldTargetResolver;
import com.mantodea.minecrpg.client.input.CursorShapeController;
import com.mantodea.minecrpg.client.ui.inventory.ItemContextMenuScreen;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.mantodea.minecrpg.MineCrpg;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class MouseTargetingHandler {
    private final CameraSystem cameraSystem;

    private final ClientSessionState session;

    private final MouseClickRouter clickRouter;

    private ClientLevel targetLevel;

    private BlockHitResult currentTarget;

    private Vec3 rayStart;

    private Vec3 rayEnd;

    private Vec3 itemRayEnd;

    private Vec3 groundTarget;

    private ClientLevel clickedLevel;

    private BlockHitResult clickedTarget;

    private InteractableTarget currentInteractable;

    private long lastTargetDebugAt;

    private String lastTargetDebugKey = "";

    public MouseTargetingHandler(CameraSystem cameraSystem, ClientSessionState session, MouseClickRouter clickRouter) {
        this.cameraSystem = cameraSystem;

        this.session = session;

        this.clickRouter = clickRouter;

        NeoForge.EVENT_BUS.register(this);
    }

    public Optional<InteractableTarget> getCurrentInteractable(ClientLevel level) {
        if (level == null || targetLevel != level)
            return Optional.empty();

        return Optional.ofNullable(currentInteractable);
    }

    public Optional<BlockHitResult> getCurrentTarget(ClientLevel level) {
        if (level == null || targetLevel != level)
            return Optional.empty();

        return Optional.ofNullable(currentTarget);
    }

    public Vec3 getRayStart() {
        return rayStart;
    }

    public Vec3 getRayEnd() {
        return rayEnd;
    }

    public Optional<Vec3> getGroundTarget(ClientLevel level) {
        if (level == null || targetLevel != level)
            return Optional.empty();

        return Optional.ofNullable(groundTarget);
    }

    public Optional<BlockHitResult> getClickedTarget(ClientLevel level) {
        if (level == null || clickedLevel != level)
            return Optional.empty();

        return Optional.ofNullable(clickedTarget);
    }

    public Optional<BlockHitResult> consumeClickedTarget(ClientLevel level) {
        if (level == null || clickedLevel != level) {
            clickedLevel = null;
            clickedTarget = null;

            return Optional.empty();
        }

        var result = clickedTarget;

        clickedLevel = null;
        clickedTarget = null;

        return Optional.ofNullable(result);
    }

    public void clear() {
        targetLevel = null;
        currentTarget = null;
        currentInteractable = null;

        rayStart = null;
        rayEnd = null;
        itemRayEnd = null;

        groundTarget = null;

        clickedLevel = null;
        clickedTarget = null;
    }

    private void updateTarget(Minecraft minecraft) {
        groundTarget = null;
        currentInteractable = null;
        itemRayEnd = null;
        OutlineSelection.setHoveredEntityId(-1);

        var level = minecraft.level;

        if (level == null || minecraft.player == null || minecraft.screen != null
            || HudInteraction.isMouseOverHud()) {
            targetLevel = null;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;
            CursorShapeController.setHand(false);

            return;
        }

        var window = minecraft.getWindow().getWindow();

        if (GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR) == GLFW.GLFW_CURSOR_DISABLED) {
            targetLevel = level;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;
            CursorShapeController.setHand(false);

            return;
        }

        var camera = minecraft.gameRenderer.getMainCamera();

        if (!camera.isInitialized()) {
            targetLevel = level;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;

            return;
        }

        var minecraftWindow = minecraft.getWindow();

        var width = minecraftWindow.getWidth();
        var height = minecraftWindow.getHeight();

        if (width <= 0 || height <= 0) {
            targetLevel = level;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;

            return;
        }

        var mouseX = minecraft.mouseHandler.xpos();
        var mouseY = minecraft.mouseHandler.ypos();

        if (mouseX < 0 || mouseX > width || mouseY < 0 || mouseY > height) {
            targetLevel = level;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;

            return;
        }

        var leftScale = (float) (2.0 * mouseX / width - 1.0);
        var upScale = (float) (1.0 - 2.0 * mouseY / height);

        var rayDirection = camera.getNearPlane()
            .getPointOnPlane(leftScale, upScale)
            .normalize();

        rayStart = camera.getPosition();

        var fullRayEnd = rayStart.add(
            rayDirection.scale(cameraSystem.getConfig().getFarPlane())
        );
        rayEnd = fullRayEnd;
        itemRayEnd = fullRayEnd;

        var hitResult = level.clip(
            new ClipContext(rayStart, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, minecraft.player)
        );

        targetLevel = level;

        currentTarget = hitResult.getType() == BlockHitResult.Type.BLOCK 
            ? hitResult
            : null;

        if (currentTarget != null) {
            rayEnd = currentTarget.getLocation();

            var projected = BlockTargetProjector.projectToGround(level, currentTarget, minecraft.player);

            if (projected != null)
                groundTarget = projected.getLocation();
        }

        updateInteractable(minecraft, level);
        CursorShapeController.setHand(currentInteractable != null);
    }

    private void updateInteractable(Minecraft minecraft, ClientLevel level) {
        var hit = currentTarget;
        currentInteractable = WorldTargetResolver.resolve(
            level,
            minecraft.player,
            rayStart,
            itemRayEnd,
            hit,
            hit == null ? null : () -> clickRouter.route(level, hit, minecraft.player)
        );

        if (currentInteractable == null)
            return;

        var hoveredEntity = currentInteractable.item() != null
            ? currentInteractable.item()
            : currentInteractable.npc();

        if (hoveredEntity == null)
            return;

        OutlineSelection.setHoveredEntityId(hoveredEntity.getId());

        var now = System.currentTimeMillis();
        if (now - lastTargetDebugAt > 500) {
            MineCrpg.LOGGER.info(
                "[MineCrpg-Interact] hover entity id={} pos={} target={} rayStart={} rayEnd={}",
                hoveredEntity.getId(),
                hoveredEntity.position(),
                currentTarget == null ? null : currentTarget.getBlockPos(),
                rayStart,
                rayEnd
            );
            lastTargetDebugAt = now;
        }
    }
    
    @SubscribeEvent
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        var minecraft = Minecraft.getInstance();
        updateTarget(minecraft);

        var now = System.currentTimeMillis();
        if (minecraft.level != null && minecraft.player != null && now - lastTargetDebugAt > 1000) {
            var nearby = minecraft.level.getEntitiesOfClass(
                ItemEntity.class,
                minecraft.player.getBoundingBox().inflate(8.0),
                entity -> entity.isAlive() && !entity.getItem().isEmpty()
            );
            var key = "screen=" + minecraft.screen
                + ",cursorMode=" + GLFW.glfwGetInputMode(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR)
                + ",session=" + session.isActive()
                + ",nearbyItems=" + nearby.size()
                + ",target=" + (currentTarget == null ? null : currentTarget.getBlockPos())
                + ",interactable=" + (currentInteractable == null ? null : currentInteractable.id());
            if (!key.equals(lastTargetDebugKey) || now - lastTargetDebugAt > 5000) {
                MineCrpg.LOGGER.info("[MineCrpg-Interact] state {}", key);
                lastTargetDebugKey = key;
            }
            lastTargetDebugAt = now;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public void onMouseButton(InputEvent.MouseButton.Pre event) {
        var button = event.getButton();

        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT)
            return;

        if (event.getAction() != GLFW.GLFW_PRESS)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null || minecraft.screen != null)
            return;

        if (HudInteraction.isMouseOverHud())
            return;

        if (!session.isActive()) {
            MineCrpg.LOGGER.info("[MineCrpg-Interact] press ignored: session active=false");
            return;
        }

        updateTarget(minecraft);

        MineCrpg.LOGGER.info(
            "[MineCrpg-Interact] press button={} interactable={} block={} screen={}",
            button,
            currentInteractable == null ? null : currentInteractable.id(),
            currentTarget == null ? null : currentTarget.getBlockPos(),
            minecraft.screen
        );

        if (currentInteractable != null) {
            event.setCanceled(true);

            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT)
                currentInteractable.primaryAction().run();
            else
                ItemContextMenuScreen.openMenu(currentInteractable.menuActions());

            return;
        }

        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT)
            return;

        event.setCanceled(true);

        clickedLevel = minecraft.level;
        clickedTarget = currentTarget;

        clickRouter.route(clickedLevel, clickedTarget, minecraft.player);
    }

}
