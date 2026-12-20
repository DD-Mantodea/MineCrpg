package com.mantodea.minecrpg.engine.attribute;

import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public enum AttributeModifierOperation {
    ADD_VALUE(AttributeModifier.Operation.ADD_VALUE),
    ADD_MULTIPLIED_BASE(AttributeModifier.Operation.ADD_MULTIPLIED_BASE),
    ADD_MULTIPLIED_TOTAL(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

    private final AttributeModifier.Operation neoForgeOperation;

    AttributeModifierOperation(AttributeModifier.Operation neoForgeOperation) {
        this.neoForgeOperation = neoForgeOperation;
    }

    public AttributeModifier.Operation neoForgeOperation() {
        return neoForgeOperation;
    }

    public static AttributeModifierOperation fromNeoForge(AttributeModifier.Operation operation) {
        return switch (operation) {
            case ADD_VALUE -> ADD_VALUE;
            case ADD_MULTIPLIED_BASE -> ADD_MULTIPLIED_BASE;
            case ADD_MULTIPLIED_TOTAL -> ADD_MULTIPLIED_TOTAL;
        };
    }
}
