package com.mantodea.minecrpg.engine.action;

import com.mantodea.minecrpg.engine.action.area.ActionArea;

public record ActionTargeting(TargetMode mode, RangeType rangeType, ActionArea area) {
    public enum TargetMode {
        SINGLE,
        AREA
    }

    public enum RangeType {
        MELEE,
        RANGED
    }

    public ActionTargeting {
        if (mode == null || rangeType == null)
            throw new IllegalArgumentException("target mode and range type are required");

        if (mode == TargetMode.SINGLE && area != null)
            throw new IllegalArgumentException("single-target actions cannot have an area");

        if (mode == TargetMode.AREA && area == null)
            throw new IllegalArgumentException("area actions need an area definition");
    }

    public static ActionTargeting singleMelee() {
        return new ActionTargeting(TargetMode.SINGLE, RangeType.MELEE, null);
    }

    public static ActionTargeting areaMelee(ActionArea area) {
        return new ActionTargeting(TargetMode.AREA, RangeType.MELEE, area);
    }

    public static ActionTargeting singleRanged() {
        return new ActionTargeting(TargetMode.SINGLE, RangeType.RANGED, null);
    }

    public static ActionTargeting areaRanged(ActionArea area) {
        return new ActionTargeting(TargetMode.AREA, RangeType.RANGED, area);
    }
}
