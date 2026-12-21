package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;

import com.mantodea.xteamy.ruleset.XTeamYRuleset;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionRegistry;
import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;

import net.minecraft.resources.ResourceLocation;




public final class XTeamYActionDefinitions {
    public static final ResourceLocation BASE_MELEE_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "base_melee_attack");

    public static final ResourceLocation UNARMED_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "unarmed_attack");

    public static final ResourceLocation CLAW_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "claw_attack");

    public static final ResourceLocation SWORD_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "sword_attack");

    public static final ResourceLocation NORMAL_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(XTeamYRuleset.MODID, "normal_attack");

    private XTeamYActionDefinitions() {}

    public static XTeamYActionDefinition baseMeleeAttack() {
        return new XTeamYActionDefinition(
            BASE_MELEE_ATTACK_ID,
            1,
            0,
            new HashMap<>(),
            null,
            "minecrpg:textures/gui/actions/icons/unarmed_attack.png",
            ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right"),
            1.5,
            "normal_attack",
            List.of(new DamageComponent(1, "physical", "base")),
            8
        );
    }

    public static XTeamYActionDefinition unarmedAttack() {
        return new XTeamYActionDefinition(
            UNARMED_ATTACK_ID,
            1,
            0,
            new HashMap<>(),
            BASE_MELEE_ATTACK_ID,
            "minecrpg:textures/gui/actions/icons/unarmed_attack.png",
            ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_punch"),
            1.5,
            null,
            List.of(new DamageComponent(1, "bludgeoning", "unarmed")),
            15
        );
    }

    public static XTeamYActionDefinition clawAttack() {
        return new XTeamYActionDefinition(
            CLAW_ATTACK_ID,
            1,
            0,
            new HashMap<>(),
            BASE_MELEE_ATTACK_ID,
            "minecrpg:textures/gui/actions/icons/unarmed_attack.png",
            ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_punch"),
            1.5,
            null,
            List.of(new DamageComponent(1, "slashing", "claw"))
        );
    }

    public static XTeamYActionDefinition swordAttack() {
        return new XTeamYActionDefinition(
            SWORD_ATTACK_ID,
            1,
            0,
            new HashMap<>(),
            BASE_MELEE_ATTACK_ID,
            "minecrpg:textures/gui/actions/icons/unarmed_attack.png",
            ResourceLocation.fromNamespaceAndPath("bettercombat", "one_handed_slash_horizontal_right"),
            1.5,
            null,
            List.of(new DamageComponent(1, "slashing", "weapon"))
        );
    }

    public static XTeamYActionDefinition normalAttack() {
        return new XTeamYActionDefinition(
            NORMAL_ATTACK_ID,
            1,
            0,
            new HashMap<>(),
            BASE_MELEE_ATTACK_ID,
            null,
            null,
            Double.NaN,
            null
        );
    }

    public static void register(XTeamYActionRegistry registry) {
        registry.register(baseMeleeAttack());
        registry.register(unarmedAttack(), NormalAttackHandler::execute);
        registry.register(clawAttack(), NormalAttackHandler::execute);
        registry.register(swordAttack(), NormalAttackHandler::execute);
        registry.register(normalAttack(), NormalAttackHandler::execute);
    }
}
