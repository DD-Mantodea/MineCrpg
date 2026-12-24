package com.mantodea.minecrpg.engine.npc;

import java.util.UUID;

import com.mantodea.minecrpg.common.Localization;
import com.mantodea.minecrpg.engine.ai.NpcAiRegistry;
import com.mantodea.minecrpg.engine.ai.NpcAiScheduler;
import com.mantodea.minecrpg.engine.ai.NpcMind;
import com.mantodea.minecrpg.engine.ai.combat.NpcCombatAi;
import com.mantodea.minecrpg.engine.ai.combat.script.LuaAiStateStore;
import com.mantodea.minecrpg.engine.script.ScriptEntityRegistry;
import com.mantodea.minecrpg.engine.script.ScriptStateStore;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

public final class NpcEntity extends PathfinderMob {
    private ResourceLocation npcTypeId;

    private UUID rootTemplateGuid;

    private NpcMind aiMind;

    public NpcEntity(EntityType<? extends NpcEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ResourceLocation getNpcTypeId() {
        return npcTypeId;
    }

    public UUID getRootTemplateGuid() {
        return rootTemplateGuid;
    }

    public void setRootTemplateGuid(UUID rootTemplateGuid) {
        this.rootTemplateGuid = rootTemplateGuid;
        ScriptEntityRegistry.register(
            getUUID(),
            rootTemplateGuid,
            level() instanceof net.minecraft.server.level.ServerLevel serverLevel ? serverLevel : null
        );
    }

    public NpcType getNpcType() {
        var type = npcTypeId == null ? null : NpcTypes.get(npcTypeId);
        return type == null ? NpcTypes.fallback() : type;
    }

    public void setNpcTypeId(ResourceLocation id) {
        if (id != null) {
            this.npcTypeId = id;
            this.aiMind = null;
        }
    }

    public void setNpcType(NpcType npcType) {
        if (npcType != null) {
            this.npcTypeId = npcType.id();
            this.aiMind = null;
        }
    }

    public NpcMind getAiMind() {
        if (aiMind == null) {
            var profileId = getNpcType().aiProfileId();

            aiMind = new NpcMind(this, profileId == null ? null : NpcAiRegistry.get(profileId));
        }

        return aiMind;
    }

    public NpcCombatAi getCombatAi() {
        return getAiMind().getCombatAi();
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

        if (rootTemplateGuid != null)
            tag.putString("RootTemplateGuid", rootTemplateGuid.toString());

        LuaAiStateStore.write(getUUID(), tag);

        var scriptState = ScriptStateStore.copy(getUUID());
        if (!scriptState.isEmpty())
            tag.put("ScriptState", scriptState);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("NpcType")) {
            var id = ResourceLocation.tryParse(tag.getString("NpcType"));

            if (id != null)
                npcTypeId = id;
        }

        if (tag.contains("RootTemplateGuid")) {
            try {
                setRootTemplateGuid(UUID.fromString(tag.getString("RootTemplateGuid")));
            } catch (IllegalArgumentException exception) {
                rootTemplateGuid = null;
            }
        }

        LuaAiStateStore.read(getUUID(), tag);

        if (tag.contains("ScriptState", CompoundTag.TAG_COMPOUND))
            ScriptStateStore.restore(getUUID(), tag.getCompound("ScriptState"));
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
        if (level() instanceof ServerLevel serverLevel)
            NpcAiScheduler.tick(serverLevel, this);
    }

    @Override
    public void checkDespawn() {
    }

    @Override
    public boolean isPushable() {
        return false;
    }
}
