package com.mantodea.xteamy.ruleset.rules.action;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.action.ActionExecutor;
import com.mantodea.minecrpg.engine.runtime.ActionCounts;
import com.mantodea.minecrpg.engine.runtime.ResourcePool;

import net.minecraft.resources.ResourceLocation;

class ActionExecutorTest {
    @Test
    void consumesActionCountsAndResourcesAtomically() {
        var fire = id("fire");

        var costs = new HashMap<ResourceLocation, Integer>();

        costs.put(fire, 2);

        var action = new XTeamYActionDefinition(id("fireball"), 1, 0, costs);

        var counts = new ActionCounts(1, 1);

        var pools = new HashMap<ResourceLocation, ResourcePool>();

        pools.put(fire, new ResourcePool(3, 5));

        assertTrue(ActionExecutor.execute(action.cost(), counts, pools));

        assertEquals(0, counts.majorActions());

        assertEquals(1.0, pools.get(fire).current());

        assertFalse(ActionExecutor.execute(action.cost(), counts, pools));

        assertEquals(0, counts.majorActions());

        assertEquals(1.0, pools.get(fire).current());
    }

    @Test
    void doesNotConsumeActionsWhenResourcesAreInsufficient() {
        var fire = id("fire");

        var costs = new HashMap<ResourceLocation, Integer>();

        costs.put(fire, 5);

        var action = new XTeamYActionDefinition(id("fireball"), 1, 0, costs);

        var counts = new ActionCounts(1, 1);

        var pools = new HashMap<ResourceLocation, ResourcePool>();

        pools.put(fire, new ResourcePool(3, 5));

        assertFalse(ActionExecutor.canExecute(action.cost(), counts, pools));

        assertFalse(ActionExecutor.execute(action.cost(), counts, pools));

        assertEquals(1, counts.majorActions());

        assertEquals(3.0, pools.get(fire).current());
    }

    @Test
    void registersActionsAndRejectsDuplicates() {
        var registry = new XTeamYActionRegistry();

        var action = new XTeamYActionDefinition(id("attack"), 1, 0, new HashMap<>());

        registry.register(action);

        assertTrue(registry.contains(id("attack")));

        assertEquals(action, registry.getOrThrow(id("attack")));

        assertThrows(IllegalArgumentException.class, () -> registry.register(action));
    }

    private ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("minecrpg", path);
    }
}
