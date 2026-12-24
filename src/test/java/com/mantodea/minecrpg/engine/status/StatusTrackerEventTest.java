package com.mantodea.minecrpg.engine.status;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class StatusTrackerEventTest {
    @Test
    void notifiesAddedAndExpiredStatuses() {
        var tracker = new StatusTracker();
        var events = new ArrayList<String>();

        tracker.setListener(new StatusTracker.Listener() {
            @Override
            public void onAdded(String statusId, StatusState state) {
                events.add("added:" + statusId);
            }

            @Override
            public void onRemoved(String statusId, StatusState state) {
                events.add("removed:" + statusId);
            }

            @Override
            public void onExpired(String statusId, StatusState state) {
                events.add("expired:" + statusId);
            }
        });

        tracker.put(new StatusState("burn", StatusDuration.ROUNDS, 1, 1));
        tracker.tickRoundStart();

        assertEquals(List.of("added:burn", "expired:burn"), events);
    }
}
