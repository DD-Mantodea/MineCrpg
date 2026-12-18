package com.mantodea.minecrpg.client.navigation;

import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.NavQuery;
import com.mantodea.minecrpg.navigation.query.NavQueryOptions;
import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.BlockHitResult;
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

    public ClientPathfindingHandler(ClientPathState pathState, Supplier<ClientNavData> navData) {
        this.pathState = pathState;

        this.navData = navData;

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        pollCompleted();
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

        var data = navData.get();

        if (data == null)
            return;

        var profile = ClientPlayerNavProfile.build(player);

        var start = new NavPoint(player.getX() * 16.0, player.getY() * 16.0, player.getZ() * 16.0);

        var hit = target.getLocation();

        var querySource = ClientNavWorldAdapter.createQuerySource(level, data);

        var objects = ClientNavWorldAdapter.createSpecialPathObjects(querySource, profile, data);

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
                MineCrpg.LOGGER.info(
                    "Nav timing [walk]: click={}ms points={}",
                    clickMs, result.map(path -> path.points().size()).orElse(0)
                );
            }

            return result;
        });
    }

    public void pollCompleted() {
        var future = pending;

        if (future == null || !future.isDone())
            return;

        pending = null;

        try {
            var result = future.get();

            if (result.isEmpty())
                return;

            pathState.apply(result.get());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException exception) {
            MineCrpg.LOGGER.warn("Nav query failed", exception);
        } catch (CancellationException ignored) {
        }
    }

    public void applyServerPath(Path3D path) {
        if (pending != null) {
            pending.cancel(true);

            pending = null;
        }

        pathState.apply(path);
    }

    public void clear() {
        if (pending != null) {
            pending.cancel(true);

            pending = null;
        }

        pathState.clear();
    }
}
