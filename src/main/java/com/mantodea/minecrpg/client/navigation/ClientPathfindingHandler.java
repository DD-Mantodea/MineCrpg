package com.mantodea.minecrpg.client.navigation;

import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import com.mantodea.minecrpg.MineCrpg;
import java.util.ArrayList;

import com.mantodea.minecrpg.navigation.NavMesh;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.derive.NavMeshDeriver;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.object.InteractiveNavObject;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.world.CollisionSource;
import com.mantodea.minecrpg.navigation.world.OverlayCollision;
import com.mantodea.minecrpg.navigation.world.VoxelBox;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientPathfindingHandler {
    private final ClientPathState pathState;

    private final Supplier<ClientNavData> navData;

    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        var thread = new Thread(runnable, "MineCrpg-Nav");
        thread.setDaemon(true);
        return thread;
    });

    private Future<Optional<Path3D>> pending;

    private boolean pendingPreview;

    private ClientLevel queuedPreviewLevel;

    private Vec3 queuedPreviewTarget;

    private ClientNavData cachedNavData;

    private AgentProfile cachedProfile;

    private int cachedObjectCount = -1;

    private NavMesh cachedMesh;

    public ClientPathfindingHandler(ClientPathState pathState, Supplier<ClientNavData> navData) {
        this.pathState = pathState;
        this.navData = navData;
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        pollCompleted();
    }

    public boolean isFollowingPath() {
        return pathState.getPath().isPresent();
    }

    public void onTargetClicked(ClientLevel level, BlockHitResult target) {
        clear();
        beginQuery(level, target, false);
    }

    public void walkTo(ClientLevel level, Vec3 target) {
        if (level == null || target == null)
            return;

        onTargetClicked(level, new BlockHitResult(target, Direction.UP, BlockPos.containing(target), false));
    }

    public void previewTo(ClientLevel level, Vec3 target) {
        if (level == null || target == null)
            return;

        queuedPreviewLevel = level;
        queuedPreviewTarget = target;

        // A completed query must not wait for the 20 Hz client tick poll;
        // render-frame polling keeps fast mouse movement responsive.
        if (pending != null && pending.isDone())
            pollCompleted();

        // Do not cancel the active preview query. Waiting for it and then
        // running the latest target keeps the line stable instead of flickering.
        if (pending != null)
            return;

        startQueuedPreview();
    }

    private void startQueuedPreview() {
        var target = queuedPreviewTarget;
        var level = queuedPreviewLevel;

        queuedPreviewTarget = null;
        queuedPreviewLevel = null;

        if (target == null || level == null)
            return;

        beginQuery(level, new BlockHitResult(target, Direction.UP, BlockPos.containing(target), false), true);
    }

    private void beginQuery(ClientLevel level, BlockHitResult target, boolean preview) {
        if (target == null)
            return;

        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;

        if (player == null || minecraft.level != level)
            return;

        var clickStart = System.nanoTime();
        var data = navData.get();

        if (data == null)
            return;

        var profile = ClientPlayerNavProfile.build(player);
        var start = new NavPoint(player.getX() * 16.0, player.getY() * 16.0, player.getZ() * 16.0);
        var hit = target.getLocation();
        if (!preview) {
            MineCrpg.LOGGER.info(
                "Nav click request start={} goal={} world=({},{},{})..({},{},{})",
                start, hit,
                data.snapshot().getMinBlockX(), data.snapshot().getMinBlockY(), data.snapshot().getMinBlockZ(),
                data.snapshot().getMaxBlockX(), data.snapshot().getMaxBlockY(), data.snapshot().getMaxBlockZ()
            );
        }
        var querySource = ClientNavWorldAdapter.createQuerySource(level, data);
        var objects = ClientNavWorldAdapter.createSpecialPathObjects(querySource, profile, data);
        var options = NavQueryOptions.DEFAULT;
        var flying = player.getAbilities().flying || player.isSpectator();
        var goal = flying
            ? new NavPoint(hit.x * 16.0, (hit.y + 0.01) * 16.0, hit.z * 16.0)
            : new NavPoint(hit.x * 16.0, hit.y * 16.0, hit.z * 16.0);

        pendingPreview = preview;
        pending = executor.submit(() -> {
            Optional<Path3D> result = flying
                ? NavQuery.findFlightPath(querySource, profile, objects, start, goal, options)
                : NavQuery.findWalkPath(querySource, profile, objects, start, goal, options,
                    meshFor(data, querySource, profile, objects));

            var clickMs = (System.nanoTime() - clickStart) / 1_000_000.0;

            if (!preview) {
                if (flying) {
                    MineCrpg.LOGGER.info("Nav timing [flight]: click={}ms points={}", clickMs, result.map(path -> path.points().size()).orElse(0));
                } else {
                    MineCrpg.LOGGER.info(
                        "Nav timing [walk]: click={}ms points={}",
                        clickMs, result.map(path -> path.points().size()).orElse(0)
                    );
                }
            }

            return result;
        });
    }

    private NavMesh meshFor(
        ClientNavData data,
        CollisionSource source,
        AgentProfile profile,
        ArrayList<InteractiveNavObject> objects
    ) {
        if (cachedMesh != null && cachedNavData == data
            && cachedProfile != null && cachedProfile.equals(profile)
            && cachedObjectCount == objects.size()) {
            return cachedMesh;
        }

        var extraBoxes = new ArrayList<VoxelBox>();

        for (var object : objects)
            extraBoxes.addAll(object.boxes(profile));

        cachedMesh = NavMeshDeriver.derive(
            new OverlayCollision(source, extraBoxes),
            profile.halfWidthVoxels(),
            profile.heightVoxels()
        );
        cachedNavData = data;
        cachedProfile = profile;
        cachedObjectCount = objects.size();

        return cachedMesh;
    }

    public void pollCompleted() {
        var future = pending;

        if (future == null || !future.isDone())
            return;

        var preview = pendingPreview;
        pending = null;
        pendingPreview = false;

        try {
            var result = future.get();

            if (result.isPresent()) {
                if (preview)
                    pathState.applyPreview(result.get());
                else if (TurnMovementRules.exceedsMovementLimit(result.get())) {
                    MineCrpg.LOGGER.info(
                        "[MineCrpg-TurnMove] trimmed path cost={} remaining={} length={}",
                        PathCost.movementCost(result.get()),
                        TurnMovementRules.remainingMovement(),
                        PathCost.length(result.get())
                    );
                    var trimmed = PathCost.trimToBudget(result.get(), TurnMovementRules.remainingMovement());
                    if (trimmed != null)
                        pathState.apply(trimmed);
                } else
                    pathState.apply(result.get());
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
            MineCrpg.LOGGER.warn("Nav query failed", exception);
        } catch (CancellationException ignored) {
        }

        if (queuedPreviewTarget != null && pending == null)
            startQueuedPreview();
    }

    public void applyServerPath(Path3D path) {
        cancelPending();
        pathState.clearPreview();
        pathState.applyServerPath(path);
    }

    public void clear() {
        cancelPending();
        pathState.clearPreview();
        pathState.clear();
    }

    public void clearPreview() {
        queuedPreviewTarget = null;
        queuedPreviewLevel = null;

        if (pendingPreview)
            cancelPending();

        pathState.clearPreview();
    }

    private void cancelPending() {
        if (pending != null) {
            pending.cancel(true);
            pending = null;
        }

        pendingPreview = false;
        queuedPreviewTarget = null;
        queuedPreviewLevel = null;
    }
}
