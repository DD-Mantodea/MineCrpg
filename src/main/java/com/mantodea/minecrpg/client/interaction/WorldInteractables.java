package com.mantodea.minecrpg.client.interaction;

import java.util.ArrayList;
import java.util.List;

import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.client.action.ClientActionRouter;
import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;
import com.mantodea.minecrpg.client.ui.inventory.ItemContextMenuScreen;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.inventory.network.ManagedInventoryNetwork;
import com.mantodea.minecrpg.interaction.block.BlockInteractionHandler;
import com.mantodea.minecrpg.interaction.block.BlockInteractions;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public final class WorldInteractables {
    private WorldInteractables() {}

    public static InteractableTarget item(ItemEntity entity) {
        return new InteractableTarget(
            "item:" + entity.getId(),
            entity.getBoundingBox().inflate(0.15),
            () -> ManagedInventoryNetwork.requestPickup(entity.getId()),
            List.of(new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.pickup"),
                Localization.string("minecrpg.hover.menu_pickup"),
                () -> ManagedInventoryNetwork.requestPickup(entity.getId())
            )),
            entity,
            null,
            null
        );
    }

    public static InteractableTarget npc(NpcEntity entity) {
        Runnable defaultInteraction = () -> {};

        var actions = List.of(
            new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.attack"),
                Localization.string("minecrpg.hover.menu_attack"),
                () -> ClientActionRouter.requestAttack(entity)
            ),
            new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.interact"),
                Localization.string("minecrpg.hover.menu_interact"),
                defaultInteraction
            )
        );

        return new InteractableTarget(
            "npc:" + entity.getId(),
            entity.getBoundingBox().inflate(0.1),
            defaultInteraction,
            actions,
            null,
            null,
            entity
        );
    }

    public static InteractableTarget block(
        BlockHitResult target,
        BlockInteractionHandler handler,
        Level level,
        Runnable primaryAction
    ) {
        return new InteractableTarget(
            "block:" + target.getBlockPos().toShortString(),
            blockBounds(level, target.getBlockPos(), handler),
            primaryAction,
            List.of(new ContextMenuElement.Entry(
                Localization.string("minecrpg.menu.interact"),
                Localization.string("minecrpg.hover.menu_interact"),
                primaryAction
            )),
            null,
            target.getBlockPos(),
            null
        );
    }

    public static AABB blockBounds(Level level, BlockPos pos, BlockInteractionHandler handler) {
        AABB bounds = null;

        for (var outlinePos : handler.outlinePositions(level, pos, level.getBlockState(pos))) {
            var shape = level.getBlockState(outlinePos).getShape(level, outlinePos);

            if (shape.isEmpty())
                continue;

            var box = shape.bounds().move(outlinePos.getX(), outlinePos.getY(), outlinePos.getZ());

            if (bounds == null) {
                bounds = box;
            } else {
                bounds = new AABB(
                    Math.min(bounds.minX, box.minX),
                    Math.min(bounds.minY, box.minY),
                    Math.min(bounds.minZ, box.minZ),
                    Math.max(bounds.maxX, box.maxX),
                    Math.max(bounds.maxY, box.maxY),
                    Math.max(bounds.maxZ, box.maxZ)
                );
            }
        }

        return bounds == null
            ? new AABB(pos)
            : bounds;
    }
}
