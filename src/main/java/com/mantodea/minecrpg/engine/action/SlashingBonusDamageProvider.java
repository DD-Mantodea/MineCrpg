package com.mantodea.minecrpg.engine.action;

import java.util.List;

/**
 * Example trait provider: every action whose base damage contains slashing
 * gets an additional 1 slashing damage.
 */
public final class SlashingBonusDamageProvider implements BonusDamageProvider {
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
