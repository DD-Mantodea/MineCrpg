package com.mantodea.minecrpg.client.input;

import java.util.Optional;
import org.lwjgl.glfw.GLFW;
import com.mantodea.minecrpg.camera.CameraSystem;
import com.mantodea.minecrpg.client.navigation.BlockTargetProjector;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import com.mantodea.minecrpg.client.ui.inventory.ItemContextMenuScreen;
import com.mantodea.minecrpg.client.ui.party.PartySidebarHud;
import com.mantodea.minecrpg.inventory.ManagedInventoryNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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

    private Vec3 groundTarget;

    private ClientLevel clickedLevel;

    private BlockHitResult clickedTarget;

    public MouseTargetingHandler(CameraSystem cameraSystem, ClientSessionState session, MouseClickRouter clickRouter) {
        this.cameraSystem = cameraSystem;

        this.session = session;

        this.clickRouter = clickRouter;

        NeoForge.EVENT_BUS.register(this);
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

        rayStart = null;
        rayEnd = null;

        groundTarget = null;

        clickedLevel = null;
        clickedTarget = null;
    }

    private void updateTarget(Minecraft minecraft) {
        groundTarget = null;

        var level = minecraft.level;

        if (level == null || minecraft.player == null || minecraft.screen != null
            || PartySidebarHud.isMouseOverHud()) {
            targetLevel = null;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;

            return;
        }

        var window = minecraft.getWindow().getWindow();

        if (GLFW.glfwGetInputMode(window, GLFW.GLFW_CURSOR) == GLFW.GLFW_CURSOR_DISABLED) {
            targetLevel = level;
            currentTarget = null;
            rayStart = null;
            rayEnd = null;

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

        rayEnd = rayStart.add(
            rayDirection.scale(cameraSystem.getConfig().getFarPlane())
        );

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
    }
    
    @SubscribeEvent
    public void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES)
            return;

        updateTarget(Minecraft.getInstance());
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

        if (PartySidebarHud.isMouseOverHud())
            return;

        if (!session.isActive())
            return;

        updateTarget(minecraft);

        var item = findItemUnderCursor(minecraft.level, rayStart, rayEnd);

        if (item != null) {
            event.setCanceled(true);

            if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT)
                ManagedInventoryNetwork.requestPickup(item.getId());
            else
                ItemContextMenuScreen.openWorldItem(item.getId());

            return;
        }

        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT)
            return;

        event.setCanceled(true);

        clickedLevel = minecraft.level;
        clickedTarget = currentTarget;

        clickRouter.route(clickedLevel, clickedTarget, minecraft.player);
    }

    private ItemEntity findItemUnderCursor(ClientLevel level, Vec3 start, Vec3 end) {
        var player = Minecraft.getInstance().player;

        if (start == null || end == null || player == null)
            return null;

        ItemEntity nearest = null;
        var nearestDistance = Double.MAX_VALUE;

        for (var item : level.getEntitiesOfClass(
            ItemEntity.class,
            player.getBoundingBox().inflate(8.0),
            entity -> entity.isAlive() && !entity.getItem().isEmpty()
        )) {
            var hit = item.getBoundingBox().inflate(0.35).clip(start, end);

            if (hit.isEmpty())
                continue;

            var distance = start.distanceToSqr(hit.get());

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = item;
            }
        }

        return nearest;
    }
}
