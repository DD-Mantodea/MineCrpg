package com.mantodea.minecrpg.engine.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import com.mantodea.minecrpg.engine.turn.TurnGroup;
import com.mantodea.minecrpg.engine.turn.TurnGroupMode;
import com.mantodea.minecrpg.engine.turn.TurnParticipantState;
import com.mantodea.minecrpg.engine.turn.TurnSession;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;

class RuleEventBusTest {
    @Test
    void invokesListenersInNeoForgePriorityOrder() {
        IEventBus bus = BusBuilder.builder().build();
        var order = new ArrayList<String>();

        bus.addListener(EventPriority.NORMAL, RuleEvents.TurnStarted.class, event -> order.add("normal"));
        bus.addListener(EventPriority.HIGH, RuleEvents.TurnStarted.class, event -> order.add("high"));

        bus.post(new RuleEvents.TurnStarted("actor", 1));

        assertEquals(List.of("high", "normal"), order);
    }

    @Test
    void cancelsActionStartedAndStopsLowerPriorityListeners() {
        IEventBus bus = BusBuilder.builder().build();
        var lowerCalls = new AtomicInteger();

        bus.addListener(EventPriority.HIGHEST, RuleEvents.ActionStarted.class, event -> event.setCanceled(true));
        bus.addListener(EventPriority.NORMAL, RuleEvents.ActionStarted.class, event -> lowerCalls.incrementAndGet());

        var event = bus.post(new RuleEvents.ActionStarted(
            "actor",
            ResourceLocation.fromNamespaceAndPath("minecrpg", "test_action"),
            "target"
        ));

        assertTrue(event.isCanceled());
        assertEquals(0, lowerCalls.get());
    }

    @Test
    void unregistersConsumerListener() {
        IEventBus bus = BusBuilder.builder().build();
        var calls = new AtomicInteger();
        Consumer<RuleEvents.TurnStarted> handler = event -> calls.incrementAndGet();

        bus.addListener(RuleEvents.TurnStarted.class, handler);
        bus.unregister(handler);
        bus.post(new RuleEvents.TurnStarted("actor", 1));

        assertEquals(0, calls.get());
    }

    @Test
    void turnSessionPostsStartAndEndEvents() {
        var participant = new TurnParticipantState("actor", 6.0, 1, 0);
        var session = new TurnSession<TurnParticipantState>(
            "turn_test",
            List.of(new TurnGroup("group", TurnGroupMode.SINGLE, List.of("actor"))),
            Map.of("actor", participant)
        );
        var events = new ArrayList<String>();

        session.events().addListener(RuleEvents.TurnStarted.class, event -> events.add("started"));
        session.events().addListener(RuleEvents.TurnEnded.class, event -> events.add("ended"));

        session.start();
        session.endTurn(participant);

        assertEquals(List.of("started", "ended", "started"), events);
    }
}
