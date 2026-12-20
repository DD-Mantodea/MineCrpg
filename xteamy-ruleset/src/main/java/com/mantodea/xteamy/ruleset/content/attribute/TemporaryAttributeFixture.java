package com.mantodea.xteamy.ruleset.content.attribute;

import com.mantodea.minecrpg.engine.attribute.AttributeDefinition;
import com.mantodea.minecrpg.engine.attribute.AttributeRegistry;
import com.mantodea.xteamy.ruleset.XTeamYRuleset;

import net.minecraft.resources.ResourceLocation;





public final class TemporaryAttributeFixture {
    private TemporaryAttributeFixture() {}

    public static void register() {
        AttributeRegistry.register(AttributeDefinition.builder(
            ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "test_attribute")
        )
            .nameKey("xteamy_ruleset.attribute.test_attribute.name")
            .descriptionKey("xteamy_ruleset.attribute.test_attribute.description")
            .defaultValue(10.0)
            .range(0.0, 100.0)
            .syncable(true)
            .build());
    }
}
