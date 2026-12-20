package com.mantodea.minecrpg.client.animation;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.mantodea.minecrpg.MineCrpg;

import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * LDLib2 debug HUD showing the current animation tick above the local
 * player's head. The label is a real LDLib2 element and is positioned by
 * the projected screen coordinate each frame.
 */
public final class AnimationTickHud implements ModularHudLayer {
    public static final AnimationTickHud INSTANCE = new AnimationTickHud();

    private static long lastLogAt;

    private final UIElement root = new UIElement();

    private final Label label = new Label();

    private final ModularUI modularUI;

    private AnimationTickHud() {
        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
        );
        root.setAllowHitTest(false);

        label.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(32)
            .height(9)
        );
        label.textStyle(style -> style.textColor(0xFFFFFF55).textShadow(true));
        label.setDisplay(false);
        label.setAllowHitTest(false);
        root.addChild(label);
        modularUI = ModularUI.of(UI.of(root));
    }

    @Override
    public ModularUI getModularUI() {
        return modularUI;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        if (player == null) {
            label.setDisplay(false);
            return;
        }

        var tick = ClientAnimationDispatcher.currentAnimationTick(player.getUUID());

        if (tick < 0) {
            label.setDisplay(false);
            return;
        }

        var stopTick = ClientAnimationDispatcher.currentAnimationStopTick(player.getUUID());
        var camera = minecraft.gameRenderer.getMainCamera();
        var cameraPos = camera.getPosition();
        var world = new Vector3f(
            (float) (player.getX() - cameraPos.x),
            (float) (player.getY() + player.getBbHeight() + 0.45 - cameraPos.y),
            (float) (player.getZ() - cameraPos.z)
        );
        var view = new Matrix4f().rotation(camera.rotation().conjugate()).transformPosition(world);

        if (view.z >= -0.05F) {
            label.setDisplay(false);
            return;
        }

        var window = minecraft.getWindow();
        var aspect = (float) window.getWidth() / Math.max(1, window.getHeight());
        var projection = new Matrix4f().perspective(
            (float) Math.toRadians(minecraft.options.fov().get()),
            aspect,
            0.05F,
            1024.0F
        );
        var clip = projection.transform(new Vector4f(view, 1.0F));

        if (clip.w <= 0.0F) {
            label.setDisplay(false);
            return;
        }

        var screenX = (clip.x / clip.w * 0.5F + 0.5F) * window.getGuiScaledWidth();
        var screenY = (1.0F - (clip.y / clip.w * 0.5F + 0.5F)) * window.getGuiScaledHeight();
        var text = "tick " + tick + " / " + stopTick;
        var width = minecraft.font.width(text);
        var x = Math.round(screenX - width / 2.0F);
        var y = Math.round(screenY);

        label.setText(text, false);
        label.layout(layout -> layout
            .left(x)
            .top(y)
            .width(Math.max(1, width))
            .height(9)
        );
        label.setDisplay(true);
        ModularHudLayer.super.render(graphics, deltaTracker);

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
