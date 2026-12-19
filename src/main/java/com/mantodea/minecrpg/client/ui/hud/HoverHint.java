package com.mantodea.minecrpg.client.ui.hud;

import com.mantodea.minecrpg.client.input.HoverCursor;

/**
 * A control-local hover feedback. Each control decides whether it has text,
 * where the text is anchored, and which cursor represents its state.
 */
public record HoverHint(
    String text,
    int anchorX,
    int anchorY,
    HoverCursor cursor
) {}
