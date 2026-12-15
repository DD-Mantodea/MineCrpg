package com.mantodea.minecrpg.navigation.query;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

public record PathEvent(PathEventType type, int objectId, NavPoint position) {}
