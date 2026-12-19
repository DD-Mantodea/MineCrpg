package com.mantodea.minecrpg.engine.action;

import java.util.List;

/**
 * Code-defined bonus damage source (weapon effect, equipment effect, trait,
 * status, etc.). Returning an empty list means the provider does not apply.
 */
@FunctionalInterface
public interface BonusDamageProvider {
    List<DamageComponent> bonusDamage(BonusDamageContext context);
}
