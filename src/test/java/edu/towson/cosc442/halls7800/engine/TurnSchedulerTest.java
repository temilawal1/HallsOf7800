package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class TurnSchedulerTest {

    /** An actor that counts its actions and always spends the same amount of time. */
    private static final class CountingActor extends Actor {
        private final int cost;
        private int actions;

        CountingActor(int cost) {
            this.cost = cost;
        }

        @Override
        protected int act(GameSession session) {
            actions++;
            return cost;
        }
    }

    @Test
    void fasterActorActsMoreOftenTest() {
        GameSession game = new GameSession(1L, new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");
        CountingActor fast = new CountingActor(50);
        CountingActor normal = new CountingActor(100);
        game.scheduler().add(fast, 1);
        game.scheduler().add(normal, 1);

        for (int i = 0; i < 4; i++) {
            game.submit(new WaitCommand());
        }

        assertEquals(8, fast.actions);
        assertEquals(4, normal.actions);
    }

    @Test
    void negativeDelayAndNonPositiveActionCostAreRejectedTest() {
        TurnScheduler scheduler = new TurnScheduler();
        CountingActor actor = new CountingActor(100);

        assertThrows(IllegalArgumentException.class, () -> scheduler.add(actor, -1));
        scheduler.add(actor, 0);
        assertThrows(IllegalArgumentException.class, () -> scheduler.spend(actor, 0));
        assertThrows(IllegalArgumentException.class, () -> scheduler.spend(actor, -5));
    }

    @Test
    void addingTheSameActorTwiceIsRejectedTest() {
        TurnScheduler scheduler = new TurnScheduler();
        CountingActor actor = new CountingActor(100);
        scheduler.add(actor, 0);

        assertThrows(IllegalStateException.class, () -> scheduler.add(actor, 5));
    }

    @Test
    void negativeDelayAndReschedulingUnscheduledActorAreRejectedTest() {
        TurnScheduler scheduler = new TurnScheduler();
        CountingActor actor = new CountingActor(100);

        assertThrows(IllegalArgumentException.class, () -> scheduler.delay(actor, -1));
        assertThrows(IllegalStateException.class, () -> scheduler.reschedule(actor, 10));

        scheduler.add(actor, 0);
        assertTrue(scheduler.contains(actor));
        assertTrue(scheduler.remove(actor));
        assertFalse(scheduler.contains(actor));
        assertFalse(scheduler.remove(actor));
    }

    @Test
    void clearExceptRetainsOnlyTheRequestedActorTest() {
        TurnScheduler scheduler = new TurnScheduler();
        CountingActor keep = new CountingActor(100);
        CountingActor remove = new CountingActor(100);
        scheduler.add(keep, 0);
        scheduler.add(remove, 1);

        scheduler.clearExcept(keep);

        assertTrue(scheduler.contains(keep));
        assertFalse(scheduler.contains(remove));
    }
}
