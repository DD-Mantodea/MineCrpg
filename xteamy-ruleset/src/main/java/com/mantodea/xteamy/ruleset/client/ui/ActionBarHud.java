package com.mantodea.xteamy.ruleset.client.ui;

import java.util.ArrayList;
import java.util.List;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Transform2D;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;
import com.mantodea.minecrpg.client.targeting.TargetMode;
import com.mantodea.minecrpg.client.ui.hud.HoverHint;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.input.HoverCursor;
import com.mantodea.minecrpg.client.ui.portrait.PortraitRenderService;
import com.mantodea.minecrpg.client.ui.texture.AngularSpriteTexture;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.combat.CombatHudSnapshot;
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

    private static final ResourceLocation ORB_COOLDOWN =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/orb_cooldown_hover.png");

    private static final ResourceLocation EXIT_TURN_BUTTON =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/exit_turn_mode_button.png");

    private static final ResourceLocation ESCAPE_BATTLE_BUTTON =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/escape_battle_button.png");

    private static final ResourceLocation BUTTON_HOVER =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/button_hover.png");

    private static final ResourceLocation BUTTON_DISABLED =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/button_disable_hover.png");

    private static final ResourceLocation MOVEMENT_BAR =
        ResourceLocation.fromNamespaceAndPath("minecrpg", "textures/gui/actions/movement_bar.png");

    private ModularUI modularUI;

    private UIElement root;

    private UIElement bar;

    private UIElement portraitElement;

    private UIElement orbElement;

    private UIElement orbHoverElement;

    private UIElement orbPulseElement;

    private UIElement exitTurnButton;

    private UIElement exitTurnHover;

    private UIElement exitTurnDisabled;

    private UIElement escapeBattleButton;

    private UIElement escapeBattleHover;

    private UIElement movementRingElement;

    private UIElement actionIconElement;

    private UIElement actionHoverElement;

    private UIElement actionActiveElement;

    private UIElement orbCooldownElement;

    private Label majorActionsLabel;

    private Label minorActionsLabel;

    private Label orbLabel;

    private double movementFraction;

    private double cooldownFraction;

    private long exitTurnShownAt = -1L;

    private long exitTurnHideStartedAt = -1L;

    private long escapeBattleShownAt = -1L;

    private long escapeBattleHideStartedAt = -1L;

    private boolean lastTurnModeActive;

    private long turnModeFillStartedAt = -1L;

    private double ringFillStartFraction;

    private boolean lastLocalPlayerTurn;

    private int lastCooldownTicks;

    private long orbPulseStartedAt = -1L;

    private double lastRingFraction;

    private double ringDrainStartFraction;

    private long ringDrainStartedAt = -1L;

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
    public HoverHint hoverHint(double guiX, double guiY) {
        var snapshot = CombatHudStore.get();

        if (snapshot == null)
            return null;

        if (isHovering(barLeft + 332, barTop + 27, 31, 31)) {
            if (snapshot.turnModeActive)
                return null;

            var cooldown = snapshot.turnCooldownTicks > 0;
            var text = cooldown
                ? Localization.string(
                    "minecrpg.hover.turn_cooldown",
                    String.format("%.1f", snapshot.turnCooldownTicks / 20.0)
                )
                : Localization.string("minecrpg.hover.enter_turn_mode");

            return new HoverHint(
                text,
                barLeft + 332,
                barTop + 27,
                31,
                31,
                HoverHint.Placement.ABOVE
            );
        }

        if (snapshot.turnModeActive && !snapshot.active
            && isHovering(barLeft + 383, barTop + 34, 16, 16)) {
            var disabled = isWorldTurn(snapshot);

            return new HoverHint(
                Localization.string(disabled
                    ? "minecrpg.hover.exit_turn_disabled"
                    : "minecrpg.hover.exit_turn_mode"),
                barLeft + 383,
                barTop + 34,
                16,
                16,
                HoverHint.Placement.TOP_RIGHT
            );
        }

        if (snapshot.active && isHovering(barLeft + 383, barTop + 56, 16, 16)) {
            return new HoverHint(
                Localization.string("minecrpg.hover.escape_battle"),
                barLeft + 383,
                barTop + 56,
                16,
                16,
                HoverHint.Placement.TOP_RIGHT
            );
        }

        return null;
    }

    @Override
    public HoverCursor hoverCursor(double guiX, double guiY) {
        var snapshot = CombatHudStore.get();

        if (snapshot == null)
            return null;

        if (isHovering(barLeft + 108, barTop + 22, 24, 24))
            return HoverCursor.HAND;

        if (isHovering(barLeft + 332, barTop + 27, 31, 31)) {
            var cooldown = !snapshot.turnModeActive && snapshot.turnCooldownTicks > 0;
            return cooldown ? HoverCursor.NOT_ALLOWED : HoverCursor.HAND;
        }

        if (snapshot.turnModeActive && !snapshot.active
            && isHovering(barLeft + 383, barTop + 34, 16, 16)) {
            return isWorldTurn(snapshot) ? HoverCursor.NOT_ALLOWED : HoverCursor.HAND;
        }

        if (snapshot.active && isHovering(barLeft + 383, barTop + 56, 16, 16))
            return HoverCursor.HAND;

        return null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        if (bar == null)
            return false;

        if (bar.isMouseOver((float) guiX, (float) guiY))
            return true;

        var snapshot = CombatHudStore.get();

        if (snapshot == null || !snapshot.turnModeActive)
            return false;

        if (!snapshot.active && isHovering(barLeft + 383, barTop + 34, 16, 16))
            return true;

        return snapshot.active && isHovering(barLeft + 383, barTop + 56, 16, 16);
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

            if (entering) {
                if (snapshot != null && snapshot.turnCooldownTicks > 0)
                    return true;

                MineCrpgClient.getRuntime().stopMovement();
                ActionNetwork.requestTurnMode(true);
            } else {
                ActionNetwork.requestEndTurn();
            }

            return true;
        }

        var snapshot = CombatHudStore.get();

        if (button == 0 && snapshot != null && snapshot.turnModeActive && !snapshot.active
            && !isWorldTurn(snapshot)
            && isHovering(barLeft + 383, barTop + 34, 16, 16)) {
            MineCrpgClient.getRuntime().stopMovement();
            ActionNetwork.requestTurnMode(false);
            return true;
        }

        if (button == 0 && snapshot != null && snapshot.active
            && isHovering(barLeft + 383, barTop + 56, 16, 16)) {
            // Escape combat teleport to camp is wired in a later step.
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
        INSTANCE.orbPulseElement = null;
        INSTANCE.exitTurnButton = null;
        INSTANCE.exitTurnHover = null;
        INSTANCE.exitTurnDisabled = null;
        INSTANCE.escapeBattleButton = null;
        INSTANCE.escapeBattleHover = null;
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

        orbPulseElement = region("turn-orb-ready-pulse", 332, 27, 31, 31);
        orbPulseElement.style(style -> style.background(
            SpriteTexture.of(ORB_HOVER).setColor(0x80FFFFFF)
        ));
        orbPulseElement.setDisplay(false);
        orbPulseElement.setAllowHitTest(false);
        bar.addChild(orbPulseElement);

        exitTurnButton = region("exit-turn-button", 383, 34, 16, 16);
        exitTurnButton.style(style -> style.background(SpriteTexture.of(EXIT_TURN_BUTTON)).zIndex(-1));
        exitTurnButton.setDisplay(false);
        exitTurnButton.setAllowHitTest(false);
        bar.addChild(exitTurnButton);
        exitTurnHover = region("exit-turn-button-hover", 383, 34, 16, 16);
        exitTurnHover.style(style -> style.background(
            SpriteTexture.of(BUTTON_HOVER).setColor(0x80FFFFFF)
        ).zIndex(-1));
        exitTurnHover.setDisplay(false);
        exitTurnHover.setAllowHitTest(false);
        bar.addChild(exitTurnHover);
        exitTurnDisabled = region("exit-turn-button-disabled", 383, 34, 16, 16);
        exitTurnDisabled.style(style -> style.background(
            SpriteTexture.of(BUTTON_DISABLED).setColor(0x80FFFFFF)
        ).zIndex(-1));
        exitTurnDisabled.setDisplay(false);
        exitTurnDisabled.setAllowHitTest(false);
        bar.addChild(exitTurnDisabled);

        escapeBattleButton = region("escape-battle-button", 383, 56, 16, 16);
        escapeBattleButton.style(style -> style.background(SpriteTexture.of(ESCAPE_BATTLE_BUTTON)).zIndex(-1));
        escapeBattleButton.setDisplay(false);
        escapeBattleButton.setAllowHitTest(false);
        bar.addChild(escapeBattleButton);
        escapeBattleHover = region("escape-battle-button-hover", 383, 56, 16, 16);
        escapeBattleHover.style(style -> style.background(
            SpriteTexture.of(BUTTON_HOVER).setColor(0x80FFFFFF)
        ).zIndex(-1));
        escapeBattleHover.setDisplay(false);
        escapeBattleHover.setAllowHitTest(false);
        bar.addChild(escapeBattleHover);

        // Draw the slide-out buttons before the action-bar background so
        // their left portion is physically hidden behind the whole panel.
        var orderedChildren = new ArrayList<UIElement>(bar.getChildren());
        var buttonChildren = List.of(
            exitTurnButton, exitTurnHover, exitTurnDisabled,
            escapeBattleButton, escapeBattleHover
        );
        orderedChildren.removeAll(buttonChildren);
        var backgroundIndex = -1;
        for (var index = 0; index < orderedChildren.size(); index++) {
            if ("action-bar-background".equals(orderedChildren.get(index).getId())) {
                backgroundIndex = index;
                break;
            }
        }
        if (backgroundIndex >= 0)
            orderedChildren.addAll(backgroundIndex, buttonChildren);
        bar.reorderChildren(orderedChildren);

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

        movementRingElement = region("movement-ring", 319, 14, 57, 57);
        movementRingElement.style(style -> style.background(
            new AngularSpriteTexture(
                MOVEMENT_BAR,
                57,
                AngularSpriteTexture.AngleOrigin.SIX_O_CLOCK,
                AngularSpriteTexture.MaskMode.LEADING,
                () -> movementFraction
            )
        ));
        movementRingElement.setDisplay(false);
        movementRingElement.setAllowHitTest(false);
        bar.addChild(movementRingElement);

        actionIconElement = region("action-icon", 108, 22, 24, 24);
        actionIconElement.style(style -> style.background(SpriteTexture.of(UNARMED_ICON)));
        actionIconElement.setAllowHitTest(false);
        bar.addChild(actionIconElement);

        actionHoverElement = region("action-icon-hover", 108, 22, 24, 24);
        actionHoverElement.style(style -> style.background(new ColorRectTexture(0x22FFD37A)));
        actionHoverElement.setDisplay(false);
        actionHoverElement.setAllowHitTest(false);
        bar.addChild(actionHoverElement);

        actionActiveElement = region("action-icon-active", 108, 22, 24, 24);
        actionActiveElement.setDisplay(false);
        actionActiveElement.setAllowHitTest(false);
        addBorder(actionActiveElement, 24, 24, 0xAAFFD37A);
        bar.addChild(actionActiveElement);

        majorActionsLabel = label("action-point-major-count", 118, 4, 14, 9, 0xFF0C9D65, true);
        minorActionsLabel = label("action-point-minor-count", 150, 4, 14, 9, 0xFFFD5825, true);
        bar.addChild(majorActionsLabel);
        bar.addChild(minorActionsLabel);

        orbLabel = label("turn-orb-label", 332, 27, 31, 31, 0xFFFFFFFF, false);
        orbLabel.textStyle(style -> style
            .textAlignHorizontal(Horizontal.CENTER)
            .textAlignVertical(Vertical.CENTER)
        );
        orbLabel.setDisplay(false);
        bar.addChild(orbLabel);

        orbCooldownElement = region("turn-orb-cooldown", 332, 27, 31, 31);
        orbCooldownElement.style(style -> style.background(
            new AngularSpriteTexture(
                ORB_COOLDOWN,
                31,
                AngularSpriteTexture.AngleOrigin.TWELVE_O_CLOCK,
                AngularSpriteTexture.MaskMode.TRAILING,
                () -> cooldownFraction
            )
        ));
        orbCooldownElement.setDisplay(false);
        orbCooldownElement.setAllowHitTest(false);
        bar.addChild(orbCooldownElement);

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

    private static void addBorder(UIElement parent, float width, float height, int color) {
        parent.addChild(borderPart(0, 0, width, 1, color));
        parent.addChild(borderPart(0, height - 1, width, 1, color));
        parent.addChild(borderPart(0, 0, 1, height, color));
        parent.addChild(borderPart(width - 1, 0, 1, height, color));
    }

    private static UIElement borderPart(float left, float top, float width, float height, int color) {
        var element = region("action-icon-active-border", left, top, width, height);
        element.style(style -> style.background(new ColorRectTexture(color)));
        element.setAllowHitTest(false);
        return element;
    }

    private static Label label(
        String id,
        float left,
        float top,
        float width,
        float height,
        int color,
        boolean shadow
    ) {
        var element = new Label();
        element.setId(id);
        element.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(width)
            .height(height)
        );
        element.textStyle(style -> style
            .textColor(color)
            .textShadow(shadow)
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
        updateMovementRing();
        updateActionIcon();
        updateActionPointCounts();
        updateTurnOrbLabel();
        updateOrbCooldown();
        ModularHudLayer.super.render(graphics, deltaTracker);
    }

    private void updateOrbCooldown() {
        if (orbCooldownElement == null)
            return;

        var snapshot = CombatHudStore.get();
        var active = snapshot != null
            && !snapshot.turnModeActive
            && snapshot.turnCooldownTicks > 0;

        if (!active) {
            cooldownFraction = 1.0;
            orbCooldownElement.setDisplay(false);
            return;
        }

        var total = Math.max(1, snapshot.turnCooldownTotalTicks);
        cooldownFraction = 1.0 - Math.max(
            0.0,
            Math.min(1.0, snapshot.turnCooldownTicks / (double) total)
        );
        orbCooldownElement.setDisplay(true);
    }


    private void updateTurnOrbLabel() {
        if (orbLabel == null)
            return;

        var snapshot = CombatHudStore.get();

        if (snapshot == null || !snapshot.turnModeActive) {
            orbLabel.setDisplay(false);
            return;
        }

        orbLabel.setText(Localization.string("minecrpg.hover.end_turn"), false);
        orbLabel.setDisplay(true);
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

    private void updateMovementRing() {
        if (movementRingElement == null)
            return;

        var snapshot = CombatHudStore.get();
        var inTurnMode = snapshot != null && snapshot.turnModeActive;

        if (inTurnMode) {
            var localTurn = isLocalPlayerCurrent(snapshot);
            var rawFraction = activeMovementFraction(snapshot);

            if (!lastTurnModeActive) {
                ringFillStartFraction = 0.0;
                turnModeFillStartedAt = System.currentTimeMillis();
                ringDrainStartedAt = -1L;
            } else if (localTurn && !lastLocalPlayerTurn) {
                ringFillStartFraction = Math.min(lastRingFraction, rawFraction);
                turnModeFillStartedAt = System.currentTimeMillis();
            }

            lastLocalPlayerTurn = localTurn;

            var fraction = rawFraction;

            if (turnModeFillStartedAt >= 0L) {
                var progress = Math.min(1.0F, (System.currentTimeMillis() - turnModeFillStartedAt) / 180.0F);
                var eased = 1.0F - (1.0F - progress) * (1.0F - progress);

                if (progress >= 1.0F) {
                    fraction = rawFraction;
                    turnModeFillStartedAt = -1L;
                } else {
                    fraction = ringFillStartFraction + (rawFraction - ringFillStartFraction) * eased;
                }
            }

            lastRingFraction = fraction;
            lastTurnModeActive = true;
            setMovementFraction(fraction);
            return;
        }

        if (lastTurnModeActive) {
            lastTurnModeActive = false;
            lastLocalPlayerTurn = false;
            turnModeFillStartedAt = -1L;
            ringFillStartFraction = 0.0;

            if (lastRingFraction > 0.0) {
                ringDrainStartFraction = lastRingFraction;
                ringDrainStartedAt = System.currentTimeMillis();
            }
        }

        if (ringDrainStartedAt < 0L) {
            setMovementFraction(0.0);
            return;
        }

        var progress = Math.min(1.0F, (System.currentTimeMillis() - ringDrainStartedAt) / 180.0F);
        var eased = progress * progress * (3.0F - 2.0F * progress);
        var fraction = ringDrainStartFraction * (1.0F - eased);

        if (progress >= 1.0F || fraction <= 0.0) {
            ringDrainStartedAt = -1L;
            lastRingFraction = 0.0;
            ringDrainStartFraction = 0.0;
            setMovementFraction(0.0);
            return;
        }

        setMovementFraction(fraction);
    }

    private static boolean isLocalPlayerCurrent(CombatHudSnapshot snapshot) {
        var player = Minecraft.getInstance().player;

        if (player == null || snapshot == null || snapshot.order == null)
            return false;

        for (var entry : snapshot.order) {
            if (entry != null && player.getStringUUID().equals(entry.id))
                return entry.current;
        }

        return false;
    }

    private static double activeMovementFraction(CombatHudSnapshot snapshot) {
        var remaining = 9.0;
        var maximum = 9.0;
        var player = Minecraft.getInstance().player;

        if (player != null && snapshot != null && snapshot.order != null) {
            for (var entry : snapshot.order) {
                if (entry != null && player.getStringUUID().equals(entry.id)) {
                    remaining = entry.movementRemaining;
                    break;
                }
            }
        }

        if (remaining <= 0.25)
            remaining = 0.0;

        return maximum <= 0.0 ? 0.0 : Math.max(0.0, Math.min(1.0, remaining / maximum));
    }

    private void setMovementFraction(double fraction) {
        movementFraction = Math.max(0.0, Math.min(1.0, fraction));
        movementRingElement.setDisplay(movementFraction > 0.0);
    }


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

        var cooldownTicks = snapshot == null ? 0 : snapshot.turnCooldownTicks;
        var cooldown = snapshot != null && !snapshot.turnModeActive && cooldownTicks > 0;

        if (lastCooldownTicks > 0 && cooldownTicks == 0 && snapshot != null && !snapshot.turnModeActive)
            orbPulseStartedAt = System.currentTimeMillis();
        lastCooldownTicks = cooldownTicks;

        if (orbHoverElement != null)
            orbHoverElement.setDisplay(!cooldown && isHovering(barLeft + 332, barTop + 27, 31, 31));

        if (orbPulseElement != null) {
            var pulseActive = orbPulseStartedAt >= 0L && !cooldown
                && snapshot != null && !snapshot.turnModeActive;

            if (pulseActive) {
                var progress = (System.currentTimeMillis() - orbPulseStartedAt) / 260.0F;
                if (progress >= 1.0F) {
                    orbPulseStartedAt = -1L;
                    orbPulseElement.setDisplay(false);
                } else {
                    var pulse = (float) Math.sin(progress * Math.PI);
                    var scale = 1.0F + 0.16F * pulse;
                    orbPulseElement.setDisplay(true);
                    orbPulseElement.style(style -> style.transform2D(
                        new Transform2D().pivot(0.5F, 0.5F).scale(scale)
                    ));
                }
            } else {
                orbPulseElement.setDisplay(false);
            }
        }

        updateTurnButtons(snapshot);
    }

    private void updateTurnButtons(CombatHudSnapshot snapshot) {
        var inTurnMode = snapshot != null && snapshot.turnModeActive;
        var inCombat = snapshot != null && snapshot.active;

        if (exitTurnButton != null) {
            var visible = inTurnMode && !inCombat;
            var disabled = worldTurn(snapshot);
            var now = System.currentTimeMillis();

            if (visible) {
                exitTurnHideStartedAt = -1L;
                if (exitTurnShownAt < 0L)
                    exitTurnShownAt = now;
            } else if (exitTurnShownAt >= 0L && exitTurnHideStartedAt < 0L) {
                exitTurnHideStartedAt = now;
            }

            var shown = animateButtonSlide(exitTurnButton, visible, exitTurnShownAt, exitTurnHideStartedAt);
            animateButtonSlide(exitTurnHover, visible, exitTurnShownAt, exitTurnHideStartedAt);
            animateButtonSlide(exitTurnDisabled, visible, exitTurnShownAt, exitTurnHideStartedAt);
            exitTurnHover.setDisplay(visible && shown && !disabled
                && isHovering(barLeft + 383, barTop + 34, 16, 16));
            exitTurnDisabled.setDisplay(visible && shown && disabled);

            if (!visible && exitTurnHideStartedAt >= 0L && now - exitTurnHideStartedAt >= 160L) {
                exitTurnShownAt = -1L;
                exitTurnHideStartedAt = -1L;
            }
        }

        if (escapeBattleButton != null) {
            var visible = inCombat;
            var now = System.currentTimeMillis();

            if (visible) {
                escapeBattleHideStartedAt = -1L;
                if (escapeBattleShownAt < 0L)
                    escapeBattleShownAt = now;
            } else if (escapeBattleShownAt >= 0L && escapeBattleHideStartedAt < 0L) {
                escapeBattleHideStartedAt = now;
            }

            var shown = animateButtonSlide(escapeBattleButton, visible, escapeBattleShownAt, escapeBattleHideStartedAt);
            animateButtonSlide(escapeBattleHover, visible, escapeBattleShownAt, escapeBattleHideStartedAt);
            escapeBattleHover.setDisplay(visible && shown
                && isHovering(barLeft + 383, barTop + 56, 16, 16));

            if (!visible && escapeBattleHideStartedAt >= 0L && now - escapeBattleHideStartedAt >= 160L) {
                escapeBattleShownAt = -1L;
                escapeBattleHideStartedAt = -1L;
            }
        }
    }

    private static boolean isWorldTurn(CombatHudSnapshot snapshot) {
        if (snapshot == null || snapshot.order == null)
            return false;

        for (var entry : snapshot.order) {
            if (entry != null && "WORLD".equals(entry.side) && entry.current)
                return true;
        }

        return false;
    }

    private static boolean worldTurn(CombatHudSnapshot snapshot) {
        return isWorldTurn(snapshot);
    }

    private static long updateShownAt(boolean visible, long shownAt) {
        if (visible)
            return shownAt < 0L ? System.currentTimeMillis() : shownAt;
        return shownAt;
    }

    private static boolean animateButtonSlide(
        UIElement element,
        boolean visible,
        long shownAt,
        long hideStartedAt
    ) {
        if (element == null)
            return false;

        var now = System.currentTimeMillis();
        var progress = 1.0F;
        var active = visible;

        if (visible) {
            progress = shownAt < 0L ? 0.0F : Math.min(1.0F, (now - shownAt) / 160.0F);
        } else if (hideStartedAt >= 0L) {
            progress = 1.0F - Math.min(1.0F, (now - hideStartedAt) / 160.0F);
            active = progress > 0.0F;
        } else {
            element.setDisplay(false);
            return false;
        }

        element.setDisplay(active);
        var eased = progress * progress * (3.0F - 2.0F * progress);
        var offset = -(1.0F - eased) * 32.0F;
        element.style(style -> style.transform2D(new Transform2D().translate(offset, 0.0F)));
        return active;
    }

    private void updateActionIcon() {
        if (actionHoverElement == null || actionActiveElement == null)
            return;

        var slotX = barLeft + 108;
        var slotY = barTop + 22;
        var active = TargetMode.isSingle();
        var hovered = isHovering(slotX, slotY, 24, 24);

        actionActiveElement.setDisplay(active);
        actionHoverElement.setDisplay(!active && hovered);
    }

    private static boolean isHovering(int left, int top, int width, int height) {
        var minecraft = Minecraft.getInstance();
        var mouseX = HudInteraction.toGuiX(minecraft);
        var mouseY = HudInteraction.toGuiY(minecraft);

        return mouseX >= left && mouseX < left + width
            && mouseY >= top && mouseY < top + height;
    }

    private void updateActionPointCounts() {
        if (majorActionsLabel == null || minorActionsLabel == null)
            return;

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

        majorActionsLabel.setText(Integer.toString(Math.max(0, major)), false);
        minorActionsLabel.setText(Integer.toString(Math.max(0, minor)), false);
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
