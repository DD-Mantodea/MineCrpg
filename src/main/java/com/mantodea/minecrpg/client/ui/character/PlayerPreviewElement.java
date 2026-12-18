package com.mantodea.minecrpg.client.ui.character;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import com.lowdragmc.lowdraglib2.gui.ui.elements.Scene;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.utils.data.BlockInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import com.mantodea.minecrpg.MineCrpg;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Vector3f;

public final class PlayerPreviewElement extends Scene {
    private static final float MIN_ZOOM = 1.5F;
    private static final float MAX_ZOOM = 8.0F;

    private static final Set<Entity> HIDDEN_NAMEPLATES =
        Collections.newSetFromMap(new WeakHashMap<>());

    private RemotePlayer previewPlayer;

    private static RemotePlayer activePreview;

    private static long previewDebugTicks;

    public PlayerPreviewElement() {
        super();
        setDraggable(true);
        setScalable(true);
        // Scene uses the same gate for drag/zoom as for block interaction.
        setIntractable(true);
        setRenderFacing(false);
        setRenderSelect(false);
        setShowHoverBlockTips(false);
    }

    public PlayerPreviewElement initialize() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null)
            return this;

        createScene(minecraft.level);
        // Invisible support floor: keeps the preview player grounded so it does
        // not fall/play the airborne animation.
        getDummyWorld().addBlock(new BlockPos(0, -1, 0), BlockInfo.fromBlock(Blocks.BARRIER));
        setRenderedCore(Collections.emptyList());
        setCenter(new Vector3f(0.0f, 1.0f, 0.0f));
        setCameraYawAndPitch(25.0f, 10.0f);
        setZoom(3.5f);

        previewPlayer = new RemotePlayer(minecraft.level, minecraft.player.getGameProfile());
        previewPlayer.setCustomName(null);
        previewPlayer.setCustomNameVisible(false);
        HIDDEN_NAMEPLATES.add(previewPlayer);

        var source = minecraft.player.getInventory();
        var target = previewPlayer.getInventory();

        for (var index = 0; index < Math.min(source.getContainerSize(), target.getContainerSize()); index++)
            target.setItem(index, source.getItem(index).copy());

        previewPlayer.setPos(0.0, 0.0, 0.0);
        previewPlayer.setNoGravity(true);
        previewPlayer.setOnGround(true);
        activePreview = previewPlayer;

        getDummyWorld().addEntity(previewPlayer);
        MineCrpg.LOGGER.info(
            "[MineCrpg-Preview] initialized y={} onGround={} noGravity={} barrier={}",
            previewPlayer.getY(),
            previewPlayer.onGround(),
            previewPlayer.isNoGravity(),
            getDummyWorld().getBlockState(new BlockPos(0, -1, 0))
        );
        return this;
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        if (activePreview == null)
            return;

        // Keep the preview anchored even if the dummy scene does not tick
        // entity physics, preventing airborne/falling pose selection.
        activePreview.setPos(0.0, 0.0, 0.0);
        activePreview.setDeltaMovement(Vec3.ZERO);
        activePreview.setNoGravity(true);
        activePreview.setOnGround(true);
        activePreview.setPose(Pose.STANDING);

        if (++previewDebugTicks % 20 == 0) {
            MineCrpg.LOGGER.info(
                "[MineCrpg-Preview] tick y={} onGround={} noGravity={} pose={} delta={}",
                activePreview.getY(),
                activePreview.onGround(),
                activePreview.isNoGravity(),
                activePreview.getPose(),
                activePreview.getDeltaMovement()
            );
        }
    }

    @Override
    protected void onMouseUp(UIEvent event) {
        super.onMouseUp(event);
        // The preview supports camera rotation but never block selection.
        lastSelectedPosFace = null;
    }

    @Override
    protected void onMouseWheel(UIEvent event) {
        if (!isIntractable() || !isScalable() || event.target != this)
            return;

        var delta = event.deltaY < 0.0F ? 0.5F : -0.5F;
        setZoom(Mth.clamp(getZoom() + delta, MIN_ZOOM, MAX_ZOOM));
        event.stopPropagation();
    }

    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (HIDDEN_NAMEPLATES.contains(event.getEntity()))
            event.setCanRender(TriState.FALSE);
    }

    @Override
    protected void onRemoved() {
        super.onRemoved();

        if (previewPlayer != null) {
            HIDDEN_NAMEPLATES.remove(previewPlayer);

            if (getDummyWorld() != null)
                getDummyWorld().removeEntity(previewPlayer.getId(), Entity.RemovalReason.DISCARDED);
        }

        previewPlayer = null;
        activePreview = null;
    }
}
