package com.mantodea.minecrpg.navigation.graph;

import java.util.ArrayList;

public record NavCorridor(ArrayList<PortalCrossing> crossings, double cost) {}
