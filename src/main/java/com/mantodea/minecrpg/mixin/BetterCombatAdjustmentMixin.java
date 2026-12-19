package com.mantodea.minecrpg.mixin;

import java.util.Optional;
import java.util.function.Function;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import dev.kosmx.playerAnim.api.layered.AnimationContainer;
import dev.kosmx.playerAnim.api.layered.modifier.AbstractModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier;
import dev.kosmx.playerAnim.api.layered.modifier.AdjustmentModifier.PartModifier;
import dev.kosmx.playerAnim.core.util.Vec3f;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Port of EPC's Better Combat adjustment hook: keep the legs on the resource
 * pack and reduce the huge body tilt added by Better Combat during attacks.
 */
@Mixin(value = AdjustmentModifier.class, remap = false)
public abstract class BetterCombatAdjustmentMixin {
    @Unique
    private static final float MINECRPG_BODY_TILT_SCALE = 0.06666667F;

    @Unique
    @Nullable
    private Boolean minecrpg$betterCombatAttack;

    @Inject(method = "get3DTransform", at = @At("HEAD"), cancellable = true)
    private void minecrpg$leaveLegsToResourcePack(
        String modelName,
        TransformType type,
        float tickDelta,
        Vec3f value0,
        CallbackInfoReturnable<Vec3f> cir
    ) {
        if (("leftLeg".equals(modelName) || "rightLeg".equals(modelName))
            && minecrpg$isBetterCombatAttack()) {
            cir.setReturnValue(value0);
        }
    }

    @WrapOperation(
        method = "get3DTransform",
        at = @At(value = "INVOKE", target = "Ljava/util/function/Function;apply(Ljava/lang/Object;)Ljava/lang/Object;")
    )
    private Object minecrpg$reduceBodyTilt(
        Function<String, Optional<PartModifier>> source,
        Object partName,
        Operation<Object> original
    ) {
        var result = original.call(source, partName);

        if ("body".equals(partName)
            && !FirstPersonMode.isFirstPersonPass()
            && minecrpg$isBetterCombatAttack()) {
            return result instanceof Optional<?> optional
                && optional.isPresent()
                && optional.get() instanceof PartModifier modifier
                ? Optional.of(new PartModifier(
                    modifier.rotation().scale(MINECRPG_BODY_TILT_SCALE),
                    modifier.scale(),
                    modifier.offset()
                ))
                : result;
        }

        return result;
    }

    @Unique
    private boolean minecrpg$isBetterCombatAttack() {
        var known = minecrpg$betterCombatAttack;

        if (known == null) {
            var animation = ((AbstractModifier) (Object) this).getAnim();

            if (animation == null)
                return false;

            known = Boolean.FALSE;

            for (var depth = 0; animation != null && depth < 8; depth++) {
                if (animation.getClass().getName().startsWith("net.bettercombat.")) {
                    known = Boolean.TRUE;
                    break;
                }

                animation = animation instanceof AnimationContainer<?> container ? container.getAnim() : null;
            }

            minecrpg$betterCombatAttack = known;
        }

        return known;
    }
}
