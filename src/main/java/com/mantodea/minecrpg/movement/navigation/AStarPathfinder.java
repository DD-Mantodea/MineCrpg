package com.mantodea.minecrpg.movement.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.PriorityQueue;

import com.mantodea.minecrpg.movement.GroundDetector;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.phys.Vec3;

public final class AStarPathfinder {
    private final GroundDetector groundDetector;

    private final NavigationNeighborGenerator neighborGenerator;

    private static final double GOAL_TOLERANCE = 0.25;
    private static final double EPSILON = 1.0E-7;

    public AStarPathfinder(GroundDetector groundDetector) {
        if (groundDetector == null)
            throw new IllegalArgumentException("Ground detector cannot be null");
        
        this.groundDetector = groundDetector;

        this.neighborGenerator = new NavigationNeighborGenerator(groundDetector);
    }

    public NavigationPath findPath(CollisionGetter level, Vec3 start, Vec3 target, NavigationSettings settings) {
        if (level == null || start == null || target == null || settings == null)
            throw new IllegalArgumentException("Navigation input cannot be null");

        if (!Double.isFinite(start.x)
            || !Double.isFinite(start.y)
            || !Double.isFinite(start.z)
            || !Double.isFinite(target.x)
            || !Double.isFinite(target.y)
            || !Double.isFinite(target.z)
        )
            throw new IllegalArgumentException("Navigation positions must be finite");

        var startSupports = groundDetector.findSupports(level, start, settings.halfWidth(), settings.halfDepth(), 0, 0);

        var startSupported = false;

        for (var support : startSupports) 
            if (support.supportRatio() + EPSILON >= settings.minSupportRatio()) {
                startSupported = true;

                break;
            }

        var startNode = new NavigationNode(start);

        if (!startSupported || !groundDetector.canOccupy(level, target, settings.halfWidth(), settings.height(), settings.halfDepth())) {
            var nodes = new ArrayList<NavigationNode>();

            nodes.add(startNode);

            return new NavigationPath(nodes, new ArrayList<>(), false, 0);
        }

        var openSet = new PriorityQueue<SearchEntry>(
            Comparator.comparingDouble(SearchEntry::estimatedTotalCost)
            .thenComparingDouble(SearchEntry::estimatedRemainingCost)
        );

        var bestCosts = new HashMap<NavigationNode, Double>();
        var cameFrom = new HashMap<NavigationNode, NavigationEdge>();

        var searchRadius = Math.max(1.5, Math.hypot(0.5 + settings.halfWidth(), 0.5 + settings.halfDepth()));

        var startHeuristic = heuristic(startNode, target);

        openSet.add(
            new SearchEntry(startNode, 0, startHeuristic, startHeuristic)
        );

        bestCosts.put(startNode, 0.0);

        var bestNode = startNode;
        var bestDistance = startHeuristic;
        var visitedNodes = 0;

        while (!openSet.isEmpty() && visitedNodes < settings.maxVisitedNodes()) {
            var entry = openSet.poll();
            var current = entry.node();

            var knownCost = bestCosts.get(current);

            if (knownCost == null || entry.cost() > knownCost + EPSILON)
                continue;

            visitedNodes++;

            var currentDistance = heuristic(current, target);

            if (currentDistance < bestDistance) {
                bestDistance = currentDistance;

                bestNode = current;
            }

            if (currentDistance <= GOAL_TOLERANCE)
                return reconstructPath(startNode, current, cameFrom, true, visitedNodes);

            var dx = target.x - current.x();
            var dz = target.z - current.z();
            var horizontalDistance = Math.sqrt(dx * dx + dz * dz);

            var localTarget = horizontalDistance <= searchRadius
                ? target
                : new Vec3(
                    current.x() + dx / horizontalDistance * searchRadius,
                    target.y,
                    current.z() + dz / horizontalDistance * searchRadius
                );
            
            var neighbors = neighborGenerator.generateNeighbors(level, current, localTarget, settings, searchRadius);

            for (var edge : neighbors) {
                var neighbor = edge.to();
                var tentativeCost = knownCost + edge.cost();

                var previousCost = bestCosts.getOrDefault(neighbor, Double.POSITIVE_INFINITY);

                if (tentativeCost + EPSILON >= previousCost)
                    continue;

                bestCosts.put(neighbor, tentativeCost);
                cameFrom.put(neighbor, edge);

                var remainingCost = heuristic(neighbor, target);

                openSet.add(
                    new SearchEntry(neighbor, tentativeCost, tentativeCost + remainingCost, remainingCost)
                );
            }
        }

        return reconstructPath(startNode, bestNode, cameFrom, false, visitedNodes);
    }

    private NavigationPath reconstructPath(NavigationNode start, NavigationNode end, HashMap<NavigationNode, NavigationEdge> cameFrom, boolean reached, int visitedNodes) {
        var nodes = new ArrayList<NavigationNode>();
        var edges = new ArrayList<NavigationEdge>();

        var current = end;

        nodes.add(current);

        while (!current.equals(start)) {
            var edge = cameFrom.get(current);

            if (edge == null)
                throw new IllegalStateException("Path predecessor is missing");

            edges.add(edge);

            current = edge.from();
            nodes.add(current);
        }

        Collections.reverse(nodes);
        Collections.reverse(edges);

        return new NavigationPath(nodes, edges, reached, visitedNodes);
    }

    private double heuristic(NavigationNode node, Vec3 target) {
        return Math.max(0, node.position().distanceTo(target) - GOAL_TOLERANCE);
    }

    private record SearchEntry(NavigationNode node, double cost, double estimatedTotalCost, double estimatedRemainingCost) {}
}
