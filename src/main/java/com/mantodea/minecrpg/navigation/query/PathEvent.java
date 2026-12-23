package com.mantodea.minecrpg.navigation.query;

import static com.mantodea.minecrpg.navigation.geometry.NavigationGeometry.NavPoint;

public record PathEvent(PathEventType type, int objectId, NavPoint position) {}

