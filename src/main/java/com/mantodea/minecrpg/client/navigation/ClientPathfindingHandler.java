package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.client.ClientRuntime;
import com.mantodea.minecrpg.navigation.NavigationVoxel;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.query.NavPoint;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.world.ReplacingCollisionSource;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class ClientPathfindingHandler {
    private static final double PATH_OFFSET = 0.025;

    private final ClientRuntime runtime;

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        var thread = new Thread(runnable, "MineCrpg-Nav");

        thread.setDaemon(true);

        return thread;
    });

    private Future<Optional<Path3D>> pending;

    private ArrayList<Vec3> pathPoints = new ArrayList<>();

    private Path3D path;

    private long pathRevision;

    private int pathTrimOffset;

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

        var querySource = new ReplacingCollisionSource(snapshot, navData.dynamicBlockBoxes(), currentDynamicBlockBoxes(level, navData));

        var objects = VanillaLadderObjects.build(querySource, profile, navData.ladderPositions());

        var options = NavQueryOptions.DEFAULT;

        var flying = player.getAbilities().flying || player.isSpectator();

        var goal = flying
            ? new NavPoint(hit.x * 16.0, (hit.y + 0.01) * 16.0, hit.z * 16.0)
            : new NavPoint(hit.x * 16.0, hit.y * 16.0, hit.z * 16.0);

        pending = executor.submit(() -> {
            Optional<Path3D> result = flying
                ? NavQuery.findFlightPath(querySource, profile, objects, start, goal, options)
                : NavQuery.findWalkPath(querySource, profile, objects, start, goal, options);

            var clickMs = (System.nanoTime() - clickStart) / 1_000_000.0;

            if (flying) {
                MineCrpg.LOGGER.info("Nav timing [flight]: click={}ms points={}", clickMs, result.map(path -> path.points().size()).orElse(0));
            } else {
                var timings = NavQuery.lastWalkTimings();

                var deriveTimings = NavMeshDeriver.lastTimings();

                var derived = timings.deriveMs() > 0.0;

                MineCrpg.LOGGER.info(
                    "Nav timing [walk]: click={}ms total={}ms overlay={}ms derive={}ms search={}ms smooth={}ms | patches={}ms downstream={}ms | points={}",
                    clickMs, timings.totalMs(), timings.overlayMs(), timings.deriveMs(), timings.searchMs(), timings.smoothMs(),
                    derived ? deriveTimings.patchesMs() : 0.0,
                    derived ? deriveTimings.downstreamMs() : 0.0,
                    result.map(path -> path.points().size()).orElse(0)
                );
            }

            return result;
        });
    }

    private HashMap<BlockPos, ArrayList<VoxelBox>> currentDynamicBlockBoxes(ClientLevel level, ClientNavData navData) {
        var result = new HashMap<BlockPos, ArrayList<VoxelBox>>();

        for (var pos : navData.dynamicBlockBoxes().keySet()) {
            var state = level.getBlockState(pos);

            var shape = state.getCollisionShape(level, pos);

            var boxes = new ArrayList<VoxelBox>();

            for (var aabb : shape.toAabbs()) {
                var minX = NavigationVoxel.floorToVoxel(pos.getX() + aabb.minX);

                var minY = NavigationVoxel.floorToVoxel(pos.getY() + aabb.minY);

                var minZ = NavigationVoxel.floorToVoxel(pos.getZ() + aabb.minZ);

                var maxX = NavigationVoxel.ceilToVoxel(pos.getX() + aabb.maxX);

                var maxY = NavigationVoxel.ceilToVoxel(pos.getY() + aabb.maxY);

                var maxZ = NavigationVoxel.ceilToVoxel(pos.getZ() + aabb.maxZ);

                if (minX >= maxX || minY >= maxY || minZ >= maxZ)
                    continue;

                boxes.add(new VoxelBox(minX, minY, minZ, maxX, maxY, maxZ, false));
            }

            result.put(pos, boxes);
        }

        return result;
    }

    private AgentProfile buildProfile(Player player) {
        var halfWidth = player.getBbWidth() / 2.0;

        var height = player.getBbHeight();

        var stepHeight = Math.max(player.maxUpStep(), 1.0);

        var jumpStrength = player.getAttributeValue(Attributes.JUMP_STRENGTH);

        var jumpBoost = player.getEffect(MobEffects.JUMP);

        if (jumpBoost != null)
            jumpStrength += (jumpBoost.getAmplifier() + 1) * 0.1;

        var gravity = player.getAttributeValue(Attributes.GRAVITY);

        var jumpHeight = calculateJumpHeight(jumpStrength, gravity);

        var safeFall = player.getAttributeValue(Attributes.SAFE_FALL_DISTANCE);

        var maxFallHeight = safeFall + Math.max(0.0, player.getHealth() - 1.0);

        var moveSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

        var canFly = player.getAbilities().mayfly || player.isSpectator();

        return new AgentProfile(halfWidth, height, stepHeight, jumpHeight, maxFallHeight, moveSpeed, canFly, false, true);
    }

    private double calculateJumpHeight(double strength, double gravity) {
        var velocity = strength;

        var height = 0.0;

        for (var i = 0; i < 64 && velocity > 0.0; i++) {
            height += velocity;

            velocity = (velocity - gravity) * 0.98;
        }

        return height;
    }

    public ArrayList<Vec3> getPathPoints() {
        pollCompleted();

        var result = new ArrayList<Vec3>();

        if (pathPoints.isEmpty())
            return result;

        var player = Minecraft.getInstance().player;

        if (player != null) {
            var current = new Vec3(player.getX(), player.getY() + PATH_OFFSET, player.getZ());

            if (current.distanceToSqr(pathPoints.get(0)) > 1.0E-6)
                result.add(current);
        }

        result.addAll(pathPoints);

        return result;
    }

    public Optional<Path3D> getPath() {
        pollCompleted();

        return Optional.ofNullable(path);
    }

    private void pollCompleted() {
        var future = pending;

        if (future == null || !future.isDone())
            return;

        pending = null;

        try {
            var result = future.get();

            if (result.isEmpty())
                return;

            path = result.get();

            pathRevision++;

            pathTrimOffset = 0;

            pathPoints.clear();

            for (var point : path.points())
                pathPoints.add(new Vec3(point.x() / 16.0, point.y() / 16.0 + PATH_OFFSET, point.z() / 16.0));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
            MineCrpg.LOGGER.warn("Nav query failed", exception);
        } catch (CancellationException ignored) {
        }
    }

    public void clear() {
        if (pending != null) {
            pending.cancel(true);

            pending = null;
        }

        pathPoints.clear();

        pathTrimOffset = 0;

        path = null;

        pathRevision++;
    }

    public void trimPathTo(int absoluteIndex) {
        var remove = absoluteIndex - pathTrimOffset;

        if (remove <= 0)
            return;

        if (remove >= pathPoints.size()) {
            pathPoints.clear();

            pathTrimOffset = absoluteIndex;

            return;
        }

        pathPoints = new ArrayList<>(pathPoints.subList(remove, pathPoints.size()));

        pathTrimOffset = absoluteIndex;
    }

    public long getPathRevision() {
        return pathRevision;
    }
}
