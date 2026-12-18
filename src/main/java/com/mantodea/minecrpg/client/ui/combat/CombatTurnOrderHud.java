package com.mantodea.minecrpg.client.ui.combat;

import java.util.UUID;

import com.lowdragmc.lowdraglib2.gui.hud.ModularHudLayer;
import com.lowdragmc.lowdraglib2.gui.texture.ColorRectTexture;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.ModularUI;
import com.lowdragmc.lowdraglib2.gui.ui.UI;
import com.lowdragmc.lowdraglib2.gui.ui.UIElement;
import com.lowdragmc.lowdraglib2.gui.ui.data.Transform2D;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Label;
import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.ui.portrait.PortraitRenderService;
import com.mantodea.minecrpg.client.ui.hud.HudInputTarget;
import com.mantodea.minecrpg.engine.combat.CombatHudEntry;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.combat.CombatHudSnapshot;
import com.mantodea.minecrpg.engine.combat.CombatHudStore;

import dev.vfyjxf.taffy.style.AlignItems;
import dev.vfyjxf.taffy.style.FlexDirection;
import dev.vfyjxf.taffy.style.TaffyPosition;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

public final class CombatTurnOrderHud implements ModularHudLayer, HudInputTarget {
    public static final CombatTurnOrderHud INSTANCE = new CombatTurnOrderHud();

    private static final ResourceLocation SELF_BORDER = texture("border_self.png");

    private static final ResourceLocation TEAMMATE_BORDER = texture("border_teammate.png");

    private static final ResourceLocation ENEMY_BORDER = texture("border_enemy.png");

    private static final int SELF_BG = 0xFFB1823F;

    private static final int TEAMMATE_BG = 0xFF514C4E;

    private static final int ENEMY_BG = 0xFF460B08;

    private ModularUI modularUI;

    private UIElement root;

    private UIElement orderRow;

    private boolean active;

    private String lastSignature = "";

    private CombatTurnOrderHud() {}

    @Override
    public boolean isVisible() {
        return active && root != null && orderRow != null;
    }

    @Override
    public boolean isMouseOver(double guiX, double guiY) {
        return orderRow != null && orderRow.isMouseOver((float) guiX, (float) guiY);
    }

    @Override
    public boolean mouseClicked(double guiX, double guiY, int button) {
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

    @Override
    public ModularUI getModularUI() {
        if (modularUI != null)
            return modularUI;

        var root = new UIElement();

        root.layout(layout -> layout
            .widthPercent(100)
            .heightPercent(100)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
            .paddingTop(0)
        );

        var orderRow = new UIElement();

        orderRow.layout(layout -> layout
            .height(64)
            .flexDirection(FlexDirection.ROW)
            .alignItems(AlignItems.FLEX_START)
            .gapColumn(4)
            .marginTop(0)
        );

        root.addChild(orderRow);

        root.setDisplay(false);

        this.root = root;
        this.orderRow = orderRow;
        this.modularUI = ModularUI.of(UI.of(root));

        MineCrpg.LOGGER.info("[MineCrpg-CombatHUD] turn order UI built");

        return modularUI;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var ui = getModularUI();

        if (ui == null)
            return;

        validModularUI(ui);

        updateFromSnapshot();

        ModularHudLayer.super.render(graphics, deltaTracker);
    }

    private void updateFromSnapshot() {
        var snapshot = CombatHudStore.get();
        var active = snapshot.active && snapshot.order != null && !snapshot.order.isEmpty();

        this.active = active;
        root.setDisplay(active);

        if (!active) {
            lastSignature = "";

            return;
        }

        var signature = signature(snapshot);

        if (signature.equals(lastSignature))
            return;

        lastSignature = signature;
        orderRow.clearAllChildren();

        for (var combatant : snapshot.order)
            orderRow.addChild(createCard(combatant));

        MineCrpg.LOGGER.info(
            "[MineCrpg-CombatHUD] render active session={} round={} order={}",
            snapshot.sessionId,
            snapshot.round,
            snapshot.order.size()
        );
    }

    private static boolean isSelf(CombatHudEntry combatant) {
        var player = Minecraft.getInstance().player;
        return player != null && combatant.id != null && combatant.id.equals(player.getStringUUID());
    }

    private static int backgroundFor(CombatHudEntry combatant) {
        if ("ENEMY".equals(combatant.side))
            return ENEMY_BG;

        return isSelf(combatant) ? SELF_BG : TEAMMATE_BG;
    }

    private static ResourceLocation borderFor(CombatHudEntry combatant) {
        if ("ENEMY".equals(combatant.side))
            return ENEMY_BORDER;

        return isSelf(combatant) ? SELF_BORDER : TEAMMATE_BORDER;
    }

    private UIElement createCard(CombatHudEntry combatant) {
        var wrapper = new UIElement();

        wrapper.layout(layout -> layout
            .width(46)
            .height(64)
            .flexDirection(FlexDirection.COLUMN)
            .alignItems(AlignItems.CENTER)
        );

        var scale = combatant.current ? 1.0f : 0.82f;

        wrapper.style(style -> style.transform2D(
            new Transform2D()
                .pivot(0.5f, 0f)
                .scale(scale)
        ));

        var card = new UIElement();

        card.layout(layout -> layout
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

        background.style(style -> style.background(new ColorRectTexture(backgroundFor(combatant))));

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

        var player = findPlayer(combatant.id);
        var portraitLocation = (ResourceLocation) null;

        if (player != null) {
            portraitLocation = PortraitRenderService.getPortrait(player);
        } else {
            var npc = findNpc(combatant.id);

            if (npc != null)
                portraitLocation = PortraitRenderService.getPortrait(npc);
        }

        var resolvedPortrait = portraitLocation;

        if (resolvedPortrait != null)
            portrait.style(style -> style.background(SpriteTexture.of(resolvedPortrait)));
        else
            portrait.style(style -> style.background(new ColorRectTexture(backgroundFor(combatant))));

        var border = new UIElement();

        border.layout(layout -> layout
            .positionType(TaffyPosition.ABSOLUTE)
            .left(0)
            .top(0)
            .width(46)
            .height(48)
        );

        border.style(style -> style.background(SpriteTexture.of(borderFor(combatant))));

        border.setAllowHitTest(false);

        card.addChildren(background, portrait, border);

        var name = new Label();

        name.setText(combatant.name == null ? "" : combatant.name);
        name.layout(layout -> layout.width(46).height(12));
        name.textStyle(style -> style.textColor(0xFFE6D8B8).textShadow(true));

        wrapper.addChildren(card, name);

        return wrapper;
    }

    private static NpcEntity findNpc(String id) {
        try {
            var minecraft = Minecraft.getInstance();

            if (minecraft.level == null)
                return null;

            var uuid = UUID.fromString(id);

            for (var entity : minecraft.level.entitiesForRendering()) {
                if (entity instanceof NpcEntity npc && npc.getUUID().equals(uuid))
                    return npc;
            }

            return null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static AbstractClientPlayer findPlayer(String id) {
        try {
            var uuid = UUID.fromString(id);
            var minecraft = Minecraft.getInstance();

            if (minecraft.level == null)
                return null;

            return minecraft.level.players().stream()
                .filter(player -> player.getUUID().equals(uuid))
                .findFirst()
                .orElse(null);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static String signature(CombatHudSnapshot snapshot) {
        var builder = new StringBuilder();

        builder.append(snapshot.sessionId)
            .append('|')
            .append(snapshot.round)
            .append('|');

        if (snapshot.order != null) {
            for (var combatant : snapshot.order) {
                builder.append(combatant.id)
                    .append(':')
                    .append(combatant.name)
                    .append(':')
                    .append(combatant.side)
                    .append(':')
                    .append(combatant.hp)
                    .append('/')
                    .append(combatant.maxHp)
                    .append(':')
                    .append(combatant.dying)
                    .append(':')
                    .append(combatant.current)
                    .append(';');
            }
        }

        return builder.toString();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
            MineCrpg.MODID,
            "textures/gui/party/" + name
        );
    }
}
