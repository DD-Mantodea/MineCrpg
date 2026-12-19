package com.mantodea.minecrpg.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import traben.entity_model_features.models.parts.EMFModelPartVanilla;

@Mixin(value = EMFModelPartVanilla.class, remap = false)
public interface EmfModelPartVanillaAccessor {
    @Accessor("name")
    String minecrpg$getName();
}
