package com.mantodea.minecrpg.client.ui.inventory;

import java.util.ArrayList;
import java.util.List;

import com.lowdragmc.lowdraglib2.gui.holder.ModularUIScreen;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class ItemContextMenuScreen extends ModularUIScreen {
    private final Screen previousScreen;

    private final ContextMenuElement menu;

    private ItemContextMenuScreen(ModularUI modularUI, Screen previousScreen, ContextMenuElement menu) {
        super(modularUI, Component.literal("World Actions"));
        this.previousScreen = previousScreen;
        this.menu = menu;
    }

    public static void openMenu(List<ContextMenuElement.Entry> actions) {
        var minecraft = Minecraft.getInstance();

        var previousScreen = minecraft.screen;
        var wrapped = new ArrayList<ContextMenuElement.Entry>();

        for (var action : actions) {
            wrapped.add(new ContextMenuElement.Entry(action.label(), () -> {
                action.action().run();
                minecraft.setScreen(previousScreen);
            }));
        }

        var rootWidth = Math.max(1, minecraft.getWindow().getGuiScaledWidth());
        var rootHeight = Math.max(1, minecraft.getWindow().getGuiScaledHeight());
        var root = new UIElement();
        root.layout(layout -> layout.width(rootWidth).height(rootHeight));

        var menuWidth = ContextMenuElement.widthFor(wrapped);
        var menuHeight = ContextMenuElement.heightFor(wrapped);
        var window = minecraft.getWindow();
        var mouseX = minecraft.mouseHandler.xpos() / Math.max(1, window.getScreenWidth()) * window.getGuiScaledWidth();
        var mouseY = minecraft.mouseHandler.ypos() / Math.max(1, window.getScreenHeight()) * window.getGuiScaledHeight();
        var menuX = Mth.clamp((int) mouseX, 4, Math.max(4, window.getGuiScaledWidth() - menuWidth - 4));
        var menuY = Mth.clamp((int) mouseY, 4, Math.max(4, window.getGuiScaledHeight() - menuHeight - 4));

        var menu = new ContextMenuElement();
        menu.showAt(menuX, menuY, wrapped);
        root.addChild(menu);

        minecraft.setScreen(new ItemContextMenuScreen(ModularUI.of(UI.of(root)), previousScreen, menu));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!menu.isMouseOver((float) mouseX, (float) mouseY)) {
            Minecraft.getInstance().setScreen(previousScreen);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(previousScreen);
    }

}
