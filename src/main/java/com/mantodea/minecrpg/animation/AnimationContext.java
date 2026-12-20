package com.mantodea.minecrpg.animation;





public record AnimationContext(int entityId, int amount) {
    public static AnimationContext empty() {
        return new AnimationContext(-1, 0);
    }
}
