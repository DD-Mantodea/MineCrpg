package com.mantodea.minecrpg.client.ui.hud;

/**
 * A control-local hover feedback attached to the control rectangle. The
 * overlay computes the final screen position, so individual controls do not
 * duplicate text size/clamping math.
 */
public record HoverHint(
    String text,
    int controlLeft,
    int controlTop,
    int controlWidth,
    int controlHeight,
    Placement placement
) {
    public enum Placement {
        ABOVE,
        BELOW,
        LEFT,
        RIGHT,
        TOP_RIGHT
    }

    public HoverHint(
        String text,
        int controlLeft,
        int controlTop,
        int controlWidth,
        int controlHeight
    ) {
        this(text, controlLeft, controlTop, controlWidth, controlHeight, Placement.ABOVE);
    }
}
