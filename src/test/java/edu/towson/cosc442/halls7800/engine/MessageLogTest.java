package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class MessageLogTest {

    @Test
    void repeatsOnTheSameTurnIncrementRatherThanAddingEntriesTest() {
        MessageLog log = new MessageLog(3);

        log.add(4, "Door opens.");
        log.add(4, "Door opens.");
        log.add(5, "Door opens.");

        assertEquals(2, log.size());
        assertEquals("Door opens. (x2)", log.all().get(0).display());
        assertEquals("Door opens.", log.all().get(1).display());
    }

    @Test
    void capacityAndRecentWindowKeepTheNewestMessagesTest() {
        MessageLog log = new MessageLog(2);
        log.add(1, "First");
        log.add(2, "Second");
        log.add(3, "Third");

        assertEquals(List.of("Second", "Third"), log.recent(5).stream().map(MessageLog.Entry::text).toList());
        assertEquals(List.of("Third"), log.recent(1).stream().map(MessageLog.Entry::text).toList());
        assertEquals(List.of(), log.recent(0));
        assertEquals("Third", log.lastText());
    }

    @Test
    void ignoresBlankMessagesAndRequiresPositiveCapacityTest() {
        MessageLog log = new MessageLog(1);
        log.add(0, null);
        log.add(0, "  ");

        assertEquals(0, log.size());
        assertNull(log.lastText());
        assertThrows(IllegalArgumentException.class, () -> new MessageLog(0));
    }
}
