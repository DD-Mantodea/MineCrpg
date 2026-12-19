package com.mantodea.minecrpg.client.navigation;

import java.util.ArrayList;

import com.mantodea.minecrpg.engine.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionNetwork;
import com.mantodea.minecrpg.engine.action.NormalAttackHandler;
import com.mantodea.minecrpg.engine.combat.CombatPathPayload;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.navigation.geometry.NavPoint;
import com.mantodea.minecrpg.navigation.query.Path3D;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * Client-side executor for server-calculated combat paths. The server decides
 * whether to attack or return a path; this class only follows that path and
 * reports arrival using the server-issued path id.
 */
public final class NpcAttackController {
    private static NpcAttackController instance;

    private final ClientPathfindingHandler pathfinding;

    private int pendingEntityId = -1;

    private int pendingPathId;

    private Vec3 pendingGroundTarget;

    private long approachStartedAt;

    public NpcAttackController(ClientPathfindingHandler pathfinding) {
        this.pathfinding = pathfinding;
        instance = this;
    }

    public static void requestAttack(NpcEntity npc) {
        if (instance != null)
            instance.request(npc);
    }

    public static void acceptServerPath(CombatPathPayload payload) {
        if (instance != null)
            instance.applyPath(payload);
    }

    public static void requestGroundAttack(ClientLevel level, Vec3 target) {
        if (instance != null)
            instance.requestGround(level, target);
    }

    private void requestGround(ClientLevel level, Vec3 target) {
        if (level == null || target == null)
            return;

        cancel();
        pendingGroundTarget = target;
        pathfinding.walkTo(level, target);
    }

    private void request(NpcEntity npc) {
        if (npc == null)
            return;

        cancel();
        ActionNetwork.request(ActionDefinitions.NORMAL_ATTACK_ID, npc.getId());
    }

    private void applyPath(CombatPathPayload payload) {
        if (payload.points().length < 3 || payload.points().length % 3 != 0)
            return;

        var points = new ArrayList<NavPoint>();

        for (var index = 0; index + 2 < payload.points().length; index += 3) {
            points.add(new NavPoint(
                payload.points()[index],
                payload.points()[index + 1],
                payload.points()[index + 2]
            ));
        }

        cancel();
        pendingEntityId = payload.targetEntityId();
        pendingPathId = payload.pathId();
        approachStartedAt = System.currentTimeMillis();
        pathfinding.applyServerPath(new Path3D(points, 0.0, payload.actionPoints(), new ArrayList<>(), false));
    }

    public void onClientTick(ClientTickEvent.Post event) {
        var minecraft = Minecraft.getInstance();

        if (pendingGroundTarget != null && minecraft.player != null) {
            var dx = minecraft.player.getX() - pendingGroundTarget.x;
            var dz = minecraft.player.getZ() - pendingGroundTarget.z;

            if (dx * dx + dz * dz <= 0.36) {
                pendingGroundTarget = null;
                ActionNetwork.requestEmptyAttack();
            }
        }

        if (pendingEntityId < 0)
            return;
        var player = minecraft.player;
        var level = minecraft.level;

        if (player == null || level == null || !player.isAlive()) {
            cancel();
            return;
        }

        var entity = level.getEntity(pendingEntityId);

        if (!(entity instanceof NpcEntity npc) || !npc.isAlive()) {
            cancel();
            return;
        }

        if (System.currentTimeMillis() - approachStartedAt > 20_000L) {
            cancel();
            return;
        }

        if (player.distanceTo(npc) <= NormalAttackHandler.MELEE_RANGE) {
            var targetId = pendingEntityId;
            var pathId = pendingPathId;
            cancel();
            ActionNetwork.request(ActionDefinitions.NORMAL_ATTACK_ID, targetId, pathId);
        }
    }

    private void cancel() {
        pendingEntityId = -1;
        pendingPathId = 0;
        pendingGroundTarget = null;
        pathfinding.clear();
    }
}
