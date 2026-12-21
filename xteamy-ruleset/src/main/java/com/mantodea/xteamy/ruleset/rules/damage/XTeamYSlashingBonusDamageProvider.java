package com.mantodea.xteamy.ruleset.rules.damage;

import java.util.List;

import com.mantodea.xteamy.ruleset.rules.action.BonusDamageContext;
import com.mantodea.xteamy.ruleset.rules.action.BonusDamageProvider;
import com.mantodea.xteamy.ruleset.rules.action.DamageComponent;

public final class XTeamYSlashingBonusDamageProvider implements BonusDamageProvider {
    @Override
    public List<DamageComponent> bonusDamage(BonusDamageContext context) {
        if (context == null || context.baseDamage() == null)
            return List.of();

        var hasSlashing = context.baseDamage().stream()
            .anyMatch(segment -> "slashing".equals(segment.damageType()));

        if (!hasSlashing)
            return List.of();

        return List.of(new DamageComponent(1, "slashing", "trait_slashing"));
    }
}

