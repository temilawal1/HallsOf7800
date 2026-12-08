package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.world.Position;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class GameEventTest {

    @Test
    void eventComponentsReachTheRegisteredListenerUnchangedTest() {
        EventBus bus = new EventBus();
        AtomicReference<GameEvent> received = new AtomicReference<>();
        GameEventListener listener = received::set;
        GameEvent expected = new GameEvent(GameEvent.Type.PLAYER_MOVED, null, new Position(3, 4), 2);
        bus.subscribe(listener);

        bus.publish(expected);

        assertEquals(expected, received.get());
        assertEquals(GameEvent.Type.PLAYER_MOVED, received.get().type());
        assertNull(received.get().message());
        assertEquals(new Position(3, 4), received.get().position());
        assertEquals(2, received.get().depth());
    }
}
