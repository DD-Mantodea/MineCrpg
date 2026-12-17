package com.mantodea.minecrpg.client.ui.character;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Horizontal;
import com.lowdragmc.lowdraglib2.gui.ui.data.Vertical;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.input.CharacterKeyMappings;
import com.mantodea.minecrpg.client.ui.inventory.CharacterItemSlot;
import com.mantodea.minecrpg.client.ui.inventory.ItemContextMenuOverlay;
import com.mantodea.minecrpg.client.ui.inventory.ManagedInventoryElement;
import com.mantodea.minecrpg.inventory.ManagedInventoryNetwork;
import com.mantodea.minecrpg.engine.character.CharacterRules;
import com.mantodea.minecrpg.engine.character.CharacterSyncStore;

import dev.vfyjxf.taffy.style.AlignContent;
import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

public final class CharacterSheetUi {
    private static long appliedRevision = -1;

    private static float panelLeft = -1;
    private static float panelTop = -1;

    private static boolean panelDragging;

    private static UIElement activePanel;

    private static ItemContextMenuOverlay activeContextMenu;

    private static final int PANEL_DRAG_HANDLE_WIDTH = 240;

    private static final int PANEL_DRAG_HANDLE_HEIGHT = 18;

    private CharacterSheetUi() {}

    public static boolean isOpen() {
        return Minecraft.getInstance().screen instanceof CharacterSheetScreen;
    }

    public static boolean isPanelDragHandle(double guiX, double guiY) {
        var left = panelLeft + (540 - PANEL_DRAG_HANDLE_WIDTH) / 2.0f;
        var right = left + PANEL_DRAG_HANDLE_WIDTH;
        return guiX >= left && guiX <= right
            && guiY >= panelTop && guiY <= panelTop + PANEL_DRAG_HANDLE_HEIGHT;
    }

    public static void showInventoryMenu(int slot) {
        if (activeContextMenu == null)
            return;

        var column = slot % 6;
        var row = slot / 6;
        var x = Math.min(384 + column * CharacterItemSlot.SIZE + 24, 540 - ItemContextMenuOverlay.WIDTH - 8);
        var y = Math.min(67 + row * CharacterItemSlot.SIZE, 360 - 48);
        activeContextMenu.showAt(x, y, java.util.List.of(
            new ItemContextMenuOverlay.Entry("丢弃", () -> ManagedInventoryNetwork.requestDrop(slot)),
            new ItemContextMenuOverlay.Entry("取消", () -> {})
        ));
    }

    public static boolean isPanelDragging() {
        return panelDragging;
    }

    public static void setPanelDragging(boolean dragging) {
        panelDragging = dragging;
    }

    public static void movePanel(double dx, double dy) {
        if (activePanel == null)
            return;

        var minecraft = Minecraft.getInstance();
        panelLeft += (float) dx;
        panelTop += (float) dy;
        panelLeft = Math.max(0, Math.min(panelLeft, minecraft.getWindow().getGuiScaledWidth() - 540));
        panelTop = Math.max(0, Math.min(panelTop, minecraft.getWindow().getGuiScaledHeight() - 360));
        activePanel.layout(layout -> layout.left(panelLeft).top(panelTop));
    }

    public static void open() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.player == null)
            return;

        if (minecraft.screen instanceof CharacterSheetScreen) {
            minecraft.setScreen(null);
            return;
        }

        if (minecraft.screen != null)
            return;

        var ui = buildModularUi();

        if (ui == null)
            return;

        minecraft.setScreen(new CharacterSheetScreen(ui));
    }

    public static void reload() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.screen instanceof CharacterSheetScreen) {
            var ui = buildModularUi();

            if (ui != null)
                minecraft.setScreen(new CharacterSheetScreen(ui));
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        while (CharacterKeyMappings.OPEN_CHARACTER.consumeClick())
            open();

        var minecraft = Minecraft.getInstance();

        if (minecraft.screen instanceof CharacterSheetScreen
            && appliedRevision != CharacterSyncStore.revision()) {
            var ui = buildModularUi();

            if (ui != null)
                minecraft.setScreen(new CharacterSheetScreen(ui));
        }
    }

    private static ModularUI buildModularUi() {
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
            if (panelLeft < 0)
                panelLeft = Math.max(0, (minecraft.getWindow().getGuiScaledWidth() - 540) / 2.0f);
            if (panelTop < 0)
                panelTop = Math.max(0, (minecraft.getWindow().getGuiScaledHeight() - 360) / 2.0f);

            var panel = new UIElement();
            panel.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(panelLeft)
                .top(panelTop)
                .width(540)
                .height(360)
            );
            panel.style(style -> style.background(
                SpriteTexture.of("minecrpg:textures/gui/character/character_panel.png")
            ));
            activePanel = panel;

            var preview = new PlayerPreviewElement().initialize();
            preview.layout(layout -> layout
                .positionType(TaffyPosition.ABSOLUTE)
                .left(194)
                .top(44)
                .width(152)
                .height(298)
            );
            panel.addChild(preview);

            addEquipmentSlots(panel);
            panel.addChild(buildLeftPanel());
            panel.addChild(buildDefensePanel());

            var contextMenu = new ItemContextMenuOverlay();
            activeContextMenu = contextMenu;
            panel.addChild(buildBackpackPanel(contextMenu));
            panel.addChild(contextMenu);

            root.addChild(panel);

            var ui = UI.of(root);
            bindCharacterData(ui);
            bindEquipment(ui);
            appliedRevision = CharacterSyncStore.revision();

            return ModularUI.of(ui);
        } catch (RuntimeException exception) {
            MineCrpg.LOGGER.error("[MineCrpg-CharacterUI] Failed to build Java UI", exception);
            return null;
        }
    }

    private static UIElement buildLeftPanel() {
        var left = new UIElement();
        left.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(12)
            .top(44)
            .width(136)
            .height(298)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );

        var race = centeredLabel("半高精灵", 126, 11);
        race.setId("character-race");
        left.addChild(race);

        var name = centeredLabel("Player", 126, 11);
        name.setId("character-name");
        name.layout(layout -> layout.width(126).height(11).marginTop(4));
        left.addChild(name);

        var level = centeredLabel("等级 3", 126, 11);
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

        addStat(stats, "体魄", "attribute-body", "4");
        addStat(stats, "机敏", "attribute-agility", "3");
        addStat(stats, "心智", "attribute-mind", "3");
        addStat(stats, "意志", "attribute-will", "4");
        left.addChild(stats);

        left.addChild(buildSection("状态"));
        left.addChild(buildSection("抗性"));
        left.addChild(buildSection("特性"));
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

        panel.addChild(centeredLabel("防御等级", 64, 11));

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

    private static UIElement buildBackpackPanel(ItemContextMenuOverlay contextMenu) {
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

        panel.addChild(buildSection("背包"));

        var inventory = new ManagedInventoryElement()
            .setColumns(6)
            .setSlotRightClickHandler(CharacterSheetUi::showInventoryMenu)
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
        var profile = CharacterSyncStore.get();

        if (profile == null)
            return;

        setLabel(ui, "character-race",
            profile.raceId == null ? "" : CharacterRules.raceName(profile.raceId));
        setLabel(ui, "character-name", profile.name == null ? "" : profile.name);
        setLabel(ui, "character-level", "等级 " + profile.level);
        setLabel(ui, "attribute-body", Integer.toString(profile.body));
        setLabel(ui, "attribute-agility", Integer.toString(profile.agility));
        setLabel(ui, "attribute-mind", Integer.toString(profile.mind));
        setLabel(ui, "attribute-will", Integer.toString(profile.will));
        setLabel(ui, "defense-value", Integer.toString(profile.defense));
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
        net.minecraft.world.entity.player.Inventory inventory,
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
        var curios = CuriosApi.getCuriosInventory(player).orElse(null);

        if (curios == null)
            return;

        var handler = curios.getStacksHandler(curioId).orElse(null);

        if (handler == null)
            return;

        var stacks = handler.getStacks();

        if (curioIndex >= stacks.getSlots())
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

    private static java.util.Optional<ItemSlot> findItemSlot(UI ui, String elementId) {
        return ui.selectId(elementId)
            .filter(ItemSlot.class::isInstance)
            .map(ItemSlot.class::cast)
            .findFirst();
    }

    private static final class CharacterSheetScreen extends ModularUIScreen {
        private CharacterSheetScreen(ModularUI modularUI) {
            super(modularUI, Component.literal("Character"));
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0 && CharacterSheetUi.isPanelDragHandle(mouseX, mouseY)) {
                CharacterSheetUi.setPanelDragging(true);
                return true;
            }

            return super.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            if (button == 0 && CharacterSheetUi.isPanelDragging()) {
                CharacterSheetUi.movePanel(dragX, dragY);
                return true;
            }

            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            if (button == 0)
                CharacterSheetUi.setPanelDragging(false);

            return super.mouseReleased(mouseX, mouseY, button);
        }
    }
}
