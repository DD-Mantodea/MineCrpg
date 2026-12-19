package com.mantodea.minecrpg.engine.npc;

public enum NpcAnimationMode {
    /** Apply the vanilla entity type's model/animation pack through EMF. */
    VANILLA_MOB,
    /** Use Better Combat's humanoid weapon animation set (via Player Animator). */
    BETTER_COMBAT,
    /** Use a project-provided Player Animator animation. */
    CUSTOM
}
