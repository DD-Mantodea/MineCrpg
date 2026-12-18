package com.mantodea.minecrpg.client.interaction;

import java.util.List;

import com.mantodea.minecrpg.client.ui.component.ContextMenuElement;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

public record InteractableTarget(
    String id,
    AABB bounds,
    Runnable primaryAction,
    List<ContextMenuElement.Entry> menuActions,
    ItemEntity item,
    BlockPos blockPos,
    NpcEntity npc
) {}
