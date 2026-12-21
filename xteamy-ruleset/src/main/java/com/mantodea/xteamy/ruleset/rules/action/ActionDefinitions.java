package com.mantodea.xteamy.ruleset.rules.action;

import java.util.HashMap;
import java.util.List;

import com.mantodea.minecrpg.common.ModInfo;
import com.mantodea.xteamy.ruleset.rules.action.ActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.ActionRegistry;
import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;

import net.minecraft.resources.ResourceLocation;




public final class ActionDefinitions {
    public static final ResourceLocation BASE_MELEE_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "base_melee_attack");

    public static final ResourceLocation UNARMED_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "unarmed_attack");

    public static final ResourceLocation CLAW_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "claw_attack");

    public static final ResourceLocation SWORD_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "sword_attack");

    public static final ResourceLocation NORMAL_ATTACK_ID =
        ResourceLocation.fromNamespaceAndPath(ModInfo.MODID, "normal_attack");

    private ActionDefinitions() {}

    public static ActionDefinition baseMeleeAttack() {
        return new ActionDefinition(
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

    public static ActionDefinition unarmedAttack() {
        return new ActionDefinition(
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

    public static ActionDefinition clawAttack() {
        return new ActionDefinition(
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

    public static ActionDefinition swordAttack() {
        return new ActionDefinition(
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

    public static ActionDefinition normalAttack() {
        return new ActionDefinition(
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

    public static void register(ActionRegistry registry) {
        registry.register(baseMeleeAttack());
        registry.register(unarmedAttack(), NormalAttackHandler::execute);
        registry.register(clawAttack(), NormalAttackHandler::execute);
        registry.register(swordAttack(), NormalAttackHandler::execute);
        registry.register(normalAttack(), NormalAttackHandler::execute);
    }
}
