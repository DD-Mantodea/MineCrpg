package com.mantodea.minecrpg.mixin;

import com.mantodea.minecrpg.client.interaction.OutlineSelection;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityOutlineMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void minecrpg$highlightHoveredEntity(CallbackInfoReturnable<Boolean> callback) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (OutlineSelection.isHovered((Entity) (Object) this))
            callback.setReturnValue(true);
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void minecrpg$yellowOutline(CallbackInfoReturnable<Integer> callback) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (OutlineSelection.isHovered((Entity) (Object) this))
            callback.setReturnValue(0xFFD24A);
    }
}
