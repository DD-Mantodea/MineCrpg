package com.mantodea.minecrpg.client.animation;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mantodea.minecrpg.MineCrpg;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

/**
 * Screen-space projection of the current animation tick above the local
 * player's head. Debug-only helper used while tuning hitTick.
 */
public final class AnimationTickHud implements LayeredDraw.Layer {
    public static final AnimationTickHud INSTANCE = new AnimationTickHud();

    private static long lastLogAt;

    private AnimationTickHud() {}

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        if (player == null)
            return;

        var tick = ClientAnimationDispatcher.currentAnimationTick(player.getUUID());

        if (tick < 0)
            return;

        var stopTick = ClientAnimationDispatcher.currentAnimationStopTick(player.getUUID());
        var camera = minecraft.gameRenderer.getMainCamera();
        var cameraPos = camera.getPosition();
        var world = new Vector3f(
            (float) (player.getX() - cameraPos.x),
            (float) (player.getY() + player.getBbHeight() + 0.45 - cameraPos.y),
            (float) (player.getZ() - cameraPos.z)
        );
        var view = new Matrix4f().rotation(camera.rotation().conjugate()).transformPosition(world);

        if (view.z >= -0.05F)
            return;

        var window = minecraft.getWindow();
        var aspect = (float) window.getWidth() / Math.max(1, window.getHeight());
        var projection = new Matrix4f().perspective(
            (float) Math.toRadians(minecraft.options.fov().get()),
            aspect,
            0.05F,
            1024.0F
        );
        var clip = projection.transform(new Vector4f(view, 1.0F));

        if (clip.w <= 0.0F)
            return;

        var screenX = (clip.x / clip.w * 0.5F + 0.5F) * window.getGuiScaledWidth();
        var screenY = (1.0F - (clip.y / clip.w * 0.5F + 0.5F)) * window.getGuiScaledHeight();
        var text = "tick " + tick + " / " + stopTick;
        var x = Math.round(screenX - minecraft.font.width(text) / 2.0F);
        var y = Math.round(screenY);

        graphics.drawString(minecraft.font, text, x, y, 0xFFFFFF55, true);

        var now = System.currentTimeMillis();

        if (now - lastLogAt > 500) {
            lastLogAt = now;
            MineCrpg.LOGGER.info(
                "[MineCrpg-AnimDebug] hud label tick={} stop={} screen=({},{}) viewZ={}",
                tick,
                stopTick,
                x,
                y,
                view.z
            );
        }
    }
}
