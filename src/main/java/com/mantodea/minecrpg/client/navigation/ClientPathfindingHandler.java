package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.Optional;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.ClientRuntime;
import com.mantodea.minecrpg.navigation.NavigationVoxel;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.object.BoxObject;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;
import com.mantodea.minecrpg.navigation.query.NavPoint;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClientPathfindingHandler {
    private static final double PATH_OFFSET = 0.025;

    private final ClientRuntime runtime;

    private ArrayList<Vec3> pathPoints = new ArrayList<>();

    private Path3D path;

    public ClientPathfindingHandler(ClientRuntime runtime) {
        this.runtime = runtime;
    }

    public void onTargetClicked(ClientLevel level, BlockHitResult target) {
        clear();

        if (target == null)
            return;

        var minecraft = Minecraft.getInstance();

        var player = minecraft.player;

        if (player == null || minecraft.level != level)
            return;

        var clickStart = System.nanoTime();

        var navData = runtime.getNavData();

        if (navData == null)
            return;

        var snapshot = navData.snapshot();

        var profile = buildProfile(player);

        var start = new NavPoint(player.getX() * 16.0, player.getY() * 16.0, player.getZ() * 16.0);

        var hit = target.getLocation();

        var objects = dynamicObjects(level, navData);

        var options = NavQueryOptions.DEFAULT;

        Optional<Path3D> result;

        var flying = player.getAbilities().flying || player.isSpectator();

        if (flying) {
            var goal = new NavPoint(hit.x * 16.0, (hit.y + 0.01) * 16.0, hit.z * 16.0);

            result = NavQuery.findFlightPath(snapshot, profile, objects, start, goal, options);
        } else {
            var goal = new NavPoint(hit.x * 16.0, hit.y * 16.0, hit.z * 16.0);

            result = NavQuery.findWalkPath(snapshot, profile, objects, start, goal, options);
        }

        var clickMs = (System.nanoTime() - clickStart) / 1_000_000.0;

        if (flying) {
            MineCrpg.LOGGER.info("Nav timing [flight]: click={}ms points={}", clickMs, result.map(path -> path.points().size()).orElse(0));
        } else {
            var timings = NavQuery.lastWalkTimings();

            var deriveTimings = NavMeshDeriver.lastTimings();

            MineCrpg.LOGGER.info(
                "Nav timing [walk]: click={}ms total={}ms overlay={}ms derive={}ms search={}ms smooth={}ms | patches={}ms downstream={}ms | points={}",
                clickMs, timings.totalMs(), timings.overlayMs(), timings.deriveMs(), timings.searchMs(), timings.smoothMs(),
                deriveTimings.patchesMs(), deriveTimings.downstreamMs(), result.map(path -> path.points().size()).orElse(0)
            );
        }

        if (result.isEmpty())
            return;

        path = result.get();

        for (var point : path.points())
            pathPoints.add(new Vec3(point.x() / 16.0, point.y() / 16.0 + PATH_OFFSET, point.z() / 16.0));
    }

    private ArrayList<InteractiveNavObject> dynamicObjects(ClientLevel level, ClientNavData navData) {
        var result = new ArrayList<InteractiveNavObject>();

        var id = 0;

        for (var pos : navData.dynamicBlockPositions()) {
            var state = level.getBlockState(pos);

            var shape = state.getCollisionShape(level, pos);

            for (var aabb : shape.toAabbs()) {
                var minX = NavigationVoxel.floorToVoxel(pos.getX() + aabb.minX);

                var minY = NavigationVoxel.floorToVoxel(pos.getY() + aabb.minY);

                var minZ = NavigationVoxel.floorToVoxel(pos.getZ() + aabb.minZ);

                var maxX = NavigationVoxel.ceilToVoxel(pos.getX() + aabb.maxX);

                var maxY = NavigationVoxel.ceilToVoxel(pos.getY() + aabb.maxY);

                var maxZ = NavigationVoxel.ceilToVoxel(pos.getZ() + aabb.maxZ);

                if (minX >= maxX || minY >= maxY || minZ >= maxZ)
                    continue;

                result.add(new BoxObject(id++, new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ, false)));
            }
        }

        return result;
    }

    private AgentProfile buildProfile(Player player) {
        var halfWidth = player.getBbWidth() / 2.0;

        var height = player.getBbHeight();

        var stepHeight = player.maxUpStep();

        var jumpStrength = player.getAttributeValue(Attributes.JUMP_STRENGTH);

        var gravity = player.getAttributeValue(Attributes.GRAVITY);

        var jumpHeight = gravity > 0.0 ? jumpStrength * jumpStrength / (2.0 * gravity) : 0.0;

        var safeFall = player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);

        var maxFallHeight = safeFall + Math.max(0.0, player.getHealth() - 1.0);

        var moveSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

        var canFly = player.getAbilities().mayfly || player.isSpectator();

        return new AgentProfile(halfWidth, height, stepHeight, jumpHeight, maxFallHeight, moveSpeed, canFly, false, true);
    }

    public ArrayList<Vec3> getPathPoints() {
        return new ArrayList<>(pathPoints);
    }

    public Optional<Path3D> getPath() {
        return Optional.ofNullable(path);
    }

    public void clear() {
        pathPoints.clear();

        path = null;
    }
}
