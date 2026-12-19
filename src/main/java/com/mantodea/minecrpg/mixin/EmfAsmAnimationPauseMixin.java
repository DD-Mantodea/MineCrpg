package com.mantodea.minecrpg.mixin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.List;

import com.llamalad7.mixinextras.sugar.Local;
import com.mantodea.minecrpg.client.animation.EmfPausedParts;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import traben.entity_model_features.models.animation.EMFAnimationHandler.AnimLineData;
import traben.entity_model_features.models.animation.math.asm.ASMAnimationHandler;

@Mixin(value = ASMAnimationHandler.class, remap = false)
public abstract class EmfAsmAnimationPauseMixin {
    @Redirect(
        method = "buildFloatConsumers",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
        require = 0
    )
    private boolean minecrpg$skipPausedFloatConsumer(
        List<Object> list,
        Object consumer,
        @Local(name = "line") AnimLineData line
    ) {
        return list.add(wrapConsumer(consumer, line.partToApplyTo));
    }

    @Redirect(
        method = "buildBoolConsumers",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"),
        require = 0
    )
    private boolean minecrpg$skipPausedBoolConsumer(
        List<Object> list,
        Object consumer,
        @Local(name = "line") AnimLineData line
    ) {
        return list.add(wrapConsumer(consumer, line.partToApplyTo));
    }

    private static Object wrapConsumer(Object consumer, Object part) {
        if (part == null || consumer == null)
            return consumer;

        var interfaces = consumer.getClass().getInterfaces();

        if (interfaces.length == 0)
            return consumer;

        return Proxy.newProxyInstance(
            consumer.getClass().getClassLoader(),
            interfaces,
            (proxy, method, args) -> {
                if ("accept".equals(method.getName()) && EmfPausedParts.isPaused(part))
                    return null;

                try {
                    return method.invoke(consumer, args);
                } catch (InvocationTargetException exception) {
                    throw exception.getCause();
                }
            }
        );
    }
}
