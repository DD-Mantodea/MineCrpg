package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.animation.AnimationService;
import com.mantodea.minecrpg.animation.AnimationType;
import com.mantodea.minecrpg.animation.PlayerAnimationSelection;
import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataManager;
import com.mantodea.minecrpg.engine.combat.CombatTurnService;
import com.mantodea.minecrpg.engine.combat.ServerDelayedTasks;
import com.mantodea.minecrpg.engine.damage.DamageSegment;
import com.mantodea.minecrpg.engine.npc.NpcEntity;
import com.mantodea.minecrpg.engine.resource.EntityActionResources;
import com.mantodea.minecrpg.engine.turn.TurnModeService;
import com.mantodea.minecrpg.navigation.agent.AgentProfile;
import com.mantodea.minecrpg.navigation.query.Path3D;
import com.mantodea.minecrpg.navigation.server.ServerNavigation;
import com.mantodea.xteamy.ruleset.content.character.XTeamYCharacterFields;
import com.mantodea.xteamy.ruleset.rules.action.ActionRuntime;
import com.mantodea.xteamy.ruleset.rules.action.BonusDamageCollector;
import com.mantodea.xteamy.ruleset.rules.action.CombatActionContext;
import com.mantodea.xteamy.ruleset.rules.action.NormalAttackHandler;
import com.mantodea.xteamy.ruleset.rules.action.PlayerActionLoadout;
import com.mantodea.xteamy.ruleset.rules.action.ResolvedAction;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinitions;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActions;
import com.mantodea.xteamy.ruleset.rules.combat.network.CombatPathPayload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class XTeamYCombatController {
    private static final CombatService COMBAT_SERVICE = new CombatService();

    private static int nextEncounterId = 1;

    private XTeamYCombatController() {}

    public static boolean startEncounter(NpcEntity enemy, ServerPlayer player) {
        if (enemy == null || player == null)
            return false;

        var sessionId = "encounter-" + enemy.getStringUUID() + "-" + nextEncounterId++;

        var playerState = new CombatantState(
            player.getStringUUID(),
            CombatSide.PARTY,
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.AGILITY),
            (int) CharacterDataManager.getDerivedStat(player, XTeamYCharacterFields.MAX_HP),
            (int) CharacterDataManager.getNumber(player, XTeamYCharacterFields.DEFENSE),
            1,
            1,
            (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.WILL) - 3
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

        bindResources(playerState, player);
        bindResources(enemyState, enemy);

        var participants = new ArrayList<CombatantState>();

        participants.add(playerState);

        participants.add(enemyState);

        try {
            var session = COMBAT_SERVICE.start(new CombatStartRequest(
                sessionId,
                CombatTriggerSource.NPC_ALERT,
                participants
            ));

            
            
            CombatTurnService.startCombat(player.server, session);

            player.sendSystemMessage(Localization.component("minecrpg.combat.started", session.id()));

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
        var attackRange = PlayerActionLoadout.primaryNormalAttack(player).range();

        if (distance <= attackRange) {
            var cost = CombatPathStore.consume(player.getUUID(), enemy.getId(), pathId);

            if (cost < 0) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.path_expired"));
                return;
            }

            executeNormalAttack(player, enemy, 0);
            return;
        }

        if (session != null) {
            var playerState = findCombatant(session, player.getStringUUID());

            if (playerState == null || !session.canActNow(playerState)) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.not_your_turn"));
                return;
            }
        }

        var pathResult = ServerNavigation.findPath(
            player.level(),
            player,
            enemy,
            AgentProfile.playerDefault()
        );

        if (pathResult.isEmpty()) {
            CombatPathStore.clear(player.getUUID());
            player.sendSystemMessage(Localization.component("minecrpg.combat.no_attack_path"));
            return;
        }

        var path = pathResult.get();
        var movementCost = Math.max(0, (int) Math.ceil(path.actionPoints()));

        if (session != null) {
            var playerState = findCombatant(session, player.getStringUUID());

            if (playerState == null || !session.canActNow(playerState)
                || CombatTurnService.remainingMovement(player.getUUID()) + 1.0E-6 < movementCost) {
                CombatPathStore.clear(player.getUUID());
                player.sendSystemMessage(Localization.component("minecrpg.combat.not_enough_movement"));
                return;
            }
        }

        var pending = CombatPathStore.store(player.getUUID(), enemy.getId(), session == null ? 0 : movementCost);
        sendPath(player, enemy, path, movementCost, pending.pathId());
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

        var attack = PlayerActionLoadout.primaryNormalAttack(player);

        if (!preflightNormalAttack(player, enemy, attack, movementCost))
            return false;

        if (attack.hitTick() > 0) {
            triggerAttackAnimation(player, attack);
            
            ServerDelayedTasks.schedule(player.server, attack.hitTick(), () -> {
                if (enemy.isAlive() && !player.isRemoved())
                    executeNormalAttackNow(player, enemy, movementCost, attack);
            });
            return true;
        }

        triggerAttackAnimation(player, attack);
        return executeNormalAttackNow(player, enemy, movementCost, attack);
    }

    public static void executeEmptyAttack(ServerPlayer player) {
        if (player == null || player.isRemoved())
            return;

        var attack = PlayerActionLoadout.primaryNormalAttack(player);
        var definition = XTeamYActions.REGISTRY.get(attack.id()).orElse(null);

        if (definition == null || XTeamYActions.REGISTRY.handler(attack.id()).isEmpty())
            return;

        var session = findSessionForPlayer(player);
        CombatantState state = session == null ? null : findCombatant(session, player.getStringUUID());

        if (session != null && (state == null || !session.canActNow(state)
            || !state.actionCounts().canSpend(attack.majorCost(), attack.minorCost())))
            return;

        triggerAttackAnimation(player, attack);

        if (attack.hitTick() > 0) {
            ServerDelayedTasks.schedule(player.server, attack.hitTick(), () -> {
                if (!player.isRemoved())
                    spendEmptyAttack(player, attack.id());
            });
        } else {
            spendEmptyAttack(player, attack.id());
        }
    }

    private static void spendEmptyAttack(ServerPlayer player, ResourceLocation attackId) {
        var session = findSessionForPlayer(player);

        if (session == null)
            return;

        var state = findCombatant(session, player.getStringUUID());
        var attack = XTeamYActions.REGISTRY.resolve(attackId);

        if (state != null && attack != null && session.isActive())
            state.actionCounts().spend(attack.majorCost(), attack.minorCost());
    }

    private static XTeamYCombatSession findSessionForPlayer(ServerPlayer player) {
        for (var session : COMBAT_SERVICE.activeSessions()) {
            if (findCombatant(session, player.getStringUUID()) != null)
                return session;
        }

        return null;
    }

    private static boolean preflightNormalAttack(
        ServerPlayer player,
        NpcEntity enemy,
        ResolvedAction attack,
        int movementCost
    ) {
        if (XTeamYActions.REGISTRY.handler(attack.id()).isEmpty()) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.no_handler"));
            return false;
        }

        var session = findSession(player, enemy);

        if (session == null) {
            if (player.distanceTo(enemy) > attack.range()) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.out_of_range"));
                return false;
            }

            if (!hasLineOfSight(player, enemy)) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.blocked"));
                return false;
            }

            return true;
        }

        var playerState = findCombatant(session, player.getStringUUID());
        var enemyState = findCombatant(session, enemy.getStringUUID());

        if (playerState == null || enemyState == null)
            return false;

        if (player.distanceTo(enemy) > attack.range()) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.out_of_range"));
            return false;
        }

        if (!hasLineOfSight(player, enemy)) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.blocked"));
            return false;
        }

        if (!session.canActNow(playerState)) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.not_your_turn"));
            return false;
        }

        if (movementCost > 0 && CombatTurnService.remainingMovement(player.getUUID()) + 1.0E-6 < movementCost) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.not_enough_movement"));
            return false;
        }

        if (!playerState.actionCounts().canSpend(attack.majorCost(), attack.minorCost())) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.not_enough_actions"));
            return false;
        }

        return true;
    }

    private static boolean executeNormalAttackNow(
        ServerPlayer player,
        NpcEntity enemy,
        int movementCost,
        ResolvedAction attack
    ) {
        var session = findSession(player, enemy);

        if (session == null) {
            if (player.distanceTo(enemy) > attack.range()) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.out_of_range"));
                return false;
            }

            var temporaryPlayer = new CombatantState(
                player.getStringUUID(),
                CombatSide.PARTY,
                (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.AGILITY),
                (int) CharacterDataManager.getDerivedStat(player, XTeamYCharacterFields.MAX_HP),
                (int) CharacterDataManager.getNumber(player, XTeamYCharacterFields.DEFENSE),
                1,
                1,
                (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.WILL) - 3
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
            bindResources(temporaryPlayer, player);
            bindResources(temporaryEnemy, enemy);
            var lineOfSight = hasLineOfSight(player, enemy);

            if (!lineOfSight) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.blocked"));
                return false;
            }

            var random = RandomSource.create();
            var context = CombatActionContext.create(
                player,
                "body",
                0,
                temporaryPlayer,
                temporaryEnemy,
                player.distanceTo(enemy),
                damageSegments(player, attack, random),
                new HashMap<>(),
                random,
                lineOfSight,
                attack.range()
            );
            var result = ActionRuntime.execute(
                XTeamYActions.REGISTRY,
                attack.id(),
                temporaryPlayer.actionCounts(),
                temporaryPlayer.resources(),
                context
            );

            if (!result.success()) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.attack_failed", result.message()));
                return false;
            }

            
            
            if (!startEncounter(enemy, player))
                return false;

            XTeamYCombatSession started = null;

            if (result.hit() && result.damage() > 0) {
                started = findSession(player, enemy);
                var startedEnemy = started == null ? null : findCombatant(started, enemy.getStringUUID());

                if (startedEnemy != null)
                    startedEnemy.applyDamage(result.damage());
            }

            if (started != null) {
                started.refreshEndCondition();
                cleanupFinishedSession(started);
            }

            player.sendSystemMessage(result.hit()
                ? Localization.component("minecrpg.combat.attack_hit", result.damage())
                : Localization.component("minecrpg.combat.attack_miss"));

            if (result.hit())
                AnimationService.trigger(enemy, AnimationType.HIT, null);

            return true;
        }

        var playerState = findCombatant(session, player.getStringUUID());
        var enemyState = findCombatant(session, enemy.getStringUUID());

        if (playerState == null || enemyState == null)
            return false;

        if (player.distanceTo(enemy) > attack.range()) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.out_of_range"));
            return false;
        }

        var lineOfSight = hasLineOfSight(player, enemy);

        if (!lineOfSight) {
            player.sendSystemMessage(Localization.component("minecrpg.combat.blocked"));
            return false;
        }

        if (movementCost > 0) {
            if (!TurnModeService.spendMovement(player.getUUID(), movementCost)) {
                player.sendSystemMessage(Localization.component("minecrpg.combat.not_enough_movement"));
                return false;
            }
        }

        var random = RandomSource.create();
        var context = CombatActionContext.create(
            player,
            "body",
            0,
            playerState,
            enemyState,
            player.distanceTo(enemy),
            damageSegments(player, attack, random),
            new HashMap<>(),
            random,
            lineOfSight,
            attack.range()
        );
        var handler = XTeamYActions.REGISTRY.handler(attack.id()).orElse(NormalAttackHandler::execute);
        var result = session.executeAction(
            playerState,
            XTeamYActions.REGISTRY.getOrThrow(attack.id()),
            attack,
            handler,
            context
        );

        player.sendSystemMessage(result.success()
            ? (result.hit()
                ? Localization.component("minecrpg.combat.attack_hit", result.damage())
                : Localization.component("minecrpg.combat.attack_miss"))
            : Localization.component("minecrpg.combat.attack_failed", result.message()));

        if (result.success())
            cleanupFinishedSession(session);

        if (result.success() && result.hit())
            AnimationService.trigger(enemy, AnimationType.HIT, null);

        return result.success();
    }

    private static void bindResources(CombatantState state, LivingEntity entity) {
        state.bindResources(EntityActionResources.forEntity(entity));
    }

    private static void cleanupFinishedSession(XTeamYCombatSession session) {
        if (session == null || !session.isFinished())
            return;

        CombatTurnService.endCombat(session.id());

        COMBAT_SERVICE.finish(session.id());
    }

    private static void triggerAttackAnimation(
        ServerPlayer player,
        ResolvedAction attack
    ) {
        var animationId = attack.animation() != null
            ? attack.animation()
            : PlayerAnimationSelection.normalAttack(player);
        AnimationService.trigger(player, AnimationType.ATTACK, animationId);
    }

    private static List<DamageSegment> damageSegments(
        ServerPlayer player,
        ResolvedAction attack,
        RandomSource random
    ) {
        var segments = new ArrayList<DamageSegment>();
        var components = attack.damage();

        for (var component : components)
            segments.add(new DamageSegment(component.evaluate(random), component.damageType()));

        var bodyBonus = Math.max(0, (int) CharacterDataManager.getAttribute(player, XTeamYCharacterFields.BODY) - 3);

        if (bodyBonus > 0) {
            var type = components.isEmpty() ? "physical" : components.get(0).damageType();
            segments.add(new DamageSegment(bodyBonus, type));
        }

        var bonuses = BonusDamageCollector.collect(
            player,
            player.getMainHandItem(),
            attack,
            segments
        );

        for (var bonus : bonuses)
            segments.add(new DamageSegment(bonus.evaluate(random), bonus.damageType()));

        return segments;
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

    private static XTeamYCombatSession findSession(ServerPlayer player, NpcEntity enemy) {
        for (var session : COMBAT_SERVICE.activeSessions()) {
            if (session.containsParticipant(player.getStringUUID())
                && session.containsParticipant(enemy.getStringUUID()))
                return session;
        }

        return null;
    }

    private static CombatantState findCombatant(XTeamYCombatSession session, String id) {
        for (var combatant : session.order()) {
            if (combatant.id().equals(id))
                return combatant;
        }

        return null;
    }

    public static boolean endCombatTurn(ServerPlayer player) {
        if (player == null)
            return false;

        for (var session : COMBAT_SERVICE.activeSessions()) {
            var combatant = findCombatant(session, player.getStringUUID());

            if (combatant != null && session.endTurn(combatant)) {

                if (session.isFinished()) {
                    CombatTurnService.endCombat(session.id());
                    COMBAT_SERVICE.finish(session.id());
                }

                return true;
            }
        }

        return false;
    }

    public static XTeamYCombatSession findActiveSessionFor(ServerPlayer player) {
        if (player == null)
            return null;

        var id = player.getStringUUID();

        for (var session : COMBAT_SERVICE.activeSessions()) {
            if (findCombatant(session, id) != null)
                return session;
        }

        return null;
    }

    public static boolean isPlayerInCombat(ServerPlayer player) {
        return findActiveSessionFor(player) != null;
    }

    public static int activeSessionCount() {
        return COMBAT_SERVICE.activeSessionCount();
    }

    static ArrayList<XTeamYCombatSession> activeSessions() {
        return COMBAT_SERVICE.activeSessions();
    }

    public static XTeamYCombatSession firstActiveSession() {
        var sessions = COMBAT_SERVICE.activeSessions();

        return sessions.isEmpty() ? null : sessions.get(0);
    }

    public static boolean finishSession(String sessionId) {
        return COMBAT_SERVICE.finish(sessionId);
    }

    public static void finishAllSessions() {
        for (var session : new ArrayList<>(COMBAT_SERVICE.activeSessions())) {
            CombatTurnService.endCombat(session.id());
            COMBAT_SERVICE.finish(session.id());
        }
    }

    private static int maxHp(LivingEntity entity) {
        return Math.max(1, (int) Math.ceil(entity.getAttributeValue(Attributes.MAX_HEALTH)));
    }

    private static int ac(LivingEntity entity) {
        return 9 + (int) Math.floor(entity.getAttributeValue(Attributes.ARMOR));
    }
}
