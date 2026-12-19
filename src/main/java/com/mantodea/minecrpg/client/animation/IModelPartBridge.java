package com.mantodea.minecrpg.client.animation;

import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

public interface IModelPartBridge {
    void minecrpg$setFollowTarget(@Nullable ModelPart target, @Nullable FollowReference reference);

    @Nullable
    ModelPart minecrpg$getFollowTarget();

    @Nullable
    FollowReference minecrpg$getFollowReference();
}
