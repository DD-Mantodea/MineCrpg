package com.mantodea.xteamy.ruleset.client.ui;

import java.util.Optional;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvents;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.lowdragmc.lowdraglib2.gui.util.WindowDragHelper;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.client.input.CharacterKeyMappings;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;
import com.mantodea.minecrpg.client.ui.component.PanelDragController;
import com.mantodea.minecrpg.client.input.HoverCursor;
import com.mantodea.minecrpg.client.ui.hud.HoverHint;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;
import com.mantodea.minecrpg.client.ui.hud.HudInteraction;
import com.mantodea.minecrpg.client.ui.character.PlayerPreviewElement;
import com.mantodea.minecrpg.client.ui.inventory.CharacterItemSlot;
import com.mantodea.minecrpg.client.ui.inventory.ManagedInventoryElement;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataManager;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataSyncStore;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.rules.character.XTeamYCharacterRules;
import net.minecraft.client.Minecraft;

import dev.vfyjxf.taffy.style.AlignContent;
import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.lwjgl.glfw.GLFW;
import com.mantodea.minecrpg.inventory.CurioSlotAccess;
import net.minecraft.world.entity.player.Inventory;

public final class CharacterSheetUi implements ModularHudLayer, HudInputTarget {
    public static final CharacterSheetUi INSTANCE = new CharacterSheetUi();

    private final PanelDragController dragController = new PanelDragController(540, 360);

    private long appliedRevision = -1;

    private ContextMenuElement activeContextMenu;

    private ModularUI modularUI;

    private UIElement root;

    private UIElement panel;

    private UIElement closeButton;

    private UIElement closeHover;

    private UIElement dragHandle;

    private boolean open;

    private double lastPointerX;

    private double lastPointerY;

    private boolean pointerPressed;

    private long lastHoverDebugAt;

    private CharacterSheetUi() {}

    public static boolean isOpen() {
        return INSTANCE.open;
    }

    public static void open() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.player == null || minecraft.screen != null)
            return;

        INSTANCE.open = !INSTANCE.open;

        if (INSTANCE.open)
            INSTANCE.rebuild();
        else
            INSTANCE.onOutsideClick();

        if (INSTANCE.root != null)
            INSTANCE.root.setDisplay(INSTANCE.open);
    }

    public static void reload() {
        INSTANCE.rebuild();
    }

    public static void close() {
        if (!INSTANCE.open)
            return;

        INSTANCE.open = false;
        INSTANCE.pointerPressed = false;
        INSTANCE.onOutsideClick();

        if (INSTANCE.root != null)
            INSTANCE.root.setDisplay(false);
    }

    private void rebuild() {
        if (modularUI != null)
            modularUI.onRemoved();

        modularUI = null;
        root = null;
        panel = null;
        closeButton = null;
        closeHover = null;
        activeContextMenu = null;
        appliedRevision = -1;

        if (open)
            getModularUI();
    }

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        buildModularUi();
        return modularUI;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (CharacterKeyMappings.OPEN_CHARACTER.consumeClick())
            open();

        var instance = INSTANCE;

        if (instance.open && instance.appliedRevision != CharacterDataSyncStore.revision())
            instance.rebuild();
    }

    @Override
    public boolean isVisible() {
        return open;
    }

    @Override
    public HoverCursor hoverCursor(double guiX, double guiY) {
        if (closeButton != null && closeButton.isMouseOver((float) guiX, (float) guiY))
            return HoverCursor.HAND;

        return null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        if (!open || panel == null)
            return false;

        if (activeContextMenu != null
            && activeContextMenu.isDisplayed()
            && activeContextMenu.isMouseOver((float) guiX, (float) guiY))
            return true;

        return panel.isMouseOver((float) guiX, (float) guiY);
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
        if (!open)
            return false;

        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);

        if (activeContextMenu != null
            && activeContextMenu.isDisplayed()
            && !activeContextMenu.isMouseOver((float) guiX, (float) guiY))
            activeContextMenu.hideMenu();

        pointerPressed = true;
        lastPointerX = guiX;
        lastPointerY = guiY;

        ui.refreshHoveredElement((float) guiX, (float) guiY);
        ui.getWidget().mouseClicked(guiX, guiY, button);
        return true;
    }

    @Override
    public boolean mouseReleased(double guiX, double guiY, int button) {
        if (!open)
            return false;

        pointerPressed = false;

        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);
        ui.refreshHoveredElement((float) guiX, (float) guiY);
        ui.getWidget().mouseReleased(guiX, guiY, button);
        return true;
    }

    @Override
    public boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        if (!open)
            return false;

        var ui = getModularUI();

        if (ui == null)
            return false;

        validModularUI(ui);
        ui.refreshHoveredElement((float) guiX, (float) guiY);
        ui.getWidget().mouseScrolled(guiX, guiY, deltaX, deltaY);
        return true;
    }

    @Override
    public void onOutsideClick() {
        if (activeContextMenu != null && activeContextMenu.isDisplayed())
            activeContextMenu.hideMenu();
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!open)
            return;

        var ui = getModularUI();

        if (ui == null)
            return;

        validModularUI(ui);
        updatePointerInput(ui);
        root.setDisplay(open);

        
        
        
        var guiX = HudInteraction.toGuiX(Minecraft.getInstance());
        var guiY = HudInteraction.toGuiY(Minecraft.getInstance());
        ui.getWidget().render(
            graphics,
            (int) Math.round(guiX),
            (int) Math.round(guiY),
            deltaTracker.getGameTimeDeltaPartialTick(false)
        );
    }

    private void updatePointerInput(ModularUI ui) {
        var minecraft = Minecraft.getInstance();
        var guiX = HudInteraction.toGuiX(minecraft);
        var guiY = HudInteraction.toGuiY(minecraft);

        
        ui.refreshHoveredElement((float) guiX, (float) guiY);
        ui.getWidget().mouseMoved(guiX, guiY);

        if (closeButton != null && closeHover != null)
            closeHover.setDisplay(closeButton.isHover());

        var now = System.currentTimeMillis();

        if (now - lastHoverDebugAt >= 500) {
            lastHoverDebugAt = now;
            var hovered = ui.getLastHoveredElement();
            MineCrpg.LOGGER.info(
                "[MineCrpg-CharUIDebug] pointer=({},{}) hovered={} hoveredClass={} panel=({},{})",
                String.format("%.1f", guiX),
                String.format("%.1f", guiY),
                hovered == null ? "null" : hovered.getId(),
                hovered == null ? "null" : hovered.getClass().getSimpleName(),
                dragController.left(),
                dragController.top()
            );
        }

        if (pointerPressed && GLFW.glfwGetMouseButton(
            minecraft.getWindow().getWindow(), GLFW.GLFW_MOUSE_BUTTON_LEFT
        ) == GLFW.GLFW_PRESS) {
            var dx = guiX - lastPointerX;
            var dy = guiY - lastPointerY;
            ui.getWidget().mouseDragged(guiX, guiY, GLFW.GLFW_MOUSE_BUTTON_LEFT, dx, dy);
        }

        lastPointerX = guiX;
        lastPointerY = guiY;
    }

    private ModularUI buildModularUi() {
        try {
            var root = new UIElement();
            root.layout(layout -> layout
                .widthPercent(100)
                .heightPercent(100)
                .flexDirection(FlexDirection.ROW)
                .alignItems(AlignItems.CENTER)
                .justifyContent(AlignContent.CENTER)
            );

            var minecraft = Minecraft.getInstance();
            dragController.ensurePosition(
                minecraft.getWindow().getGuiScaledWidth(),
                minecraft.getWindow().getGuiScaledHeight()
            );

            var panel = new UIElement();
            panel.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(dragController.left())
                .top(dragController.top())
                .width(dragController.width())
                .height(dragController.height())
            );
            panel.style(style -> style.background(
                SpriteTexture.of("minecrpg:textures/gui/character/character_panel.png")
            ));
            var preview = new PlayerPreviewElement().initialize();

            preview.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(0)
                .top(40)
                .width(540)
                .height(318)
            );
            panel.addChild(preview);

            addEquipmentSlots(panel);
            panel.addChild(buildLeftPanel());
            panel.addChild(buildDefensePanel());

            var dragHandle = new UIElement();
            dragHandle.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(0)
                .top(0)
                .width(dragController.width())
                .height(18)
            );
            WindowDragHelper.setDragMove(dragHandle, panel, null,
                event -> dragController.sync(panel));
            panel.addChild(dragHandle);
            this.dragHandle = dragHandle;

            var closeButton = new UIElement();
            closeButton.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(516)
                .top(6)
                .width(15)
                .height(15)
            );
            closeButton.style(style -> style.background(
                SpriteTexture.of("minecrpg:textures/gui/close_button.png")
            ));

            var closeHover = new UIElement();
            closeHover.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(0)
                .top(0)
                .width(15)
                .height(15)
            );
            closeHover.style(style -> style.background(
                SpriteTexture.of("minecrpg:textures/gui/close_hover.png").setColor(0x80FFFFFF)
            ));
            closeHover.setDisplay(false);
            closeHover.setAllowHitTest(false);
            closeButton.addChild(closeHover);
            closeButton.addEventListener(UIEvents.CLICK, event -> {
                if (event.button == 0)
                    close();
            });
            panel.addChild(closeButton);
            this.closeButton = closeButton;
            this.closeHover = closeHover;

            var contextMenu = new ContextMenuElement();
            activeContextMenu = contextMenu;
            panel.addChild(buildBackpackPanel(contextMenu));
            panel.addChild(contextMenu);

            root.addChild(panel);

            var ui = UI.of(root);
            bindCharacterData(ui);
            bindEquipment(ui);
            appliedRevision = CharacterDataSyncStore.revision();

            this.root = root;
            this.panel = panel;
            this.activeContextMenu = contextMenu;
            this.modularUI = ModularUI.of(ui);
            return modularUI;
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("[MineCrpg-CharacterUI] Failed to build Java UI", exception);
            return null;
        }
    }

    private static UIElement buildLeftPanel() {
        var left = new UIElement();
        left.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(7)
            .top(36)
            .width(146)
            .height(319)
            .flexDirection(FlexDirection.COLUMN)
            .paddingTop(10)
            .alignItems(AlignItems.CENTER)
        );
        
        left.style(style -> style
            .background(SpriteTexture.of("minecrpg:textures/gui/character/status_background.png"))
        );

        var race = centeredLabel("", 126, 11);
        race.setId("character-race");
        left.addChild(race);

        var name = centeredLabel("Player", 126, 11);
        name.setId("character-name");
        name.layout(layout -> layout.width(126).height(11).marginTop(4));
        left.addChild(name);

        var level = centeredLabel(Localization.string("minecrpg.character.level", "3"), 126, 11);
        level.setId("character-level");
        left.addChild(level);

        var stats = new UIElement();
        stats.layout(layout -> layout
            .width(126)
            .height(38)
            .flexDirection(FlexDirection.ROW)
            .alignItems(AlignItems.FLEX_START)
            .justifyContent(AlignContent.SPACE_BETWEEN)
            .marginTop(4)
        );

        addStat(stats, Localization.string("minecrpg.attribute.body"), "attribute-body", "4");
        addStat(stats, Localization.string("minecrpg.attribute.agility"), "attribute-agility", "3");
        addStat(stats, Localization.string("minecrpg.attribute.mind"), "attribute-mind", "3");
        addStat(stats, Localization.string("minecrpg.attribute.will"), "attribute-will", "4");
        left.addChild(stats);

        left.addChild(buildSection(Localization.string("minecrpg.character.status")));
        left.addChild(buildSection(Localization.string("minecrpg.character.resistances")));
        left.addChild(buildSection(Localization.string("minecrpg.character.traits")));
        return left;
    }

    private static void addStat(UIElement parent, String title, String id, String value) {
        var stat = new UIElement();
        stat.layout(layout -> layout
            .width(30)
            .height(38)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );

        var label = centeredLabel(title, 30, 11);
        stat.addChild(label);

        var valueLabel = centeredLabel(value, 16, 18);
        valueLabel.setId(id);
        valueLabel.layout(layout -> layout.width(16).height(18));
        valueLabel.style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/parameter_background.png")
        ));
        valueLabel.textStyle(style -> style
            .textAlignHorizontal(Horizontal.CENTER)
            .textAlignVertical(Vertical.CENTER)
        );
        stat.addChild(valueLabel);

        parent.addChild(stat);
    }

    private static UIElement buildSection(String title) {
        var section = new UIElement();
        section.layout(layout -> layout
            .width(126)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
            .marginTop(6)
        );

        var row = new UIElement();
        row.layout(layout -> layout
            .width(80)
            .height(11)
            .flexDirection(FlexDirection.ROW)
            .alignItems(AlignItems.CENTER)
            .justifyContent(AlignContent.CENTER)
        );

        row.addChild(divider("status_title_divider.png"));
        row.addChild(centeredLabel(title, 40, 11));
        row.addChild(divider("status_title_divider_right.png"));
        section.addChild(row);
        return section;
    }

    private static UIElement divider(String texture) {
        var divider = new UIElement();
        divider.layout(layout -> layout.width(25).height(9));
        divider.style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/" + texture)
        ));
        return divider;
    }

    private static UIElement buildDefensePanel() {
        var panel = new UIElement();
        panel.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(238)
            .top(292)
            .width(64)
            .height(40)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );

        panel.addChild(centeredLabel(Localization.string("minecrpg.character.defense"), 64, 11));

        var value = centeredLabel("18", 24, 29);
        value.setId("defense-value");
        value.layout(layout -> layout.width(24).height(29));
        value.style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/defense_level.png")
        ));
        value.textStyle(style -> style
            .textAlignHorizontal(Horizontal.CENTER)
            .textAlignVertical(Vertical.CENTER)
        );
        panel.addChild(value);
        return panel;
    }

    private static UIElement buildBackpackPanel(ContextMenuElement contextMenu) {
        var panel = new UIElement();
        panel.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .right(12)
            .top(44)
            .width(144)
            .height(298)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );
        panel.style(style -> style.background(new ColorRectTexture(0x80322A2D)));

        panel.addChild(buildSection(Localization.string("minecrpg.character.backpack")));

        var inventory = new ManagedInventoryElement()
            .setColumns(6)
            .setSlotRightClickHandler(slot -> CharacterInventoryMenuController.open(slot, contextMenu))
            .initialize();
        inventory.layout(layout -> layout.marginTop(6));
        panel.addChild(inventory);
        return panel;
    }

    private static void addEquipmentSlots(UIElement panel) {
        addEquipmentSlot(panel, "slot-head", 158, 64);
        addEquipmentSlot(panel, "slot-back", 158, 88);
        addEquipmentSlot(panel, "slot-chest", 158, 112);
        addEquipmentSlot(panel, "slot-legs", 158, 136);
        addEquipmentSlot(panel, "slot-feet", 158, 160);
        addEquipmentSlot(panel, "slot-mainhand", 158, 280);
        addEquipmentSlot(panel, "slot-offhand", 182, 280);
        addEquipmentSlot(panel, "slot-necklace", 352, 112);
        addEquipmentSlot(panel, "slot-ring1", 352, 136);
        addEquipmentSlot(panel, "slot-ring2", 352, 160);
        addEquipmentSlot(panel, "slot-ranged", 352, 280);
    }

    private static void addEquipmentSlot(UIElement panel, String id, float left, float top) {
        var slot = new CharacterItemSlot();
        slot.setId(id);
        slot.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(left)
            .top(top)
            .width(CharacterItemSlot.SIZE)
            .height(CharacterItemSlot.SIZE)
        );
        panel.addChild(slot);
    }

    private static Label centeredLabel(String text, float width, float height) {
        var label = new Label();
        label.setText(text, false);
        label.layout(layout -> layout.width(width).height(height));
        label.textStyle(style -> style.textAlignHorizontal(Horizontal.CENTER));
        return label;
    }

    private static void bindCharacterData(UI ui) {
        var player = Minecraft.getInstance().player;

        if (player == null)
            return;

        var race = CharacterDataManager.getText(player, XTeamYCharacterFields.RACE);
        var raceName = XTeamYCharacterRules.raceNameFor(race);
        setLabel(ui, "character-race", raceName == null ? race : raceName);
        setLabel(ui, "character-name", CharacterDataManager.getText(player, XTeamYCharacterFields.NAME));
        setLabel(ui, "character-level", Localization.string(
            "minecrpg.character.level",
            (int) CharacterDataManager.getNumber(player, XTeamYCharacterFields.LEVEL)
        ));
        setLabel(ui, "attribute-body", Integer.toString(
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.BODY)
        ));
        setLabel(ui, "attribute-agility", Integer.toString(
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.AGILITY)
        ));
        setLabel(ui, "attribute-mind", Integer.toString(
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.MIND)
        ));
        setLabel(ui, "attribute-will", Integer.toString(
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.WILL)
        ));
        setLabel(ui, "defense-value", Integer.toString(
            (int) CharacterDataManager.getNumber(player, XTeamYCharacterFields.DEFENSE)
        ));
    }

    private static void setLabel(UI ui, String elementId, String text) {
        var label = ui.selectId(elementId)
            .findFirst()
            .filter(Label.class::isInstance)
            .map(Label.class::cast)
            .orElse(null);

        if (label == null) {
            MineCrpg.LOGGER.warn("[MineCrpg-CharacterUI] missing label id={}", elementId);
            return;
        }

        label.setText(text, false);
    }

    private static void bindEquipment(UI ui) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.player == null)
            return;

        var player = minecraft.player;
        var vanilla = player.getInventory();

        bindVanilla(ui, "slot-head", vanilla, 39, "head");
        bindVanilla(ui, "slot-chest", vanilla, 38, "chest");
        bindVanilla(ui, "slot-legs", vanilla, 37, "legs");
        bindVanilla(ui, "slot-feet", vanilla, 36, "feet");
        bindVanilla(ui, "slot-mainhand", vanilla, vanilla.selected, "mainhand");
        bindVanilla(ui, "slot-offhand", vanilla, 40, "offhand");

        bindCurio(ui, player, "slot-back", "back", 0, "back");
        bindCurio(ui, player, "slot-necklace", "necklace", 0, "necklace");
        bindCurio(ui, player, "slot-ring1", "ring", 0, "ring");
        bindCurio(ui, player, "slot-ring2", "ring", 1, "ring");
        bindCurio(ui, player, "slot-ranged", "ranged", 0, "ranged");
    }

    private static void bindVanilla(
        UI ui,
        String elementId,
        Inventory inventory,
        int inventoryIndex,
        String emptyIcon
    ) {
        findItemSlot(ui, elementId).ifPresent(slot -> {
            applyEmptyIcon(slot, emptyIcon);
            slot.bind(new Slot(inventory, inventoryIndex, 0, 0));
        });
    }

    private static void bindCurio(
        UI ui,
        LocalPlayer player,
        String elementId,
        String curioId,
        int curioIndex,
        String emptyIcon
    ) {
        var stacks = CurioSlotAccess.stacks(player, curioId);

        if (stacks == null || curioIndex >= stacks.getSlots())
            return;

        findItemSlot(ui, elementId).ifPresent(slot -> {
            applyEmptyIcon(slot, emptyIcon);
            slot.bind(stacks, curioIndex);
        });
    }

    private static void applyEmptyIcon(ItemSlot slot, String icon) {
        if (icon == null)
            return;

        slot.slotStyle(style -> style
            .slotOverlay(SpriteTexture.of("minecrpg:textures/gui/character/slot_icons/slot_" + icon + ".png"))
            .showSlotOverlayOnlyEmpty(true)
        );
    }

    private static Optional<ItemSlot> findItemSlot(UI ui, String elementId) {
        return ui.selectId(elementId)
            .filter(ItemSlot.class::isInstance)
            .map(ItemSlot.class::cast)
            .findFirst();
    }

}
