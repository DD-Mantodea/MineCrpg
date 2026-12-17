package com.mantodea.minecrpg.client.ui.inventory;

import com.lowdragmc.lowdraglib2.LDLib2Registries;
import com.lowdragmc.lowdraglib2.gui.texture.SpriteTexture;
import com.lowdragmc.lowdraglib2.gui.ui.elements.ItemSlot;
import com.lowdragmc.lowdraglib2.gui.ui.event.UIEvent;
import com.lowdragmc.lowdraglib2.registry.AutoRegistry;
import com.lowdragmc.lowdraglib2.registry.annotation.LDLRegister;

import dev.vfyjxf.taffy.style.AlignItems;

@LDLRegister(name = "character-item-slot", group = "inventory", registry = "ldlib2:ui_element")
public final class CharacterItemSlot extends ItemSlot {
    public static final int SIZE = 24;

    private Runnable rightClickHandler;

    public CharacterItemSlot() {
        super();

        layout(layout -> layout
            .width(SIZE)
            .height(SIZE)
            .paddingAll(0)
            .alignItems(AlignItems.CENTER)
        );

        style(style -> style.background(
            SpriteTexture.of("minecrpg:textures/gui/character/slot_frame.png")
        ));
    }

    public CharacterItemSlot setRightClickHandler(Runnable rightClickHandler) {
        this.rightClickHandler = rightClickHandler;
        return this;
    }

    @Override
    protected void onMouseDown(UIEvent event) {
        if (event.button == 1 && rightClickHandler != null) {
            rightClickHandler.run();
            event.stopPropagation();
            return;
        }

        super.onMouseDown(event);
    }

    @Override
    public void loadXml(org.w3c.dom.Element element) {
        super.loadXml(element);

        if (element.hasAttribute("slot-id"))
            setId(element.getAttribute("slot-id"));
    }

    @SuppressWarnings("unchecked")
    public static void register() {
        if (LDLib2Registries.UI_ELEMENTS.containKey("character-item-slot"))
            return;

        var annotation = CharacterItemSlot.class.getAnnotation(LDLRegister.class);

        AutoRegistry.Holder<LDLRegister, ItemSlot, java.util.function.Supplier<ItemSlot>> holder =
            AutoRegistry.Holder.of(
                annotation,
                (Class<? extends ItemSlot>) (Class<?>) CharacterItemSlot.class,
                (java.util.function.Supplier<ItemSlot>) CharacterItemSlot::new
            );

        var registry = LDLib2Registries.UI_ELEMENTS;
        var wasFrozen = registry.isFrozen();

        if (wasFrozen)
            registry.unfreeze();

        try {
            registry.register("character-item-slot", (AutoRegistry.Holder) holder);
        } finally {
            if (wasFrozen)
                registry.freeze();
        }
    }
}
