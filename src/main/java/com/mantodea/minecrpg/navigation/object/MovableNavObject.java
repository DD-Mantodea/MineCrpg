package com.mantodea.minecrpg.navigation.object;

import com.mantodea.minecrpg.navigation.geometry.NavPoint;

public interface MovableNavObject extends InteractiveNavObject {
    NavPoint position();

    void setPosition(NavPoint position);
}
