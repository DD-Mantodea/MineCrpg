package com.mantodea.minecrpg.engine.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.MineCrpg;
import com.mantodea.minecrpg.engine.action.ActionDefinitions;
import com.mantodea.minecrpg.engine.action.ActionRuntime;
import com.mantodea.minecrpg.engine.action.CombatActionContext;
import com.mantodea.minecrpg.navigation.server.ServerCombatNavigation;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.engine.action.NormalAttackHandler;
import com.mantodea.minecrpg.engine.character.CharacterRules;
import com.mantodea.minecrpg.engine.character.CharacterService;
import com.mantodea.minecrpg.engine.npc.NpcEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MinecraftCombatBridge {
    private static final CombatService COMBAT_SERVICE = new CombatService();

    private static int nextEncounterId = 1;

    private MinecraftCombatBridge() {}

    public static boolean startEncounter(NpcEntity enemy, ServerPlayer player) {
        if (enemy == null || player == null)
            return false;

        var sessionId = "encounter-" + enemy.getStringUUID() + "-" + nextEncounterId++;

        var profile = CharacterService.ensureFixed(player);

        var playerState = new CombatantState(
            player.getStringUUID(),
            CombatSide.PARTY,
            profile.agility,
            CharacterRules.maxHp(profile),
            profile.defense,
            1,
            1,
            CharacterRules.modifier(profile.will)
        );

        var enemyState = new CombatantState(
            enemy.getStringUUID(),
            CombatSide.ENEMY,
            0,
            maxHp(enemy),
            ac(enemy),
            1,
            1,
            0
        );

        var participants = new ArrayList<CombatantState>();

        participants.add(playerState);

        participants.add(enemyState);

        try {
            var session = COMBAT_SERVICE.start(new CombatStartRequest(
                sessionId,
                CombatTriggerSource.NPC_ALERT,
                participants
            ));

            player.sendSystemMessage(Component.literal("Combat started: " + session.id()));

            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public static void requestNormalAttack(ServerPlayer player, NpcEntity enemy, int pathId) {
        if (player == null || enemy == null || !enemy.isAlive())
            return;

        var session = findSession(player, enemy);
        var distance = player.distanceTo(enemy);

        if (distance <= NormalAttackHandler.MELEE_RANGE) {
            var cost = CombatPathStore.consume(player.getUUID(), enemy.getId(), pathId);

            if (cost < 0) {
                player.sendSystemMessage(Component.literal("移动路径已失效，请重新攻击"));
                return;
            }

            executeNormalAttack(player, enemy, session == null ? 0 : cost);
            return;
        }

        if (session != null) {
            var playerState = findCombatant(session, player.getStringUUID());

            if (playerState == null || !session.canSpendMovement(playerState, 0)) {
                player.sendSystemMessage(Component.literal("尚未轮到你行动"));
                return;
            }
        }

        var pathResult = ServerCombatNavigation.findPath(player.level(), player, enemy);

        if (pathResult.isEmpty()) {
            CombatPathStore.clear(player.getUUID());
            player.sendSystemMessage(Component.literal("无法找到攻击路径"));
            return;
        }

        var path = pathResult.get();

        if (session != null) {
            var playerState = findCombatant(session, player.getStringUUID());

            if (playerState == null || !session.canSpendMovement(playerState, path.movementCost())) {
                CombatPathStore.clear(player.getUUID());
                player.sendSystemMessage(Component.literal("移动力不足"));
                return;
            }
        }

        var pending = CombatPathStore.store(player.getUUID(), enemy.getId(), session == null ? 0 : path.movementCost());
        sendPath(player, enemy, path.path(), path.movementCost(), pending.pathId());
    }

    private static void sendPath(
        ServerPlayer player,
        NpcEntity enemy,
        Path3D path,
        int movementCost,
        int pathId
    ) {
        var encoded = new int[path.points().size() * 3];

        for (var index = 0; index < path.points().size(); index++) {
            var point = path.points().get(index);
            encoded[index * 3] = (int) Math.round(point.x());
            encoded[index * 3 + 1] = (int) Math.round(point.y());
            encoded[index * 3 + 2] = (int) Math.round(point.z());
        }

        PacketDistributor.sendToPlayer(
            player,
            new CombatPathPayload(pathId, enemy.getId(), encoded, path.actionPoints(), movementCost)
        );
    }

    public static boolean executeNormalAttack(ServerPlayer player, NpcEntity enemy) {
        return executeNormalAttack(player, enemy, 0);
    }

    public static boolean executeNormalAttack(ServerPlayer player, NpcEntity enemy, int movementCost) {
        if (player == null || enemy == null || !enemy.isAlive())
            return false;

        var session = findSession(player, enemy);

        if (session == null) {
            if (player.distanceTo(enemy) > NormalAttackHandler.MELEE_RANGE) {
                player.sendSystemMessage(Component.literal("目标不在攻击范围内"));
                return false;
            }

            var profile = CharacterService.ensureFixed(player);
            var temporaryPlayer = new CombatantState(
                player.getStringUUID(),
                CombatSide.PARTY,
                profile.agility,
                CharacterRules.maxHp(profile),
                profile.defense,
                1,
                1,
                CharacterRules.modifier(profile.will)
            );
            var temporaryEnemy = new CombatantState(
                enemy.getStringUUID(),
                CombatSide.ENEMY,
                0,
                maxHp(enemy),
                ac(enemy),
                1,
                1,
                0
            );
            var lineOfSight = hasLineOfSight(player, enemy);

            if (!lineOfSight) {
                player.sendSystemMessage(Component.literal("视线被障碍物阻挡"));
                return false;
            }

            var damage = Math.max(1, 1 + CharacterRules.modifier(profile.body));
            var context = CombatActionContext.create(
                profile,
                "body",
                0,
                temporaryPlayer,
                temporaryEnemy,
                player.distanceTo(enemy),
                damage,
                RandomSource.create(),
                lineOfSight
            );
            var result = ActionRuntime.execute(
                MineCrpg.actions(),
                ActionDefinitions.NORMAL_ATTACK_ID,
                temporaryPlayer.actionCounts(),
                new HashMap<>(),
                context
            );

            if (!result.success()) {
                player.sendSystemMessage(Component.literal("普通攻击失败：" + result.message()));
                return false;
            }

            // Combat starts only after the attack action has completed. The
            // standalone hit is then carried into the new encounter state.
            if (!startEncounter(enemy, player))
                return false;

            if (result.hit() && result.damage() > 0) {
                var started = findSession(player, enemy);
                var startedEnemy = started == null ? null : findCombatant(started, enemy.getStringUUID());

                if (startedEnemy != null)
                    startedEnemy.applyDamage(result.damage());
            }

            player.sendSystemMessage(Component.literal(
                result.hit() ? "普通攻击命中，伤害 " + result.damage() : "普通攻击未命中"
            ));

            return true;
        }

        var playerState = findCombatant(session, player.getStringUUID());
        var enemyState = findCombatant(session, enemy.getStringUUID());

        if (playerState == null || enemyState == null)
            return false;

        if (player.distanceTo(enemy) > NormalAttackHandler.MELEE_RANGE) {
            player.sendSystemMessage(Component.literal("目标不在攻击范围内"));
            return false;
        }

        var lineOfSight = hasLineOfSight(player, enemy);

        if (!lineOfSight) {
            player.sendSystemMessage(Component.literal("视线被障碍物阻挡"));
            return false;
        }

        if (movementCost > 0) {
            if (!session.canSpendMovement(playerState, movementCost)) {
                player.sendSystemMessage(Component.literal("移动力不足"));
                return false;
            }

            session.spendMovement(playerState, movementCost);
        }

        var profile = CharacterService.ensureFixed(player);
        var damage = Math.max(1, 1 + CharacterRules.modifier(profile.body));
        var context = CombatActionContext.create(
            profile,
            "body",
            0,
            playerState,
            enemyState,
            player.distanceTo(enemy),
            damage,
            RandomSource.create(),
            lineOfSight
        );
        var result = session.executeAction(
            playerState,
            ActionDefinitions.normalAttack(),
            NormalAttackHandler::execute,
            context
        );

        player.sendSystemMessage(Component.literal(
            result.success()
                ? (result.hit() ? "普通攻击命中，伤害 " + result.damage() : "普通攻击未命中")
                : "普通攻击失败：" + result.message()
        ));

        return result.success();
    }

    private static boolean hasLineOfSight(ServerPlayer player, NpcEntity enemy) {
        var level = player.level();
        var start = player.getEyePosition();
        var end = new Vec3(
            enemy.getX(),
            enemy.getY() + enemy.getBbHeight() * 0.55,
            enemy.getZ()
        );
        var obstacles = collectObstacles(level, start, end);

        return AttackPathResolver.resolveRanged(start, end, obstacles).allowed();
    }

    private static ArrayList<CombatBox> collectObstacles(Level level, Vec3 start, Vec3 end) {
        var obstacles = new ArrayList<CombatBox>();
        var minX = (int) Math.floor(Math.min(start.x, end.x)) - 1;
        var minY = (int) Math.floor(Math.min(start.y, end.y)) - 1;
        var minZ = (int) Math.floor(Math.min(start.z, end.z)) - 1;
        var maxX = (int) Math.floor(Math.max(start.x, end.x)) + 1;
        var maxY = (int) Math.floor(Math.max(start.y, end.y)) + 1;
        var maxZ = (int) Math.floor(Math.max(start.z, end.z)) + 1;

        for (var pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            var state = level.getBlockState(pos);

            if (state.isAir())
                continue;

            var shape = state.getCollisionShape(level, pos);

            for (var aabb : shape.toAabbs()) {
                obstacles.add(new CombatBox(
                    pos.getX() + aabb.minX,
                    pos.getY() + aabb.minY,
                    pos.getZ() + aabb.minZ,
                    pos.getX() + aabb.maxX,
                    pos.getY() + aabb.maxY,
                    pos.getZ() + aabb.maxZ
                ));
            }
        }

        return obstacles;
    }

    private static CombatSession findSession(ServerPlayer player, NpcEntity enemy) {
        for (var session : COMBAT_SERVICE.activeSessions()) {
            if (session.containsParticipant(player.getStringUUID())
                && session.containsParticipant(enemy.getStringUUID()))
                return session;
        }

        return null;
    }

    private static CombatantState findCombatant(CombatSession session, String id) {
        for (var combatant : session.order()) {
            if (combatant.id().equals(id))
                return combatant;
        }

        return null;
    }

    public static int activeSessionCount() {
        return COMBAT_SERVICE.activeSessionCount();
    }

    public static CombatSession firstActiveSession() {
        var sessions = COMBAT_SERVICE.activeSessions();

        return sessions.isEmpty() ? null : sessions.get(0);
    }

    public static void finishAllSessions() {
        for (var session : new ArrayList<>(COMBAT_SERVICE.activeSessions()))
            COMBAT_SERVICE.finish(session.id());
    }

    private static int maxHp(net.minecraft.world.entity.LivingEntity entity) {
        return Math.max(1, (int) Math.ceil(entity.getAttributeValue(Attributes.MAX_HEALTH)));
    }

    private static int ac(net.minecraft.world.entity.LivingEntity entity) {
        return 9 + (int) Math.floor(entity.getAttributeValue(Attributes.ARMOR));
    }
}
