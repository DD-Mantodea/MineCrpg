package com.mantodea.minecrpg.engine.action;

import java.util.List;





@FunctionalInterface
public interface BonusDamageProvider {
    List<DamageComponent> bonusDamage(BonusDamageContext context);
}
