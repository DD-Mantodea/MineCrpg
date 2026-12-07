package com.mantodea.minecrpg.movement.navigation;

import java.util.ArrayList;
import java.util.List;

public record NavigationPath(ArrayList<NavigationNode> nodes, boolean reached, int visitedNodes) {
    public NavigationPath {
        nodes = new ArrayList<NavigationNode>(List.copyOf(nodes));
    }
}
