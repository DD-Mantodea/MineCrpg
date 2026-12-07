package com.mantodea.minecrpg.client.navigation;

import com.mantodea.minecrpg.movement.GroundDetector;
import com.mantodea.minecrpg.movement.navigation.AStarPathfinder;
import com.mantodea.minecrpg.movement.navigation.NavigationSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public final class ClientNavigationController {
    private final PathPreviewState pathPreviewState;

    private final AStarPathfinder pathfinder;

    public ClientNavigationController(PathPreviewState pathPreviewState) {
        if (pathPreviewState == null)
            throw new IllegalArgumentException("Path preview state cannot be null");

        this.pathPreviewState = pathPreviewState;
        this.pathfinder = new AStarPathfinder(new GroundDetector());
    }

    public void handleMoveClick(ClientLevel level, Player player, BlockHitResult target) {
        if (level == null || player == null || target == null) {
            pathPreviewState.clear();

            return;
        }

        if (target.getDirection() != Direction.UP) {
            pathPreviewState.clear();

            return;
        }

        var start = player.position();
        var destination = target.getLocation();

        var halfWidth = player.getBbWidth() * 0.5;

        var settings = new NavigationSettings(halfWidth, halfWidth, player.getBbHeight(), 1.0, 3.0, 0.7, 1.25, 1.0, 4096);

        var path = pathfinder.findPath(level, start, destination, settings);

        pathPreviewState.setPath(level, path);
    }
}
