package com.mantodea.minecrpg.engine.event;

import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public final class RuleEvents {
    private RuleEvents() {}

    public static final class ActionStarted extends Event implements ICancellableEvent {
        private final String actorId;
        private final ResourceLocation actionId;
        private final String targetId;

        public ActionStarted(String actorId, ResourceLocation actionId, String targetId) {
            this.actorId = actorId;
            this.actionId = actionId;
            this.targetId = targetId;
        }

        public String actorId() {
            return actorId;
        }

        public ResourceLocation actionId() {
            return actionId;
        }

        public String targetId() {
            return targetId;
        }
    }

    public static final class ActionCompleted extends Event {
        private final String actorId;
        private final ResourceLocation actionId;
        private final String targetId;

        public ActionCompleted(String actorId, ResourceLocation actionId, String targetId) {
            this.actorId = actorId;
            this.actionId = actionId;
            this.targetId = targetId;
        }

        public String actorId() {
            return actorId;
        }

        public ResourceLocation actionId() {
            return actionId;
        }

        public String targetId() {
            return targetId;
        }
    }

    public static final class ActionFailed extends Event {
        private final String actorId;
        private final ResourceLocation actionId;
        private final String targetId;
        private final String reason;

        public ActionFailed(String actorId, ResourceLocation actionId, String targetId, String reason) {
            this.actorId = actorId;
            this.actionId = actionId;
            this.targetId = targetId;
            this.reason = reason;
        }

        public String actorId() {
            return actorId;
        }

        public ResourceLocation actionId() {
            return actionId;
        }

        public String targetId() {
            return targetId;
        }

        public String reason() {
            return reason;
        }
    }

    public static final class TurnStarted extends Event {
        private final String participantId;
        private final int round;

        public TurnStarted(String participantId, int round) {
            this.participantId = participantId;
            this.round = round;
        }

        public String participantId() {
            return participantId;
        }

        public int round() {
            return round;
        }
    }

    public static final class TurnEnded extends Event {
        private final String participantId;
        private final int round;

        public TurnEnded(String participantId, int round) {
            this.participantId = participantId;
            this.round = round;
        }

        public String participantId() {
            return participantId;
        }

        public int round() {
            return round;
        }
    }

    public static final class CombatStarted extends Event {
        private final String sessionId;
        private final List<String> participantIds;

        public CombatStarted(String sessionId) {
            this(sessionId, List.of());
        }

        public CombatStarted(String sessionId, List<String> participantIds) {
            this.sessionId = sessionId;
            this.participantIds = participantIds == null ? List.of() : List.copyOf(participantIds);
        }

        public String sessionId() {
            return sessionId;
        }

        public List<String> participantIds() {
            return participantIds;
        }
    }

    public static final class CombatEnded extends Event {
        private final String sessionId;
        private final List<String> participantIds;

        public CombatEnded(String sessionId) {
            this(sessionId, List.of());
        }

        public CombatEnded(String sessionId, List<String> participantIds) {
            this.sessionId = sessionId;
            this.participantIds = participantIds == null ? List.of() : List.copyOf(participantIds);
        }

        public String sessionId() {
            return sessionId;
        }

        public List<String> participantIds() {
            return participantIds;
        }
    }

    public static final class AttackHit extends Event {
        private final String actorId;
        private final ResourceLocation actionId;
        private final String targetId;

        public AttackHit(String actorId, ResourceLocation actionId, String targetId) {
            this.actorId = actorId;
            this.actionId = actionId;
            this.targetId = targetId;
        }

        public String actorId() {
            return actorId;
        }

        public ResourceLocation actionId() {
            return actionId;
        }

        public String targetId() {
            return targetId;
        }
    }

    public static final class AttackMiss extends Event {
        private final String actorId;
        private final ResourceLocation actionId;
        private final String targetId;

        public AttackMiss(String actorId, ResourceLocation actionId, String targetId) {
            this.actorId = actorId;
            this.actionId = actionId;
            this.targetId = targetId;
        }

        public String actorId() {
            return actorId;
        }

        public ResourceLocation actionId() {
            return actionId;
        }

        public String targetId() {
            return targetId;
        }
    }

    public static final class DamageApplied extends Event {
        private final String targetId;
        private final int amount;

        public DamageApplied(String targetId, int amount) {
            this.targetId = targetId;
            this.amount = amount;
        }

        public String targetId() {
            return targetId;
        }

        public int amount() {
            return amount;
        }
    }

    public static final class EntityDied extends Event {
        private final String entityId;

        public EntityDied(String entityId) {
            this.entityId = entityId;
        }

        public String entityId() {
            return entityId;
        }
    }

    public static final class StatusAdded extends Event {
        private final String entityId;
        private final String statusId;

        public StatusAdded(String entityId, String statusId) {
            this.entityId = entityId;
            this.statusId = statusId;
        }

        public String entityId() {
            return entityId;
        }

        public String statusId() {
            return statusId;
        }
    }

    public static final class StatusRemoved extends Event {
        private final String entityId;
        private final String statusId;

        public StatusRemoved(String entityId, String statusId) {
            this.entityId = entityId;
            this.statusId = statusId;
        }

        public String entityId() {
            return entityId;
        }

        public String statusId() {
            return statusId;
        }
    }

    public static final class StatusExpired extends Event {
        private final String entityId;
        private final String statusId;

        public StatusExpired(String entityId, String statusId) {
            this.entityId = entityId;
            this.statusId = statusId;
        }

        public String entityId() {
            return entityId;
        }

        public String statusId() {
            return statusId;
        }
    }
}
