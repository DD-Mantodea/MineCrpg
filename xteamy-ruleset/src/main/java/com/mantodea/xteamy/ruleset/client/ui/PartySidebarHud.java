package com.mantodea.xteamy.ruleset.client.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.Style;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ScrollerView;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.camera.EntityCameraTarget;
import com.mantodea.minecrpg.client.MineCrpgClient;
import com.mantodea.minecrpg.client.ui.portrait.PortraitRenderService;
import com.mantodea.minecrpg.client.input.HoverCursor;
import com.mantodea.minecrpg.client.ui.hud.HoverHint;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

public final class PartySidebarHud implements ModularHudLayer, HudInputTarget {
    public static final PartySidebarHud INSTANCE = new PartySidebarHud();

    private static final int SELF_BG = 0xFFB1823F;

    private static final int TEAMMATE_BG = 0xFF514C4E;

    private static final ResourceLocation HEADER_TEXTURE = texture("party_header.png");

    private static final ResourceLocation SELF_BORDER_TEXTURE = texture("border_self.png");

    private static final ResourceLocation TEAMMATE_BORDER_TEXTURE = texture("border_teammate.png");

    private static final ResourceLocation BORDER_HOVER_TEXTURE = texture("border_hover.png");

    private static final long DOUBLE_CLICK_INTERVAL_NANOS = 350_000_000L;

    private ModularUI modularUI;

    private ScrollerView scroller;

    private UIElement header;

    private UIElement sidebar;

    private final Map<UUID, CardView> cards = new LinkedHashMap<>();

    private UUID selectedPlayer;

    private UUID lastClickedPlayer;

    private long lastClickNanos;

    private PartySidebarHud() {}

    public static void reload() {
        if (INSTANCE.modularUI != null)
            INSTANCE.modularUI.onRemoved();

        INSTANCE.modularUI = null;
        INSTANCE.scroller = null;
        INSTANCE.header = null;
        INSTANCE.sidebar = null;
        INSTANCE.cards.clear();
        INSTANCE.selectedPlayer = null;
        INSTANCE.lastClickedPlayer = null;
        INSTANCE.lastClickNanos = 0L;

        PortraitRenderService.clear();
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var ui = getModularUI();

        if (ui == null)
            return;

        validModularUI(ui);

        var minecraft = Minecraft.getInstance();

        if (minecraft.player != null && minecraft.level != null)
            syncPlayers(minecraft);

        var guiX = toGuiX(minecraft);
        var guiY = toGuiY(minecraft);
        ui.refreshHoveredElement((float) guiX, (float) guiY);

        for (var card : cards.values())
            card.setHovered(card.root.isHover());

        
        
        ui.getWidget().render(
            graphics,
            (int) Math.round(guiX),
            (int) Math.round(guiY),
            deltaTracker.getGameTimeDeltaPartialTick(false)
        );
    }

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        try {
            var root = new UIElement();

            root.layout(layout -> layout
                .widthPercent(100)
                .heightPercent(100)
                .flexDirection(FlexDirection.COLUMN)
            );

            var wrapper = new UIElement();

            wrapper.layout(layout -> layout
                .widthPercent(100)
                .heightPercent(100)
                .marginTop(60)
            );

            root.addChild(wrapper);

            var header = new UIElement();

            header.layout(layout -> layout.width(70).height(30));

            header.style(style -> style.background(SpriteTexture.of(HEADER_TEXTURE)));

            wrapper.addChild(header);

            this.header = header;

            var sidebar = new UIElement();

            sidebar.layout(layout -> layout
                .width(54)
                .heightPercent(100)
                .flexDirection(FlexDirection.COLUMN)
                .positionType(TaffyPosition.ABSOLUTE)
                .left(16)
                .top(10)
            );

            wrapper.addChild(sidebar);

            this.sidebar = sidebar;

            var scroll = new ScrollerView();

            scroll.layout(layout -> layout.widthPercent(100).heightPercent(100));

            scroll.style(style -> style.background(IGuiTexture.EMPTY));

            Style.importantPipeline(scroll.viewPort.getLayout(), layout -> layout.paddingAll(0));

            Style.importantPipeline(scroll.viewPort.getStyle(), style -> style.background(IGuiTexture.EMPTY));

            scroll.viewContainer(container -> container.layout(
                layout -> layout.flexDirection(FlexDirection.COLUMN)
            ));

            sidebar.addChild(scroll);

            scroller = scroll;
            modularUI = ModularUI.of(UI.of(root));

        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("Failed to build Java party sidebar UI", exception);

            return null;
        }

        return modularUI;
    }

    private void syncPlayers(Minecraft minecraft) {
        if (scroller == null || minecraft.level == null)
            return;

        var players = new ArrayList<AbstractClientPlayer>(minecraft.level.players());

        players.sort(Comparator
            .comparing((AbstractClientPlayer player) -> !player.getUUID().equals(minecraft.player.getUUID()))
            .thenComparing(player -> player.getGameProfile().getName(), String.CASE_INSENSITIVE_ORDER)
        );

        var desired = new LinkedHashMap<UUID, AbstractClientPlayer>();

        for (var player : players)
            desired.put(player.getUUID(), player);

        var iterator = cards.entrySet().iterator();

        while (iterator.hasNext()) {
            var entry = iterator.next();

            if (!desired.containsKey(entry.getKey())) {
                scroller.removeScrollViewChild(entry.getValue().root);
                iterator.remove();
            }
        }

        for (var player : players) {
            var card = cards.get(player.getUUID());

            if (card == null) {
                card = createCard(player.getUUID());

                cards.put(player.getUUID(), card);
                scroller.addScrollViewChild(card.root);
            }

            var portrait = PortraitRenderService.getPortrait(player);

            if (portrait != null)
                card.setPortrait(portrait);
        }

        if (selectedPlayer == null || !desired.containsKey(selectedPlayer))
            selectedPlayer = desired.isEmpty() ? null : desired.keySet().iterator().next();

        var localPlayerId = minecraft.player.getUUID();

        for (var entry : cards.entrySet())
            entry.getValue().setSelf(entry.getKey().equals(localPlayerId));

        var ordered = new ArrayList<UIElement>();

        for (var uuid : desired.keySet())
            ordered.add(cards.get(uuid).root);

        if (scroller.getContentHost().getChildren().size() == ordered.size()
            && !scroller.getContentHost().getChildren().equals(ordered)) {
            scroller.getContentHost().reorderChildren(ordered);
        }
    }

    private CardView createCard(UUID playerId) {
        var root = new UIElement();

        root.layout(layout -> layout
            .width(46)
            .height(48)
            .positionType(TaffyPosition.RELATIVE)
        );

        var background = new UIElement();

        background.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(4)
            .top(6)
            .width(38)
            .height(38)
        );

        background.style(style -> style.background(new ColorRectTexture(TEAMMATE_BG)));
        background.setAllowHitTest(false);

        var portrait = new UIElement();

        portrait.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(4)
            .top(6)
            .width(38)
            .height(38)
        );

        portrait.setAllowHitTest(false);

        var border = new UIElement();

        border.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(46)
            .height(48)
        );

        border.style(style -> style.background(SpriteTexture.of(TEAMMATE_BORDER_TEXTURE)));
        border.setAllowHitTest(false);

        var hoverBorder = new UIElement();

        hoverBorder.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(2)
            .width(46)
            .height(46)
        );

        hoverBorder.style(style -> style.background(
            SpriteTexture.of(BORDER_HOVER_TEXTURE).setColor(0x80FFFFFF)
        ));
        hoverBorder.setDisplay(false);
        hoverBorder.setAllowHitTest(false);

        root.addChildren(background, portrait, border, hoverBorder);

        root.addEventListener(UIEvents.CLICK, event -> {
            if (event.button == 0)
                onPortraitClicked(playerId);
        });

        return new CardView(root, background, portrait, border, hoverBorder);
    }

    private void onPortraitClicked(UUID playerId) {
        var now = System.nanoTime();

        if (!playerId.equals(lastClickedPlayer)
            || now - lastClickNanos > DOUBLE_CLICK_INTERVAL_NANOS) {
            lastClickedPlayer = playerId;
            lastClickNanos = now;
            return;
        }

        lastClickedPlayer = null;
        lastClickNanos = 0L;

        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null)
            return;

        var player = minecraft.level.players().stream()
            .filter(candidate -> candidate.getUUID().equals(playerId))
            .findFirst()
            .orElse(null);

        if (player == null)
            return;

        MineCrpgClient.getRuntime()
            .getCameraSystem()
            .tryFollow(new EntityCameraTarget(player));
    }

    @Override
    public boolean isVisible() {
        return header != null || sidebar != null;
    }

    @Override
    public HoverHint hoverHint(double guiX, double guiY) {
        for (var card : cards.values()) {
            if (card.root.isMouseOver((float) guiX, (float) guiY))
                return new HoverHint(
                    Localization.string("minecrpg.hover.follow_player"),
                    (int) card.root.getPositionX(),
                    (int) card.root.getPositionY(),
                    46,
                    48,
                    HoverHint.Placement.RIGHT
                );
        }

        return null;
    }

    @Override
    public HoverCursor hoverCursor(double guiX, double guiY) {
        for (var card : cards.values()) {
            if (card.root.isMouseOver((float) guiX, (float) guiY))
                return HoverCursor.HAND;
        }

        return null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        if (header != null && header.isMouseOver((float) guiX, (float) guiY))
            return true;

        for (var card : cards.values()) {
            if (card.root.isMouseOver((float) guiX, (float) guiY))
                return true;
        }

        return false;
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
        return handleMousePressed(guiX, guiY, button);
    }

    @Override
    public boolean mouseReleased(double guiX, double guiY, int button) {
        return handleMouseReleased(guiX, guiY, button);
    }

    @Override
    public boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        return handleMouseScrolled(guiX, guiY, deltaX, deltaY);
    }

    public boolean handleMousePressed(double mouseX, double mouseY, int button) {
        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);
        ui.refreshHoveredElement((float) mouseX, (float) mouseY);

        return ui.getWidget().mouseClicked(mouseX, mouseY, button);
    }

    public boolean handleMouseReleased(double mouseX, double mouseY, int button) {
        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);
        ui.refreshHoveredElement((float) mouseX, (float) mouseY);

        return ui.getWidget().mouseReleased(mouseX, mouseY, button);
    }

    public boolean handleMouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);
        ui.refreshHoveredElement((float) mouseX, (float) mouseY);

        return ui.getWidget().mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    private static double toGuiX(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / window.getScreenWidth();
    }

    private static double toGuiY(Minecraft minecraft) {
        var window = minecraft.getWindow();

        return minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / window.getScreenHeight();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
            MineCrpg.MODID,
            "textures/gui/party/" + name
        );
    }

    private static final class CardView {
        private final UIElement root;

        private final UIElement background;

        private final UIElement portrait;

        private final UIElement border;

        private final UIElement hoverBorder;

        private ResourceLocation portraitLocation;

        private boolean self;

        private boolean hovered;

        private CardView(
            UIElement root,
            UIElement background,
            UIElement portrait,
            UIElement border,
            UIElement hoverBorder
        ) {
            this.root = root;
            this.background = background;
            this.portrait = portrait;
            this.border = border;
            this.hoverBorder = hoverBorder;
        }

        private void setHovered(boolean value) {
            if (hovered == value)
                return;

            hovered = value;
            hoverBorder.setDisplay(value);
        }

        private void setPortrait(ResourceLocation location) {
            if (location.equals(portraitLocation))
                return;

            portraitLocation = location;

            portrait.style(style -> style.background(SpriteTexture.of(location)));
        }

        private void setSelf(boolean value) {
            if (self == value)
                return;

            self = value;

            background.style(style -> style.background(new ColorRectTexture(value ? SELF_BG : TEAMMATE_BG)));

            border.style(style -> style.background(SpriteTexture.of(
                value ? SELF_BORDER_TEXTURE : TEAMMATE_BORDER_TEXTURE
            )));
        }
    }
}
