package com.mantodea.minecrpg.engine.ai.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.mantodea.minecrpg.animation.AnimationService;
import com.mantodea.minecrpg.animation.AnimationType;
import static com.mantodea.minecrpg.engine.action.area.ActionArea.AreaContext;

import com.mantodea.minecrpg.engine.action.ActionTargeting;
import com.mantodea.minecrpg.engine.action.area.ActionArea;

import net.minecraft.world.phys.Vec3;

public final class CombatActionMachine implements NpcCombatModule {
    private enum ActionState {
        REACTION,
        DECIDE,
        APPROACH,
        WINDUP,
        RECOVER,
        DONE
    }

    private final CombatActionDescriptor action;

    private final CombatActionRuntime runtime;

    private final CombatAiPacing pacing;

    private final String preferredTargetId;

    private final CombatAiAction plannedAction;

    private final List<CombatActionTarget> targets = new ArrayList<>();

    private Vec3 plannedStand;

    private Vec3 plannedAim;

    private Vec3 lastPosition;

    private ActionState phase = ActionState.DONE;

    private int phaseTicks;

    private int approachTicks;

    public CombatActionMachine(CombatAiAction plan, CombatAiPacing pacing) {
        this(
            plan.runtime().descriptor(),
            plan.runtime(),
            pacing,
            plan.target().id(),
            plan
        );
    }

    public CombatActionMachine(CombatActionDescriptor action, CombatActionRuntime runtime) {
        this(action, runtime, CombatAiPacing.DEFAULT);
    }

    public CombatActionMachine(CombatActionDescriptor action, CombatActionRuntime runtime, CombatAiPacing pacing) {
        this(action, runtime, pacing, null, null);
    }

    public CombatActionMachine(
        CombatActionDescriptor action,
        CombatActionRuntime runtime,
        CombatAiPacing pacing,
        String preferredTargetId
    ) {
        this(action, runtime, pacing, preferredTargetId, null);
    }

    public CombatActionMachine(
        CombatActionDescriptor action,
        CombatActionRuntime runtime,
        CombatAiPacing pacing,
        String preferredTargetId,
        CombatAiAction plannedAction
    ) {
        if (action == null || runtime == null)
            throw new IllegalArgumentException("combat action and runtime are required");

        this.action = action;
        this.runtime = runtime;
        this.pacing = pacing == null ? CombatAiPacing.DEFAULT : pacing;
        this.preferredTargetId = preferredTargetId;
        this.plannedAction = plannedAction;
    }

    @Override
    public int priority() {
        return 0;
    }

    @Override
    public boolean canStart(NpcCombatContext context) {
        if (!runtime.isActive(context) || !runtime.canAct(context))
            return false;

        return !planAction(context).targets().isEmpty();
    }

    @Override
    public void start(NpcCombatContext context) {
        targets.clear();
        plannedStand = null;
        plannedAim = null;
        lastPosition = context.actorPosition();
        phase = ActionState.REACTION;
        phaseTicks = pacing.reactionTicks();
        approachTicks = 0;
        context.stopNavigation();
    }

    @Override
    public boolean tick(NpcCombatContext context) {
        if (!runtime.isActive(context)) {
            phase = ActionState.DONE;
            return true;
        }

        if (!runtime.canAct(context)) {
            context.stopNavigation();
            phase = ActionState.DONE;
            return true;
        }

        return switch (phase) {
            case REACTION -> {
                if (phaseTicks > 0) {
                    phaseTicks--;
                    yield false;
                }

                phase = ActionState.DECIDE;
                yield false;
            }
            case DECIDE -> decide(context);
            case APPROACH -> approach(context);
            case WINDUP -> windup(context);
            case RECOVER -> {
                if (phaseTicks > 0) {
                    phaseTicks--;
                    yield false;
                }

                phase = ActionState.DONE;
                yield true;
            }
            case DONE -> true;
        };
    }

    private boolean decide(NpcCombatContext context) {
        targets.clear();

        if (plannedAction != null && !plannedAction.targets().isEmpty()) {
            targets.addAll(plannedAction.targets());
            plannedStand = plannedAction.castPosition();
            plannedAim = plannedAction.endPosition() != null
                ? plannedAction.endPosition()
                : plannedAction.targetPosition();
        } else {
            var plan = planAction(context);
            targets.addAll(plan.targets());
            plannedStand = plan.stand();
            plannedAim = plan.aim();
        }

        if (targets.isEmpty())
            return true;

        phase = ActionState.APPROACH;
        approachTicks = 0;
        return false;
    }

    private boolean approach(NpcCombatContext context) {
        if (targets.isEmpty())
            return true;

        var currentPosition = context.actorPosition();

        if (plannedStand != null) {
            if (currentPosition.distanceTo(plannedStand) <= 0.45) {
                context.stopNavigation();
                phase = ActionState.WINDUP;
                phaseTicks = windupTicks();
                return false;
            }

            if (advanceApproach(context, currentPosition, plannedStand))
                return true;

            return false;
        }

        var primary = primaryTarget(context);

        if (primary == null) {
            phase = ActionState.DECIDE;
            return false;
        }

        var distance = currentPosition.distanceTo(primary.position());

        if (distance <= attackRange() + 1.0E-6) {
            context.stopNavigation();
            phase = ActionState.WINDUP;
            phaseTicks = windupTicks();
            return false;
        }

        return advanceApproach(context, currentPosition, primary.position());
    }

    private boolean advanceApproach(NpcCombatContext context, Vec3 current, Vec3 destination) {
        if (lastPosition != null) {
            var distance = current.distanceTo(lastPosition);

            if (distance > 1.0E-4 && !runtime.spendMovement(context, distance)) {
                context.stopNavigation();
                lastPosition = current;
                phase = ActionState.DONE;
                return true;
            }
        }

        lastPosition = current;
        approachTicks++;

        if (approachTicks > pacing.approachTimeoutTicks()) {
            context.stopNavigation();
            phase = ActionState.DONE;
            return true;
        }

        if (approachTicks == 1 || approachTicks % pacing.repathTicks() == 0)
            context.moveTo(destination);

        return false;
    }

    private boolean windup(NpcCombatContext context) {
        if (targets.isEmpty()) {
            phase = ActionState.DECIDE;
            return false;
        }

        var position = context.actorPosition();
        var primary = primaryTarget(context);

        if (primary == null) {
            phase = ActionState.DECIDE;
            return false;
        }

        if (plannedStand != null
            && position.distanceTo(plannedStand) > 0.75) {
            context.stopNavigation();
            phase = ActionState.APPROACH;
            approachTicks = 0;
            return false;
        }

        if (plannedStand == null
            && position.distanceTo(primary.position()) > attackRange() + 1.0E-6) {
            context.stopNavigation();
            phase = ActionState.APPROACH;
            approachTicks = 0;
            return false;
        }

        if (phaseTicks > 0) {
            phaseTicks--;
            return false;
        }

        context.stopNavigation();
        var aim = plannedAim == null ? primary.position() : plannedAim;
        var result = runtime.execute(context, action, List.copyOf(targets), aim);

        if (result == null || !result.success()) {
            phase = ActionState.DONE;
            return true;
        }

        var npc = context.npc();

        if (action.animation() != null && npc != null)
            AnimationService.trigger(npc, AnimationType.ATTACK, action.animation());

        phase = ActionState.RECOVER;
        phaseTicks = pacing.endTurnDelayTicks();
        return false;
    }

    private ActionPlan planAction(NpcCombatContext context) {
        var actorPosition = context.actorPosition();
        var candidates = new ArrayList<>(runtime.enemyTargets(context));

        if (candidates.isEmpty())
            return ActionPlan.empty();

        candidates.sort(Comparator.comparingDouble(target -> actorPosition.distanceTo(target.position())));

        if (action.targeting().mode() == ActionTargeting.TargetMode.SINGLE) {
            var primary = candidates.get(0);

            if (preferredTargetId != null)
                for (var target : candidates)
                    if (target.id().equals(preferredTargetId)) {
                        primary = target;
                        break;
                    }

            return new ActionPlan(null, primary.position(), List.of(primary));
        }

        var area = action.targeting().area();

        if (area == null)
            return ActionPlan.empty();

        return planArea(context, actorPosition, candidates, area);
    }

    private ActionPlan planArea(
        NpcCombatContext context,
        Vec3 actorPosition,
        List<CombatActionTarget> targets,
        ActionArea area
    ) {
        var movement = runtime.remainingMovement(context);
        var positions = new ArrayList<Vec3>();
        positions.add(actorPosition);

        for (var target : targets) {
            positions.add(target.position());

            for (var distance : new double[] { attackRange(), attackRange() * 0.5 }) {
                if (distance <= 0.05)
                    continue;

                for (var index = 0; index < 8; index++) {
                    var angle = Math.PI * 2.0 * index / 8.0;
                    positions.add(new Vec3(
                        target.position().x + Math.cos(angle) * distance,
                        target.position().y,
                        target.position().z + Math.sin(angle) * distance
                    ));
                }
            }
        }

        ActionPlan best = null;
        var bestCount = 0;
        var bestStandDistance = Double.MAX_VALUE;

        for (var stand : positions) {
            if (actorPosition.distanceTo(stand) > movement + 1.0E-6)
                continue;

            for (var primary : targets) {
                if (stand.distanceTo(primary.position()) > attackRange() + 1.0E-6)
                    continue;

                for (var aim : targets) {
                    var areaContext = new AreaContext(
                        stand,
                        primary.position(),
                        aim.position(),
                        attackRange()
                    );
                    var selected = new ArrayList<CombatActionTarget>();

                    for (var target : targets)
                        if (area.contains(areaContext, target.position()))
                            selected.add(target);

                    if (selected.isEmpty())
                        continue;

                    var standDistance = actorPosition.distanceTo(stand);

                    if (selected.size() > bestCount
                        || selected.size() == bestCount && standDistance < bestStandDistance) {
                        bestCount = selected.size();
                        bestStandDistance = standDistance;
                        best = new ActionPlan(stand, aim.position(), selected);
                    }
                }
            }
        }

        return best == null ? ActionPlan.empty() : best;
    }

    private record ActionPlan(Vec3 stand, Vec3 aim, List<CombatActionTarget> targets) {
        private static ActionPlan empty() {
            return new ActionPlan(null, null, List.of());
        }
    }

    private CombatActionTarget primaryTarget(NpcCombatContext context) {
        if (targets.isEmpty())
            return null;

        var primaryId = targets.get(0).id();

        for (var target : runtime.enemyTargets(context))
            if (target.id().equals(primaryId))
                return target;

        return null;
    }

    private double attackRange() {
        return action.range() > 0.0 ? action.range() : 1.5;
    }

    private int windupTicks() {
        return Math.max(pacing.minimumActionWindupTicks(), action.hitTick());
    }

    @Override
    public void stop(NpcCombatContext context) {
        if (context != null)
            context.stopNavigation();

        targets.clear();
        plannedStand = null;
        plannedAim = null;
        lastPosition = null;
        phase = ActionState.DONE;
    }

    @Override
    public String debugName() {
        return "CombatActionMachine(" + action.id() + ", "
            + action.targeting().mode() + ", "
            + action.targeting().rangeType() + ")";
    }
}
