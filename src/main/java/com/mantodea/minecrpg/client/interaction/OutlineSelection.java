package com.mantodea.minecrpg.client.interaction;

import net.minecraft.world.entity.Entity;





public final class OutlineSelection {
    private static int hoveredEntityId = -1;

    private OutlineSelection() {}

    public static void setHoveredEntityId(int entityId) {
        hoveredEntityId = entityId;
    }

    public static boolean isHovered(Entity entity) {
        return entity != null
            && entity.level().isClientSide
            && hoveredEntityId >= 0
            && entity.getId() == hoveredEntityId;
    }
}
