package com.mantodea.minecrpg.client.interaction;

import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.interaction.block.BlockInteractions;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class WorldTargetResolver {
    private WorldTargetResolver() {}

    public static InteractableTarget resolve(
        ClientLevel level,
        Player player,
        Vec3 rayStart,
        Vec3 fullRayEnd,
        BlockHitResult blockHit,
        Runnable blockAction
    ) {
        InteractableTarget blockTarget = null;

        if (blockHit != null && blockAction != null) {
            var state = level.getBlockState(blockHit.getBlockPos());
            var handler = BlockInteractions.find(state);

            if (handler != null)
                blockTarget = WorldInteractables.block(blockHit, handler, level, blockAction);
        }

        var chosen = blockTarget;
        var chosenDistance = blockHit == null || rayStart == null
            ? Double.MAX_VALUE
            : rayStart.distanceTo(blockHit.getLocation());

        var item = findItemUnderCursor(level, player, rayStart, fullRayEnd);

        if (item != null) {
            var itemDistance = rayStart.distanceTo(item.getBoundingBox().getCenter());

            // A flat item is visually in front of the ground block it rests on.
            if (chosen == null || itemDistance <= chosenDistance + 0.75) {
                chosen = WorldInteractables.item(item);
                chosenDistance = itemDistance;
            }
        }

        var npc = findNpcUnderCursor(level, player, rayStart, fullRayEnd);

        if (npc != null) {
            var npcDistance = rayStart.distanceTo(npc.getBoundingBox().getCenter());

            if (chosen == null || npcDistance <= chosenDistance + 0.75) {
                chosen = WorldInteractables.npc(npc);
            }
        }

        return chosen;
    }

    private static NpcEntity findNpcUnderCursor(
        ClientLevel level,
        Player player,
        Vec3 start,
        Vec3 end
    ) {
        if (start == null || end == null || player == null)
            return null;

        NpcEntity nearest = null;
        var nearestDistance = Double.MAX_VALUE;

        for (var npc : level.getEntitiesOfClass(
            NpcEntity.class,
            player.getBoundingBox().inflate(8.0),
            NpcEntity::isAlive
        )) {
            var hit = npc.getBoundingBox().inflate(0.15).clip(start, end);

            if (hit.isEmpty())
                continue;

            var distance = start.distanceToSqr(hit.get());

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = npc;
            }
        }

        return nearest;
    }

    private static ItemEntity findItemUnderCursor(
        ClientLevel level,
        Player player,
        Vec3 start,
        Vec3 end
    ) {
        if (start == null || end == null || player == null)
            return null;

        ItemEntity nearest = null;
        var nearestDistance = Double.MAX_VALUE;
        var rayDirection = end.subtract(start);
        var rayLength = rayDirection.length();

        if (rayLength <= 0.0001)
            return null;

        rayDirection = rayDirection.scale(1.0 / rayLength);

        for (var item : level.getEntitiesOfClass(
            ItemEntity.class,
            player.getBoundingBox().inflate(8.0),
            entity -> entity.isAlive() && !entity.getItem().isEmpty()
        )) {
            var center = item.getBoundingBox().getCenter();
            var toCenter = center.subtract(start);
            var alongRay = toCenter.dot(rayDirection);

            if (alongRay < 0.0 || alongRay > rayLength)
                continue;

            var pixelHit = ItemPixelHitTest.test(item, start, end);

            if (Boolean.FALSE.equals(pixelHit))
                continue;

            if (pixelHit == null) {
                var perpendicularSq = toCenter.lengthSqr() - alongRay * alongRay;
                var hit = item.getBoundingBox().inflate(0.12).clip(start, end);

                if (perpendicularSq > 0.42 * 0.42 && hit.isEmpty())
                    continue;
            }

            if (alongRay < nearestDistance) {
                nearestDistance = alongRay;
                nearest = item;
            }
        }

        return nearest;
    }
}
