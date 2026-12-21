package com.mantodea.xteamy.ruleset.rules.action;

import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;

import java.util.List;





@FunctionalInterface
public interface BonusDamageProvider {
    List<DamageComponent> bonusDamage(BonusDamageContext context);
}
