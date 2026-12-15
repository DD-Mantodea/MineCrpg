package com.mantodea.minecrpg.navigation.query;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

import java.util.ArrayList;

public record Path3D(
    ArrayList<NavPoint> points,
    double length,
    double actionPoints,
    ArrayList<PathEvent> events,
    boolean flying
) {}
