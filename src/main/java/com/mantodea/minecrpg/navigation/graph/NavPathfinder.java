package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;

public final class NavPathfinder {
    private NavPathfinder() {}

    public static Optional<NavCorridor> findCorridor(NavGraph graph, PatchRef start, double startX, double startZ, PatchRef goal, double goalX, double goalZ, int maxStepUp, int maxStepDown) {
        Objects.requireNonNull(graph, "graph must be non-null");

        Objects.requireNonNull(start, "start must be non-null");

        Objects.requireNonNull(goal, "goal must be non-null");

        return Optional.ofNullable(
            new Search(graph, start, startX, startZ, goal, goalX, goalZ, maxStepUp, maxStepDown).run()
        );
    }

    private static double distance(double x1, double z1, double x2, double z2) {
        var dx = x1 - x2;

        var dz = z1 - z2;

        return Math.sqrt(dx * dx + dz * dz);
    }

    private static final class Search {
        private final NavGraph graph;

        private final PatchRef start;

        private final double startX;

        private final double startZ;

        private final PatchRef goal;

        private final double goalX;

        private final double goalZ;

        private final int maxStepUp;

        private final int maxStepDown;

        private final int goalState;

        private final double[] cost;

        private final int[] parent;

        private final boolean[] closed;

        private final PriorityQueue<OpenEntry> open = new PriorityQueue<>(Comparator.comparingDouble(OpenEntry::priority));

        private Search(NavGraph graph, PatchRef start, double startX, double startZ, PatchRef goal, double goalX, double goalZ, int maxStepUp, int maxStepDown) {
            this.graph = graph;
            this.start = start;
            this.startX = startX;
            this.startZ = startZ;
            this.goal = goal;
            this.goalX = goalX;
            this.goalZ = goalZ;
            this.maxStepUp = maxStepUp;
            this.maxStepDown = maxStepDown;

            goalState = graph.getPortalCount() * 2;

            cost = new double[goalState + 1];

            Arrays.fill(cost, Double.POSITIVE_INFINITY);

            parent = new int[goalState + 1];

            Arrays.fill(parent, -1);

            closed = new boolean[goalState + 1];
        }

        private NavCorridor run() {
            if (start.equals(goal))
                return new NavCorridor(new ArrayList<>(), distance(startX, startZ, goalX, goalZ));

            for (var portalId : graph.portalIdsOf(start)) {
                var portal = graph.getPortal(portalId);

                if (!canCross(portal, start))
                    continue;

                relax(exitState(portal, start), distance(startX, startZ, portal.midX(), portal.midZ()), -1);
            }

            while (!open.isEmpty()) {
                var state = open.poll().state();

                if (closed[state])
                    continue;

                closed[state] = true;
                
                if (state == goalState)
                    return reconstruct();

                var portal = graph.getPortal(state / 2);

                var current = state % 2 == 0 ? portal.from() : portal.to();

                if (current.equals(goal)) {
                    relax(goalState, cost[state] + distance(portal.midX(), portal.midZ(), goalX, goalZ), state);
                
                    continue;
                }

                for (var nextId : graph.portalIdsOf(current)) {
                    if (nextId == portal.id())
                        continue;

                    var next = graph.getPortal(nextId);

                    if (!canCross(next, current))
                        continue;

                    var nextState = exitState(next, current);

                    if (closed[nextState])
                        continue;

                    relax(nextState, cost[state] + distance(portal.midX(), portal.midZ(), next.midX(), next.midZ()), state);
                }
            }

            return null;
        }

        private boolean canCross(NavPortal portal, PatchRef patch) {
            var delta = portal.from().equals(patch)
                ? portal.toVoxelY() - portal.fromVoxelY()
                : portal.fromVoxelY() - portal.toVoxelY();

            return delta <= maxStepUp && -delta <= maxStepDown;
        }

        private void relax(int state, double newCost, int from) {
            if (newCost >= cost[state])
                return;

            cost[state] = newCost;

            parent[state] = from;

            open.add(new OpenEntry(state, newCost + heuristic(state)));
        }

        private double heuristic(int state) {
            if (state == goalState)
                return 0;

            var portal = graph.getPortal(state / 2);

            return distance(portal.midX(), portal.midZ(), goalX, goalZ);
        }
    
        private int exitState(NavPortal portal, PatchRef patch) {
            return portal.id() * 2 + (portal.from().equals(patch) ? 1 : 0);
        }
    
        private NavCorridor reconstruct() {
            var crossings = new ArrayList<PortalCrossing>();

            var state = parent[goalState];

            while (state != -1) {
                crossings.add(new PortalCrossing(graph.getPortal(state / 2), state % 2 == 1));

                state = parent[state];
            }

            Collections.reverse(crossings);

            return new NavCorridor(crossings, cost[goalState]);
        }
    }

    private record OpenEntry(int state, double priority) {}
}
