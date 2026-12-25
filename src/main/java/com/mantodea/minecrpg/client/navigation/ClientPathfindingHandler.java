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
import com.mantodea.minecrpg.navigation.derive.NavMeshBuilder;
import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;
import com.mantodea.minecrpg.navigation.object.NavObject;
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

    private int cachedHalfWidth = -1;

    private int cachedHeight = -1;

    private long cachedOverlaySignature = Long.MIN_VALUE;

    private int cachedDynamicSignature = Integer.MIN_VALUE;

    private int lastDynamicSignature = Integer.MIN_VALUE;

    private long navigationRevision;

    private NavMesh cachedMesh;

    public ClientPathfindingHandler(ClientPathState pathState, Supplier<ClientNavData> navData) {
        this.pathState = pathState;
        this.navData = navData;
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
        pollCompleted();
        refreshDynamicNavigation();
    }

    private void refreshDynamicNavigation() {
        var minecraft = Minecraft.getInstance();
        var level = minecraft.level;
        var data = navData.get();

        if (level == null || data == null)
            return;

        var signature = ClientNavWorldAdapter.dynamicBlockSignature(level, data);

        if (lastDynamicSignature == Integer.MIN_VALUE) {
            lastDynamicSignature = signature;
            return;
        }

        if (lastDynamicSignature == signature)
            return;

        lastDynamicSignature = signature;
        navigationRevision++;

        if (pendingPreview)
            cancelPending();

        pathState.clearPreview();
    }

    public long navigationRevision() {
        return navigationRevision;
    }

    public boolean isFollowingPath() {
        return pathState.getPath().isPresent();
    }

    public void prewarm(ClientLevel level) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        var data = navData.get();

        if (level == null || player == null || data == null || minecraft.level != level)
            return;

        var profile = ClientPlayerNavProfile.build(player);
        var querySource = ClientNavWorldAdapter.createQuerySource(level, data);
        var objects = ClientNavWorldAdapter.createSpecialPathObjects(querySource, profile, data);
        var dynamicSignature = querySource.currentBoxesSignature();

        var submittedAt = System.nanoTime();

        executor.submit(() -> {
            var startedAt = System.nanoTime();

            meshFor(data, querySource, profile, objects, dynamicSignature);

            MineCrpg.LOGGER.info(
                "[NavPerf] prewarm queue={}ms mesh={}ms",
                (startedAt - submittedAt) / 1_000_000.0,
                (System.nanoTime() - startedAt) / 1_000_000.0
            );
        });
    }

    public void onTargetClicked(ClientLevel level, BlockHitResult target) {
        if (!com.mantodea.minecrpg.ModState.isEnabled())
            return;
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

        
        
        if (pending != null && pending.isDone())
            pollCompleted();

        
        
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

        var prepStartedAt = System.nanoTime();

        var data = navData.get();

        if (data == null)
            return;

        var profile = ClientPlayerNavProfile.build(player);
        var start = new NavPoint(player.getX() * 16.0, player.getY() * 16.0, player.getZ() * 16.0);
        var hit = target.getLocation();
        var querySource = ClientNavWorldAdapter.createQuerySource(level, data);
        var objects = ClientNavWorldAdapter.createSpecialPathObjects(querySource, profile, data);
        var dynamicSignature = querySource.currentBoxesSignature();
        var options = NavQueryOptions.DEFAULT;
        var flying = player.getAbilities().flying || player.isSpectator();
        var goal = flying
            ? new NavPoint(hit.x * 16.0, (hit.y + 0.01) * 16.0, hit.z * 16.0)
            : new NavPoint(hit.x * 16.0, hit.y * 16.0, hit.z * 16.0);

        pendingPreview = preview;

        var submittedAt = System.nanoTime();

        var prepMs = (submittedAt - prepStartedAt) / 1_000_000.0;

        pending = executor.submit(() -> {
            var taskStartedAt = System.nanoTime();

            var meshStartedAt = System.nanoTime();

            var mesh = flying ? null : meshFor(data, querySource, profile, objects, dynamicSignature);

            var meshMs = (System.nanoTime() - meshStartedAt) / 1_000_000.0;

            var queryStartedAt = System.nanoTime();

            Optional<Path3D> result = flying
                ? NavQuery.findFlightPath(querySource, profile, objects, start, goal, options)
                : NavQuery.findWalkPath(querySource, profile, objects, start, goal, options, mesh);

            var queryMs = (System.nanoTime() - queryStartedAt) / 1_000_000.0;

            var finishedAt = System.nanoTime();

            MineCrpg.LOGGER.info(
                "[NavPerf] client preview={} prep={}ms queue={}ms mesh={}ms query={}ms task={}ms points={}",
                preview,
                prepMs,
                (taskStartedAt - submittedAt) / 1_000_000.0,
                meshMs,
                queryMs,
                (finishedAt - taskStartedAt) / 1_000_000.0,
                result.map(path -> path.points().size()).orElse(0)
            );

            return result;
        });
    }

    private static long overlaySignature(ArrayList<VoxelBox> boxes) {
        long signature = 1L;

        for (var box : boxes)
            signature = 31L * signature + box.hashCode();

        return signature;
    }

    private NavMesh meshFor(
        ClientNavData data,
        CollisionSource source,
        AgentProfile profile,
        ArrayList<NavObject> objects,
        int dynamicSignature
    ) {
        var halfWidth = profile.halfWidthVoxels();

        var height = profile.heightVoxels();

        var extraBoxes = new ArrayList<VoxelBox>();

        for (var object : objects)
            extraBoxes.addAll(object.boxes(profile));

        var boxesSignature = overlaySignature(extraBoxes);

        if (cachedMesh != null && cachedNavData == data
            && cachedHalfWidth == halfWidth && cachedHeight == height
            && cachedOverlaySignature == boxesSignature
            && cachedDynamicSignature == dynamicSignature) {
            MineCrpg.LOGGER.info("[NavPerf] mesh cache=hit");

            return cachedMesh;
        }

        var startedAt = System.nanoTime();

        var dataChanged = cachedNavData != data;

        var dimensionsChanged = cachedHalfWidth != halfWidth || cachedHeight != height;

        var overlayChanged = cachedOverlaySignature != boxesSignature;

        var dynamicChanged = cachedDynamicSignature != dynamicSignature;

        cachedMesh = NavMeshBuilder.derive(
            new OverlayCollision(source, extraBoxes),
            halfWidth,
            height
        );
        cachedNavData = data;
        cachedHalfWidth = halfWidth;
        cachedHeight = height;
        cachedOverlaySignature = boxesSignature;
        cachedDynamicSignature = dynamicSignature;

        MineCrpg.LOGGER.info(
            "[NavPerf] mesh cache=miss rebuild={}ms dataChanged={} dimensionsChanged={} overlayChanged={} dynamicChanged={} halfWidth={} height={}",
            (System.nanoTime() - startedAt) / 1_000_000.0,
            dataChanged,
            dimensionsChanged,
            overlayChanged,
            dynamicChanged,
            halfWidth,
            height
        );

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

