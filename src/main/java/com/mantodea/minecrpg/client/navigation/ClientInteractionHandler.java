package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.interaction.block.BlockInteractions;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientInteractionHandler {
    private static final double INTERACTION_RANGE = 4.5;

    private final ClientPathfindingHandler pathfinding;

    private ClientLevel pendingLevel;

    private BlockHitResult pendingTarget;

    public ClientInteractionHandler(ClientPathfindingHandler pathfinding) {
        this.pathfinding = pathfinding;

        NeoForge.EVENT_BUS.register(this);
    }

    public boolean tryInteract(ClientLevel level, BlockHitResult target) {
        if (target == null || level == null)
            return false;

        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        var gameMode = minecraft.gameMode;

        if (player == null || gameMode == null)
            return false;

        var pos = target.getBlockPos();

        var state = level.getBlockState(pos);

        if (BlockInteractions.find(state) == null)
            return false;

        if (!isWithinInteractionRange(player, pos)) {
            pendingLevel = level;

            pendingTarget = target;

            var projected = BlockTargetProjector.projectToGround(level, target, player);

            if (projected == null)
                pathfinding.clear();
            else
                pathfinding.onTargetClicked(level, projected);

            return true;
        }

        pendingLevel = null;

        pendingTarget = null;

        return performInteraction(minecraft, level, player, target);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        if (pendingTarget == null)
            return;

        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        var level = minecraft.level;

        if (player == null || level == null || level != pendingLevel || !player.isAlive()) {
            pendingLevel = null;

            pendingTarget = null;

            return;
        }

        var target = pendingTarget;

        var state = level.getBlockState(target.getBlockPos());

        if (BlockInteractions.find(state) == null) {
            pendingLevel = null;

            pendingTarget = null;

            return;
        }

        if (!isWithinInteractionRange(player, target.getBlockPos()))
            return;

        pendingLevel = null;

        pendingTarget = null;

        performInteraction(minecraft, level, player, target);
    }

    private boolean performInteraction(Minecraft minecraft, ClientLevel level, LocalPlayer player, BlockHitResult target) {
        var gameMode = minecraft.gameMode;

        if (gameMode == null)
            return false;

        var pos = target.getBlockPos();

        var state = level.getBlockState(pos);

        var handler = BlockInteractions.find(state);

        var result = gameMode.useItemOn(player, InteractionHand.MAIN_HAND, target);

        if (!result.consumesAction())
            return false;

        if (handler != null) {
            for (var connected : handler.connectedTargets(level, pos, state)) {
                var connectedHit = new BlockHitResult(Vec3.atCenterOf(connected), Direction.UP, connected, false);

                gameMode.useItemOn(player, InteractionHand.MAIN_HAND, connectedHit);
            }
        }

        return true;
    }

    public void cancelPending() {
        pendingLevel = null;

        pendingTarget = null;
    }

    public void clear() {
        cancelPending();
    }

    public boolean isWithinInteractionRange(Player player, BlockPos pos) {
        return player.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) <= INTERACTION_RANGE;
    }
}
