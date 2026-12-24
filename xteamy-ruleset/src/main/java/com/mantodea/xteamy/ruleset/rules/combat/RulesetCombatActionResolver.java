package com.mantodea.xteamy.ruleset.rules.combat;

import java.util.List;
import java.util.Optional;

import com.mantodea.minecrpg.engine.ai.combat.CombatActionDescriptor;
import com.mantodea.minecrpg.engine.ai.combat.script.CombatActionBinding;
import com.mantodea.minecrpg.engine.ai.combat.script.CombatActionBindingResolver;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActionDefinition;
import com.mantodea.xteamy.ruleset.rules.action.XTeamYActions;

import net.minecraft.resources.ResourceLocation;

public final class RulesetCombatActionResolver implements CombatActionBindingResolver {
    @Override
    public Optional<CombatActionBinding> resolve(ResourceLocation actionId) {
        var definition = XTeamYActions.REGISTRY.get(actionId).orElse(null);
        if (definition == null)
            return Optional.empty();

        try {
            var resolved = XTeamYActions.REGISTRY.resolve(actionId);
            var descriptor = new CombatActionDescriptor(
                definition.id(),
                resolved.range(),
                resolved.targeting(),
                resolved.hitTick(),
                resolved.animation()
            );
            return Optional.of(new CombatActionBinding(
                descriptor,
                new RulesetCombatActionRuntime(definition, resolved, descriptor)
            ));
        } catch (RuntimeException exception) {
            return Optional.empty();
        }
    }

    @Override
    public List<ResourceLocation> actionIds() {
        return XTeamYActions.REGISTRY.actionIds();
    }
}
