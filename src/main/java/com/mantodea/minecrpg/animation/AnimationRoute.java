package com.mantodea.minecrpg.animation;

/**
 * The concrete animation stack selected for one entity animation request.
 */
public enum AnimationRoute {
    /** Vanilla model/animation pack such as Fresh Animations, driven by EMF. */
    EMF_VANILLA,
    /** Player Extension / Touch'n Motion path; no Player Animator layer is added. */
    PLAYER_EXTENSION,
    /** Better Combat's weapon animation stack, backed by Player Animator layers. */
    BETTER_COMBAT,
    /** Project-authored Player Animator keyframe animation. */
    PLAYER_ANIMATOR
}
