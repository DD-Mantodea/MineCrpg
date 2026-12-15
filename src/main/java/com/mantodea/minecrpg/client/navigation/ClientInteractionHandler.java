package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.client.ClientRuntime;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientInteractionHandler {
    private static final double INTERACTION_RANGE = 4.5;

    private final ClientRuntime runtime;

    private ClientLevel pendingLevel;

    private BlockHitResult pendingTarget;

    public ClientInteractionHandler(ClientRuntime runtime) {
        this.runtime = runtime;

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

        if (!isInteractable(state))
            return false;

        if (!isWithinInteractionRange(player, pos)) {
            pendingLevel = level;

            pendingTarget = target;

            var projected = BlockTargetProjector.projectToGround(level, target, player);

            if (projected == null)
                runtime.getPathfindingHandler().clear();
            else
                runtime.getPathfindingHandler().onTargetClicked(level, projected);

            return true;
        }

        pendingLevel = null;

        pendingTarget = null;

        return performInteraction(minecraft, level, player, target);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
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

        if (!isInteractable(state)) {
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

        var result = gameMode.useItemOn(player, InteractionHand.MAIN_HAND, target);

        if (!result.consumesAction())
            return false;

        if (state.getBlock() instanceof DoorBlock) {
            var partner = findDoorPartner(level, pos, state);

            if (partner != null) {
                var partnerHit = new BlockHitResult(Vec3.atCenterOf(partner), Direction.UP, partner, false);

                gameMode.useItemOn(player, InteractionHand.MAIN_HAND, partnerHit);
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

    private BlockPos findDoorPartner(ClientLevel level, BlockPos pos, BlockState state) {
        for (var direction : Direction.Plane.HORIZONTAL) {
            var neighbor = pos.relative(direction);

            var other = level.getBlockState(neighbor);

            if (other.getBlock() != state.getBlock())
                continue;

            if (!other.hasProperty(DoorBlock.HALF) || !state.hasProperty(DoorBlock.HALF))
                continue;

            if (other.getValue(DoorBlock.HALF) != state.getValue(DoorBlock.HALF))
                continue;

            if (other.getValue(DoorBlock.FACING) != state.getValue(DoorBlock.FACING))
                continue;

            if (other.getValue(DoorBlock.HINGE) == state.getValue(DoorBlock.HINGE))
                continue;

            return neighbor;
        }

        return null;
    }

    public boolean isInteractable(BlockState state) {
        var block = state.getBlock();

        return block instanceof DoorBlock
            || block instanceof FenceGateBlock
            || block instanceof TrapDoorBlock
            || block instanceof AbstractChestBlock
            || block instanceof ButtonBlock
            || block instanceof LeverBlock;
    }

    public boolean isWithinInteractionRange(Player player, BlockPos pos) {
        return player.getEyePosition().distanceTo(Vec3.atCenterOf(pos)) <= INTERACTION_RANGE;
    }

    public ArrayList<BlockPos> getOutlinePositions(ClientLevel level, BlockPos pos) {
        var result = new ArrayList<BlockPos>();

        var state = level.getBlockState(pos);

        if (!(state.getBlock() instanceof DoorBlock)) {
            result.add(pos);

            return result;
        }

        var lower = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();

        var lowerState = level.getBlockState(lower);

        if (!(lowerState.getBlock() instanceof DoorBlock))
            return result;

        result.add(lower);

        result.add(lower.above());

        var partner = findDoorPartner(level, lower, lowerState);

        if (partner != null) {
            result.add(partner);

            result.add(partner.above());
        }

        return result;
    }
}
