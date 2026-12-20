package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.session.ClientSessionState;
import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import net.minecraft.world.phys.Vec3;

public final class ClientMovementHandler {
    private final ClientPathState pathState;

    private final ClientSessionState session;

    private final ClientMovementInputDriver inputDriver;

    private final ClientWalkPathFollower walkFollower;

    private final ClientFlightPathFollower flightFollower;

    private Path3D activePath;

    private long consumedRevision = -1;

    private Vec3 lastChargedPosition;

    public ClientMovementHandler(ClientPathState pathState, ClientSessionState session) {
        this.pathState = pathState;

        this.session = session;

        inputDriver = new ClientMovementInputDriver();

        var climbController = new ClientClimbController(inputDriver);

        walkFollower = new ClientWalkPathFollower(pathState, inputDriver, climbController);

        flightFollower = new ClientFlightPathFollower(pathState, inputDriver);

        NeoForge.EVENT_BUS.register(this);
    }

    public void clear() {
        var player = Minecraft.getInstance().player;

        if (player != null)
            endMovement(player);

        activePath = null;

        consumedRevision = -1;
        lastChargedPosition = null;

        walkFollower.reset();

        flightFollower.reset();
    }

    private void endMovement(LocalPlayer player) {
        inputDriver.endWalk(player);

        walkFollower.reset();

        flightFollower.reset();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onMovementInput(MovementInputUpdateEvent event) {
        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        if (player == null || event.getEntity() != player)
            return;

        if (!session.isActive())
            return;

        if (TurnMovementRules.isTurnModeActive() && !TurnMovementRules.isLocalPlayerTurn()) {
            endMovement(player);
            activePath = null;
            lastChargedPosition = null;
            pathState.clearPath();
            return;
        }

        var optional = pathState.getPath();

        if (optional.isEmpty()) {
            if (activePath != null)
                endMovement(player);

            activePath = null;
            lastChargedPosition = null;
            pathState.clearPath();

            return;
        }

        var path = optional.get();

        var revision = pathState.getRevision();

        if (revision != consumedRevision) {
            if (activePath != null)
                endMovement(player);

            activePath = path;

            consumedRevision = revision;
            lastChargedPosition = player.position();

            walkFollower.start(path);

            flightFollower.start(path);

            MineCrpg.LOGGER.debug("Nav move start: revision={} points={} flying={} climbs={}", revision, path.points().size(), path.flying(), walkFollower.climbCount());
        }

        if (activePath == null)
            return;

        chargeMovementProgress(player);

        if (player.isDeadOrDying() || !player.isAlive()) {
            endMovement(player);

            activePath = null;

            return;
        }

        if (activePath.flying()) {
            if (inputDriver.isStepHeightActive())
                inputDriver.endWalk(player);

            if (flightFollower.follow(player, event.getInput(), activePath)) {
                endMovement(player);

                activePath = null;
                lastChargedPosition = null;
                pathState.clearPath();
            }

            return;
        }

        inputDriver.beginWalk(player);

        if (walkFollower.follow(player, event.getInput(), activePath)) {
            endMovement(player);

            activePath = null;
            lastChargedPosition = null;
            pathState.clearPath();
        }
    }

    private void chargeMovementProgress(LocalPlayer player) {
        if (!TurnMovementRules.isTurnModeActive() || pathState.isServerIssued()) {
            lastChargedPosition = player.position();
            return;
        }

        if (lastChargedPosition == null) {
            lastChargedPosition = player.position();
            return;
        }

        var current = player.position();

        var dx = current.x - lastChargedPosition.x;
        var dy = current.y - lastChargedPosition.y;
        var dz = current.z - lastChargedPosition.z;
        var distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

        lastChargedPosition = current;

        if (distance > 1.0E-4)
            ActionNetwork.requestSpendMovement(distance);
    }
}
