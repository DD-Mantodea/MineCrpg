package com.mantodea.minecrpg.client.navigation;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class BlockTargetProjector {
    private BlockTargetProjector() {}

    public static BlockHitResult projectToGround(ClientLevel level, BlockHitResult hit, Player player) {
        if (hit == null)
            return null;

        var location = hit.getLocation();

        var direction = hit.getDirection();

        var offset = 0.01;

        var startX = location.x + direction.getStepX() * offset;

        var startZ = location.z + direction.getStepZ() * offset;

        var startY = direction.getStepY() < 0
            ? location.y - 0.1
            : Math.max(location.y, hit.getBlockPos().getY() + 1.0) + 0.1;

        var start = new Vec3(startX, startY, startZ);

        var end = new Vec3(start.x, level.getMinBuildHeight(), start.z);

        var projected = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));

        if (projected.getType() == BlockHitResult.Type.BLOCK)
            return projected;

        return null;
    }
}
