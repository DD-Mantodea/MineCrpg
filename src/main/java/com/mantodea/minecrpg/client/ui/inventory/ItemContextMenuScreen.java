package com.mantodea.minecrpg.client.ui.inventory;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Button;
import com.mantodea.minecrpg.client.ui.character.CharacterSheetUi;
import com.mantodea.minecrpg.inventory.ManagedInventoryNetwork;

import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ItemContextMenuScreen extends ModularUIScreen {
    private final net.minecraft.client.gui.screens.Screen previousScreen;

    private ItemContextMenuScreen(ModularUI modularUI, net.minecraft.client.gui.screens.Screen previousScreen) {
        super(modularUI, Component.literal("Item Actions"));
        this.previousScreen = previousScreen;
    }

    public static void openWorldItem(int entityId) {
        open(false, entityId, -1);
    }

    public static void openInventorySlot(int slot) {
        open(true, -1, slot);
    }

    private static void open(boolean inventory, int entityId, int slot) {
        var minecraft = Minecraft.getInstance();

        if (minecraft.screen != null && !CharacterSheetUi.isOpen())
            return;

        var previousScreen = minecraft.screen;

        var actions = inventory
            ? java.util.List.of(
                new Action("丢弃", () -> ManagedInventoryNetwork.requestDrop(slot)),
                new Action("取消", () -> {})
            )
            : java.util.List.of(
                new Action("拾取", () -> ManagedInventoryNetwork.requestPickup(entityId)),
                new Action("取消", () -> {})
            );

        var panelWidth = 96;
        var panelHeight = 14 + actions.size() * 17;

        var root = new UIElement();
        root.layout(layout -> layout
            .width(minecraft.getWindow().getGuiScaledWidth())
            .height(minecraft.getWindow().getGuiScaledHeight())
        );

        var panel = new UIElement();
        panel.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(menuLeft(minecraft, panelWidth))
            .top(menuTop(minecraft, panelHeight))
            .width(panelWidth)
            .height(panelHeight)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );
        panel.style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/context_menu.png")
                .setBorder(8, 8, 8, 8)
        ));

        for (var action : actions) {
            var button = new Button();
            button.setText(action.label(), false);
            button.layout(layout -> layout.width(panelWidth - 12).height(15).marginTop(1));
            button.setOnClick(event -> {
                action.action().run();
                minecraft.setScreen(previousScreen);
            });
            panel.addChild(button);
        }

        root.addChild(panel);
        minecraft.setScreen(new ItemContextMenuScreen(ModularUI.of(UI.of(root)), previousScreen));
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(previousScreen);
    }

    private static int menuLeft(Minecraft minecraft, int width) {
        var window = minecraft.getWindow();
        var mouseX = minecraft.mouseHandler.xpos() / Math.max(1, window.getScreenWidth()) * window.getGuiScaledWidth();
        return Mth.clamp((int) mouseX - width / 2, 4, Math.max(4, window.getGuiScaledWidth() - width - 4));
    }

    private static int menuTop(Minecraft minecraft, int height) {
        var window = minecraft.getWindow();
        var mouseY = minecraft.mouseHandler.ypos() / Math.max(1, window.getScreenHeight()) * window.getGuiScaledHeight();
        return Mth.clamp((int) mouseY + 6, 4, Math.max(4, window.getGuiScaledHeight() - height - 4));
    }

    private record Action(String label, Runnable action) {}
}
