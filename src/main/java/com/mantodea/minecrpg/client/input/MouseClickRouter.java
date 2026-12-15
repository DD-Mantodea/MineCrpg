package com.mantodea.minecrpg.client.input;

import com.mantodea.minecrpg.client.navigation.BlockTargetProjector;
import com.mantodea.minecrpg.client.navigation.ClientInteractionHandler;
import com.mantodea.minecrpg.client.navigation.ClientPathfindingHandler;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.BlockHitResult;

public final class MouseClickRouter {
    private final ClientInteractionHandler interactionHandler;

    private final ClientPathfindingHandler pathfindingHandler;

    public MouseClickRouter(ClientInteractionHandler interactionHandler, ClientPathfindingHandler pathfindingHandler) {
        this.interactionHandler = interactionHandler;

        this.pathfindingHandler = pathfindingHandler;
    }

    public void route(ClientLevel level, BlockHitResult target, LocalPlayer player) {
        if (interactionHandler.tryInteract(level, target))
            return;

        interactionHandler.cancelPending();

        var projected = target == null ? null : BlockTargetProjector.projectToGround(level, target, player);

        pathfindingHandler.onTargetClicked(level, projected);
    }
}
