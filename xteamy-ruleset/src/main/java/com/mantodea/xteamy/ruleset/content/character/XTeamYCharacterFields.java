package com.mantodea.xteamy.ruleset.content.character;

import com.mantodea.minecrpg.engine.attribute.AttributeDefinition;
import com.mantodea.minecrpg.engine.attribute.AttributeRegistry;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataAccess;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataDefinition;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataRegistry;
import com.mantodea.minecrpg.engine.characterdata.CharacterDataType;
import com.mantodea.minecrpg.engine.derived.DerivedStatDefinition;
import com.mantodea.minecrpg.engine.derived.DerivedStatRegistry;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = XTeamYRuleset.MODID)
public final class XTeamYCharacterFields {
    public static final ResourceLocation BODY = id("body");

    public static final ResourceLocation AGILITY = id("agility");

    public static final ResourceLocation MIND = id("mind");

    public static final ResourceLocation WILL = id("will");

    public static final ResourceLocation RACE = id("race");

    public static final ResourceLocation LEVEL = id("level");

    public static final ResourceLocation NAME = id("name");

    public static final ResourceLocation DEFENSE = id("defense");

    public static final ResourceLocation MAX_HP = id("max_hp");

    private XTeamYCharacterFields() {}

    public static void register() {
        AttributeRegistry.register(AttributeDefinition.builder(BODY)
            .nameKey("xteamy_ruleset.attribute.body.name")
            .descriptionKey("xteamy_ruleset.attribute.body.description")
            .defaultValue(4.0)
            .range(0.0, 100.0)
            .syncable(true)
            .build());

        AttributeRegistry.register(AttributeDefinition.builder(AGILITY)
            .nameKey("xteamy_ruleset.attribute.agility.name")
            .descriptionKey("xteamy_ruleset.attribute.agility.description")
            .defaultValue(3.0)
            .range(0.0, 100.0)
            .syncable(true)
            .build());

        AttributeRegistry.register(AttributeDefinition.builder(MIND)
            .nameKey("xteamy_ruleset.attribute.mind.name")
            .descriptionKey("xteamy_ruleset.attribute.mind.description")
            .defaultValue(3.0)
            .range(0.0, 100.0)
            .syncable(true)
            .build());

        AttributeRegistry.register(AttributeDefinition.builder(WILL)
            .nameKey("xteamy_ruleset.attribute.will.name")
            .descriptionKey("xteamy_ruleset.attribute.will.description")
            .defaultValue(4.0)
            .range(0.0, 100.0)
            .syncable(true)
            .build());

        registerData(RACE, CharacterDataType.TEXT, "xteamy_ruleset:half_elf");
        registerData(LEVEL, CharacterDataType.NUMBER, 3);
        registerData(NAME, CharacterDataType.TEXT, "");
        registerData(DEFENSE, CharacterDataType.NUMBER, 18);

        DerivedStatRegistry.register(new DerivedStatDefinition(
            MAX_HP,
            "xteamy_ruleset.derived.max_hp.name",
            "xteamy_ruleset.derived.max_hp.description",
            context -> 10.0 + (context.getAttribute(BODY) - 3.0) * 2.0
        ));
    }

    private static void registerData(ResourceLocation id, CharacterDataType type, Object defaultValue) {
        CharacterDataRegistry.register(CharacterDataDefinition.builder(id)
            .nameKey("xteamy_ruleset.character_data." + id.getPath() + ".name")
            .descriptionKey("xteamy_ruleset.character_data." + id.getPath() + ".description")
            .type(type)
            .defaultValue(defaultValue)
            .appliesTo(entity -> entity instanceof Player)
            .syncable(true)
            .build());
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player))
            return;

        if (!CharacterDataAccess.has(player, RACE))
            CharacterDataAccess.set(player, RACE, "xteamy_ruleset:half_elf");
        if (!CharacterDataAccess.has(player, LEVEL))
            CharacterDataAccess.set(player, LEVEL, 3.0);
        if (!CharacterDataAccess.has(player, NAME) || CharacterDataAccess.getText(player, NAME).isBlank())
            CharacterDataAccess.set(player, NAME, player.getGameProfile().getName());
        if (!CharacterDataAccess.has(player, DEFENSE))
            CharacterDataAccess.set(player, DEFENSE, 18.0);

        var stepHeight = player.getAttribute(Attributes.STEP_HEIGHT);

        if (stepHeight != null && stepHeight.getBaseValue() < 1.0)
            stepHeight.setBaseValue(1.0);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, path);
    }
}
