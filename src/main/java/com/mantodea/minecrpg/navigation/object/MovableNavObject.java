package com.mantodea.minecrpg.navigation.object;

import com.mantodea.minecrpg.navigation.query.NavPoint;

public interface MovableNavObject extends InteractiveNavObject {
    NavPoint position();

    void setPosition(NavPoint position);
}
