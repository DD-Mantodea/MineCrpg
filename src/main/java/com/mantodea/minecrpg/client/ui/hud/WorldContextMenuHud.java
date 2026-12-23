package com.mantodea.minecrpg.client.ui.hud;

import java.util.List;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;





public final class WorldContextMenuHud implements ModularHudLayer, HudInputTarget {
    public static final WorldContextMenuHud INSTANCE = new WorldContextMenuHud();

    private final UIElement root = new UIElement();

    private final ContextMenuElement menu = new ContextMenuElement();

    private final ModularUI modularUI;

    private boolean open;

    private WorldContextMenuHud() {
        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
        );
        root.addChild(menu);
        root.setDisplay(false);
        menu.setOnHidden(this::onMenuHidden);
        modularUI = ModularUI.of(UI.of(root));
    }

    public static void openMenu(List<ContextMenuElement.Entry> entries) {
        INSTANCE.show(entries);
    }

    private void show(List<ContextMenuElement.Entry> entries) {
        if (entries == null || entries.isEmpty())
            return;

        var minecraft = Minecraft.getInstance();
        var window = minecraft.getWindow();
        var menuWidth = ContextMenuElement.widthFor(entries);
        var menuHeight = ContextMenuElement.heightFor(entries);
        var mouseX = minecraft.mouseHandler.xpos()
            * window.getGuiScaledWidth()
            / Math.max(1, window.getScreenWidth());
        var mouseY = minecraft.mouseHandler.ypos()
            * window.getGuiScaledHeight()
            / Math.max(1, window.getScreenHeight());
        var x = Mth.clamp((float) mouseX, 4.0F, Math.max(4.0F, window.getGuiScaledWidth() - menuWidth - 4.0F));
        var y = Mth.clamp((float) mouseY, 4.0F, Math.max(4.0F, window.getGuiScaledHeight() - menuHeight - 4.0F));

        menu.showAt(x, y, entries);
        menu.startAnimation();
        root.setDisplay(true);
        open = true;
    }

    public static void closeMenu() {
        INSTANCE.close();
    }

    private void onMenuHidden() {
        if (!open)
            return;

        open = false;
        root.setDisplay(false);
    }

    private void close() {
        if (!open)
            return;

        open = false;
        root.setDisplay(false);
        menu.hideMenu();
    }

    @Override
    public ModularUI getModularUI() {
        return modularUI;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!open)
            return;

        var minecraft = Minecraft.getInstance();

        if (minecraft.screen != null || minecraft.level == null || minecraft.player == null)
            return;

        validModularUI(modularUI);
        var guiX = HudInteraction.toGuiX(minecraft);
        var guiY = HudInteraction.toGuiY(minecraft);
        modularUI.refreshHoveredElement((float) guiX, (float) guiY);
        modularUI.getWidget().mouseMoved(guiX, guiY);
        ModularHudLayer.super.render(graphics, deltaTracker);
    }

    @Override
    public boolean isVisible() {
        return open;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        return open;
    }

    @Override
    public HoverHint hoverHint(double guiX, double guiY) {
        return menu.hoverHintAt((float) guiX, (float) guiY);
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
        if (!open)
            return false;

        if (!menu.isMouseOver((float) guiX, (float) guiY)) {
            close();
            return true;
        }

        validModularUI(modularUI);
        modularUI.refreshHoveredElement((float) guiX, (float) guiY);
        modularUI.getWidget().mouseClicked(guiX, guiY, button);
        return true;
    }

    @Override
    public boolean mouseReleased(double guiX, double guiY, int button) {
        if (!open)
            return false;

        validModularUI(modularUI);
        modularUI.refreshHoveredElement((float) guiX, (float) guiY);
        modularUI.getWidget().mouseReleased(guiX, guiY, button);
        return true;
    }

    @Override
    public boolean mouseScrolled(double guiX, double guiY, double deltaX, double deltaY) {
        if (!open)
            return false;

        validModularUI(modularUI);
        modularUI.refreshHoveredElement((float) guiX, (float) guiY);
        modularUI.getWidget().mouseScrolled(guiX, guiY, deltaX, deltaY);
        return true;
    }

    @Override
    public void onOutsideClick() {
        close();
    }
}
