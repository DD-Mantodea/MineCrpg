package com.mantodea.minecrpg.engine.npc;

import com.mantodea.minecrpg.common.Localization;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public final class NpcEntity extends PathfinderMob {
    private ResourceLocation npcTypeId;

    public NpcEntity(EntityType<? extends NpcEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ResourceLocation getNpcTypeId() {
        return npcTypeId;
    }

    public NpcType getNpcType() {
        var type = npcTypeId == null ? null : NpcTypes.get(npcTypeId);
        return type == null ? NpcTypes.fallback() : type;
    }

    public void setNpcTypeId(ResourceLocation id) {
        if (id != null)
            this.npcTypeId = id;
    }

    public void setNpcType(NpcType npcType) {
        if (npcType != null)
            this.npcTypeId = npcType.id();
    }

    public String combatDisplayName(boolean dying) {
        var name = Localization.string(getNpcType().displayName());
        return dying
            ? Localization.string("minecrpg.npc.down", name)
            : name;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (npcTypeId != null)
            tag.putString("NpcType", npcTypeId.toString());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("NpcType")) {
            var id = ResourceLocation.tryParse(tag.getString("NpcType"));

            if (id != null)
                npcTypeId = id;
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 10.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0)
            .add(Attributes.ATTACK_DAMAGE, 0.0);
    }

    @Override
    protected void registerGoals() {
    }

    @Override
    protected void customServerAiStep() {
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
