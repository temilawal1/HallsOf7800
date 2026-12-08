package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventBusTest {

    @Test
    void publishesEventsInSubscriptionOrderAndUnsubscribesListenersTest() {
        EventBus bus = new EventBus();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener first = received::add;
        GameEventListener second = event -> received.add(
                new GameEvent(event.type(), "second", event.position(), event.depth()));
        bus.subscribe(first);
        bus.subscribe(second);
        GameEvent event = new GameEvent(GameEvent.Type.DOOR_CHANGED, null, new Position(2, 1), 3);

        bus.publish(event);

        assertEquals(List.of(event, new GameEvent(GameEvent.Type.DOOR_CHANGED, "second",
                new Position(2, 1), 3)), received);
        assertEquals(2, bus.listenerCount());
        assertTrue(bus.unsubscribe(first));
        assertTrue(!bus.unsubscribe(first));
        assertEquals(1, bus.listenerCount());
    }

    @Test
    void listenerChangesDuringPublicationTakeEffectOnTheNextEventTest() {
        EventBus bus = new EventBus();
        int[] calls = {0};
        GameEventListener addedDuringPublish = event -> calls[0]++;
        bus.subscribe(event -> bus.subscribe(addedDuringPublish));
        GameEvent event = new GameEvent(GameEvent.Type.MESSAGE, "hello", null, 0);

        bus.publish(event);
        assertEquals(0, calls[0]);
        bus.publish(event);
        assertEquals(1, calls[0]);
    }

    @Test
    void nullListenersAreRejectedTest() {
        EventBus bus = new EventBus();

        assertThrows(NullPointerException.class, () -> bus.subscribe(null));
    }
}
