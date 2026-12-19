package com.mantodea.minecrpg.client.ui.combat;

import java.util.ArrayList;
import java.util.List;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.mojang.blaze3d.platform.NativeImage;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;
import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.ui.portrait.PortraitRenderService;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.combat.CombatHudStore;

import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Bottom combat action bar. Layout matches the reviewed XML pixel for pixel.
 */
public final class ActionBarHud implements ModularHudLayer, HudInputTarget {
    public static final ActionBarHud INSTANCE = new ActionBarHud();

    private static final int BAR_WIDTH = 382;

    private static final int BAR_HEIGHT = 77;

    private static final ResourceLocation UNARMED_ICON =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/icons/unarmed_attack.png");

    private static final ResourceLocation ORB_END_TURN =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/orb_end_turn.png");

    private static final ResourceLocation ORB_ENTER_TURN_MODE =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/orb_enter_turn_mode.png");

    private static final ResourceLocation ORB_HOVER =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/orb_hover.png");

    private static final ResourceLocation MOVEMENT_BAR =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/movement_bar.png");

    private static List<MovementPixel> movementPixels;

    private ModularUI modularUI;

    private UIElement root;

    private UIElement bar;

    private UIElement portraitElement;

    private UIElement orbElement;

    private UIElement orbHoverElement;

    private ResourceLocation portraitLocation;

    private ResourceLocation orbTextureLocation;

    private int lastGuiWidth = -1;

    private int lastGuiHeight = -1;

    private int barLeft;

    private int barTop;

    private ActionBarHud() {}

    @Override
    public boolean isVisible() {
        return bar != null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        return bar != null && bar.isMouseOver((float) guiX, (float) guiY);
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
        if (bar == null)
            return false;

        var firstSlot = guiX >= barLeft + 108 && guiX < barLeft + 132
            && guiY >= barTop + 22 && guiY < barTop + 46;

        if (button == 0 && firstSlot) {
            if (TargetMode.isActive()) {
                TargetMode.cancel();
            } else {
                MineCrpgClient.getRuntime().stopMovement();
                TargetMode.enterSingle(ActionDefinitions.unarmedAttack().range());
            }

            return true;
        }

        if (button == 1 && TargetMode.isActive()) {
            TargetMode.cancel();
            return true;
        }

        var orb = guiX >= barLeft + 332 && guiX < barLeft + 363
            && guiY >= barTop + 27 && guiY < barTop + 58;

        if (button == 0 && orb) {
            var snapshot = CombatHudStore.get();
            var entering = snapshot == null || !snapshot.turnModeActive;

            if (entering)
                MineCrpgClient.getRuntime().stopMovement();

            ActionNetwork.requestTurnMode(entering);
            return true;
        }

        return true;
    }

    @Override
    public boolean mouseReleased(double guiX, double guiY, int button) {
        return true;
    }

    @Override
    public boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        return true;
    }

    public static void reload() {
        if (INSTANCE.modularUI != null)
            INSTANCE.modularUI.onRemoved();

        INSTANCE.modularUI = null;
        INSTANCE.root = null;
        INSTANCE.bar = null;
        INSTANCE.portraitElement = null;
        INSTANCE.orbElement = null;
        INSTANCE.orbHoverElement = null;
        INSTANCE.portraitLocation = null;
        INSTANCE.orbTextureLocation = null;
        INSTANCE.lastGuiWidth = -1;
        INSTANCE.lastGuiHeight = -1;
        INSTANCE.barLeft = 0;
        INSTANCE.barTop = 0;
    }

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        var root = new UIElement();
        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
        );

        var bar = new UIElement();
        bar.setId("action-bar");
        bar.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(BAR_WIDTH)
            .height(BAR_HEIGHT)
        );

        bar.addChild(texture("portrait-background", 5, 13, 59, 59,
            "minecrpg:textures/gui/actions/portrait_background.png"));
        // Layering order: portrait image sits above the dark circular backing
        // and below actions_background, so the frame stays on top of it.
        portraitElement = region("portrait-image", 7, 15, 56, 56);
        bar.addChild(portraitElement);
        bar.addChild(texture("movement-background", 318, 13, 59, 59,
            "minecrpg:textures/gui/actions/movement_background.png"));
        bar.addChild(texture("action-bar-background", 0, 0, 382, 77,
            "minecrpg:textures/gui/actions/actions_background.png"));

        orbElement = region("turn-orb", 332, 27, 31, 31);
        bar.addChild(orbElement);
        orbHoverElement = region("turn-orb-hover", 332, 27, 31, 31);
        orbHoverElement.style(style -> style.background(
            SpriteTexture.of(ORB_HOVER).setColor(0x80FFFFFF)
        ));
        orbHoverElement.setDisplay(false);
        bar.addChild(orbHoverElement);
        bar.addChild(region("slot-portrait", 4, 12, 58, 60));
        bar.addChild(region("slot-resource-major", 68, 15, 22, 24));
        bar.addChild(region("slot-resource-minor", 68, 46, 22, 24));
        bar.addChild(region("slot-action-point-major", 103, 0, 28, 16));
        bar.addChild(region("slot-action-point-minor", 135, 0, 28, 16));

        // All original content moved down 7px when the texture gained the
        // two action-point slots at the top.
        for (var row = 0; row < 2; row++) {
            for (var column = 0; column < 5; column++) {
                bar.addChild(region(
                    "slot-action-" + (row * 5 + column),
                    108 + column * 26,
                    22 + row * 26,
                    24,
                    24
                ));
            }
        }

        for (var row = 0; row < 2; row++) {
            for (var column = 0; column < 2; column++) {
                bar.addChild(region(
                    "slot-extra-" + (row * 2 + column),
                    258 + column * 26,
                    22 + row * 26,
                    24,
                    24
                ));
            }
        }

        bar.addChild(region("slot-end-turn", 332, 11, 36, 62));

        root.addChild(bar);
        root.setDisplay(true);

        this.root = root;
        this.bar = bar;
        this.modularUI = ModularUI.of(UI.of(root));
        MineCrpg.LOGGER.info("[MineCrpg-ActionBar] Java UI built");
        return modularUI;
    }

    private static UIElement texture(
        String id,
        float left,
        float top,
        float width,
        float height,
        String texture
    ) {
        var element = region(id, left, top, width, height);
        element.style(style -> style.background(SpriteTexture.of(texture)));
        return element;
    }

    private static UIElement region(String id, float left, float top, float width, float height) {
        var element = new UIElement();
        element.setId(id);
        element.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(width)
            .height(height)
        );
        return element;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var ui = getModularUI();

        if (ui == null)
            return;

        validModularUI(ui);
        snapToIntegerPixels();
        root.setDisplay(true);
        updatePortrait();
        updateOrb();
        ModularHudLayer.super.render(graphics, deltaTracker);
        drawMovementRing(graphics);
        drawActionIcon(graphics);
        drawActionPointCounts(graphics);
    }

    private void updatePortrait() {
        var player = Minecraft.getInstance().player;

        if (player == null || portraitElement == null)
            return;

        var portrait = PortraitRenderService.getWidePortrait(player);

        if (portrait != null && !portrait.equals(portraitLocation)) {
            portraitLocation = portrait;
            portraitElement.style(style -> style.background(SpriteTexture.of(portrait)));
        }
    }

    private void drawMovementRing(GuiGraphics graphics) {
        var snapshot = CombatHudStore.get();
        var inTurnMode = snapshot != null && snapshot.turnModeActive;
        var remaining = 9.0;
        var maximum = 9.0;
        var player = Minecraft.getInstance().player;

        if (inTurnMode && player != null && snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id)) {
                    remaining = entry.movementRemaining;
                    break;
                }
            }
        }

        // Use the authored movement_bar texture; only clip its pixels by the
        // remaining-movement proportion, starting at 6 o'clock clockwise.
        if (!inTurnMode)
            return;

        if (remaining <= 0.25)
            remaining = 0.0;

        var fraction = maximum <= 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, remaining / maximum));

        if (fraction <= 0.0)
            return;

        var pixels = movementPixels();

        if (pixels.isEmpty())
            return;

        var left = barLeft + 319;
        var top = barTop + 14;

        for (var pixel : pixels) {
            if (pixel.angleFraction() > fraction)
                continue;

            graphics.blit(MOVEMENT_BAR, left + pixel.x(), top + pixel.y(), pixel.x(), pixel.y(), 1, 1, 57, 57);
        }
    }

    private static List<MovementPixel> movementPixels() {
        if (movementPixels != null)
            return movementPixels;

        movementPixels = new ArrayList<>();

        try {
            var resource = Minecraft.getInstance().getResourceManager().getResource(MOVEMENT_BAR);

            if (resource.isEmpty())
                return movementPixels;

            try (var input = resource.get().open(); var image = NativeImage.read(input)) {
                var center = (image.getWidth() - 1) / 2.0;

                for (var y = 0; y < image.getHeight(); y++) {
                    for (var x = 0; x < image.getWidth(); x++) {
                        if ((image.getPixelRGBA(x, y) >>> 24) == 0)
                            continue;

                        var dx = x - center;
                        var dy = y - center;
                        var angle = Math.atan2(dy, dx) - Math.PI / 2.0;

                        if (angle < 0.0)
                            angle += Math.PI * 2.0;

                        movementPixels.add(new MovementPixel(x, y, angle / (Math.PI * 2.0)));
                    }
                }
            }
        } catch (Exception exception) {
            MineCrpg.LOGGER.warn("[MineCrpg-HUD] failed to read movement_bar", exception);
        }

        return movementPixels;
    }

    private record MovementPixel(int x, int y, double angleFraction) {}

    private void updateOrb() {
        if (orbElement == null)
            return;

        var snapshot = CombatHudStore.get();
        var inTurnMode = snapshot != null && snapshot.turnModeActive;
        var texture = inTurnMode ? ORB_END_TURN : ORB_ENTER_TURN_MODE;

        if (!texture.equals(orbTextureLocation)) {
            orbTextureLocation = texture;
            orbElement.style(style -> style.background(SpriteTexture.of(texture)));
        }

        if (orbHoverElement != null)
            orbHoverElement.setDisplay(isHovering(barLeft + 332, barTop + 27, 31, 31));
    }

    private void drawActionIcon(GuiGraphics graphics) {
        var slotX = barLeft + 108;
        var slotY = barTop + 22;
        graphics.blit(UNARMED_ICON, slotX, slotY, 0, 0, 24, 24, 24, 24);

        if (TargetMode.isSingle()) {
            var active = 0xAAFFD37A;
            graphics.fill(slotX, slotY, slotX + 24, slotY + 1, active);
            graphics.fill(slotX, slotY + 23, slotX + 24, slotY + 24, active);
            graphics.fill(slotX, slotY, slotX + 1, slotY + 24, active);
            graphics.fill(slotX + 23, slotY, slotX + 24, slotY + 24, active);
        } else if (isHovering(slotX, slotY, 24, 24)) {
            var highlight = 0x66FFD37A;
            graphics.fill(slotX + 2, slotY + 2, slotX + 24, slotY + 24, 0x22FFD37A);
            graphics.fill(slotX, slotY, slotX + 24, slotY + 1, highlight);
            graphics.fill(slotX, slotY + 23, slotX + 24, slotY + 24, highlight);
            graphics.fill(slotX, slotY, slotX + 1, slotY + 24, highlight);
            graphics.fill(slotX + 23, slotY, slotX + 24, slotY + 24, highlight);
        }
    }

    private static boolean isHovering(int left, int top, int width, int height) {
        var minecraft = Minecraft.getInstance();
        var mouseX = HudInteraction.toGuiX(minecraft);
        var mouseY = HudInteraction.toGuiY(minecraft);

        return mouseX >= left && mouseX < left + width
            && mouseY >= top && mouseY < top + height;
    }

    private void drawActionPointCounts(GuiGraphics graphics) {
        var major = 1;
        var minor = 1;
        var player = Minecraft.getInstance().player;
        var snapshot = CombatHudStore.get();

        if (player != null && snapshot != null && snapshot.active && snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id)) {
                    major = entry.majorActions;
                    minor = entry.minorActions;
                    break;
                }
            }
        }

        var green = 0xFF0C9D65;
        var orange = 0xFFFD5825;
        var font = Minecraft.getInstance().font;
        var majorText = Integer.toString(Math.max(0, major));
        var minorText = Integer.toString(Math.max(0, minor));
        var y = barTop + 4;

        // The two 28x16 slots already contain the coloured crosses in the
        // texture. Draw each remaining count separately in the empty right
        // half of its own slot.
        graphics.drawString(font, majorText, barLeft + 118, y, green, true);
        graphics.drawString(font, minorText, barLeft + 150, y, orange, true);
    }

    private void snapToIntegerPixels() {
        if (bar == null)
            return;

        var window = Minecraft.getInstance().getWindow();
        var guiWidth = window.getGuiScaledWidth();
        var guiHeight = window.getGuiScaledHeight();

        if (guiWidth == lastGuiWidth && guiHeight == lastGuiHeight)
            return;

        lastGuiWidth = guiWidth;
        lastGuiHeight = guiHeight;

        var left = Math.max(0, (guiWidth - BAR_WIDTH) / 2);
        var top = Math.max(0, guiHeight - BAR_HEIGHT - 4);
        barLeft = left;
        barTop = top;
        bar.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(BAR_WIDTH)
            .height(BAR_HEIGHT)
        );
    }
}
