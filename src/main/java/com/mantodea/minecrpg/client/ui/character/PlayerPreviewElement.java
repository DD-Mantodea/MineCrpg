package com.mantodea.minecrpg.client.ui.character;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import com.lowdragmc.lowdraglib2.LDLib2Registries;
import com.lowdragmc.lowdraglib2.gui.ui.elements.Scene;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.registry.AutoRegistry;
import com.lowdragmc.lowdraglib2.registry.annotation.LDLRegister;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Vector3f;

@LDLRegister(name = "player-preview", group = "scene", registry = "ldlib2:ui_element")
public final class PlayerPreviewElement extends Scene {
    private static final float MIN_ZOOM = 1.5F;
    private static final float MAX_ZOOM = 8.0F;

    private static final Set<Entity> HIDDEN_NAMEPLATES =
        Collections.newSetFromMap(new WeakHashMap<>());

    private RemotePlayer previewPlayer;

    public PlayerPreviewElement() {
        super();
        setDraggable(true);
        setScalable(true);
        // Scene uses the same gate for drag/zoom as for block interaction.
        setIntractable(true);
        setRenderFacing(false);
        setRenderSelect(false);
        setShowHoverBlockTips(false);
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        if (LDLib2Registries.UI_ELEMENTS.containKey("player-preview"))
            return;

        var annotation = PlayerPreviewElement.class.getAnnotation(LDLRegister.class);

        AutoRegistry.Holder<LDLRegister, Scene, java.util.function.Supplier<Scene>> holder =
            AutoRegistry.Holder.of(
                annotation,
                (Class<? extends Scene>) (Class<?>) PlayerPreviewElement.class,
                (java.util.function.Supplier<Scene>) PlayerPreviewElement::new
            );

        var registry = LDLib2Registries.UI_ELEMENTS;
        var wasFrozen = registry.isFrozen();

        if (wasFrozen)
            registry.unfreeze();

        try {
            registry.register("player-preview", (AutoRegistry.Holder) holder);
        } finally {
            if (wasFrozen)
                registry.freeze();
        }
    }

    @Override
    public void loadXml(org.w3c.dom.Element element) {
        super.loadXml(element);
        initialize();
    }

    public PlayerPreviewElement initialize() {
        var minecraft = Minecraft.getInstance();

        if (minecraft.level == null || minecraft.player == null)
            return this;

        createScene(minecraft.level);
        setRenderedCore(Collections.emptyList());
        setCenter(new Vector3f(0.0f, 1.0f, 0.0f));
        setCameraYawAndPitch(25.0f, 10.0f);
        setZoom(3.5f);

        previewPlayer = new RemotePlayer(minecraft.level, minecraft.player.getGameProfile());
        previewPlayer.setCustomName(null);
        previewPlayer.setCustomNameVisible(false);
        HIDDEN_NAMEPLATES.add(previewPlayer);

        var source = minecraft.player.getInventory();
        var target = previewPlayer.getInventory();

        for (var index = 0; index < Math.min(source.getContainerSize(), target.getContainerSize()); index++)
            target.setItem(index, source.getItem(index).copy());

        previewPlayer.setPos(0.0, 0.0, 0.0);

        getDummyWorld().addEntity(previewPlayer);
        return this;
    }

    @Override
    protected void onMouseWheel(UIEvent event) {
        if (!isIntractable() || !isScalable() || event.target != this)
            return;

        var delta = event.deltaY < 0.0F ? 0.5F : -0.5F;
        setZoom(Mth.clamp(getZoom() + delta, MIN_ZOOM, MAX_ZOOM));
        event.stopPropagation();
    }

    public static void onRenderNameTag(RenderNameTagEvent event) {
        if (HIDDEN_NAMEPLATES.contains(event.getEntity()))
            event.setCanRender(TriState.FALSE);
    }

    @Override
    protected void onRemoved() {
        super.onRemoved();

        if (previewPlayer != null) {
            HIDDEN_NAMEPLATES.remove(previewPlayer);

            if (getDummyWorld() != null)
                getDummyWorld().removeEntity(previewPlayer.getId(), Entity.RemovalReason.DISCARDED);
        }

        previewPlayer = null;
    }
}
