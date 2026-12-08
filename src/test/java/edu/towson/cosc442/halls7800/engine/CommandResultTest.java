package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandResultTest {

    @Test
    void factoriesPreservePerformedCostAndMessageSemanticsTest() {
        assertEquals(new CommandResult(true, 100, null), CommandResult.acted(100));
        assertEquals(new CommandResult(true, 50, "Done."), CommandResult.acted(50, "Done."));
        assertEquals(new CommandResult(false, 0, "No."), CommandResult.rejected("No."));
    }

    @Test
    void rejectsResultsWithInconsistentTimeCostsTest() {
        assertThrows(IllegalArgumentException.class, () -> new CommandResult(true, 0, null));
        assertThrows(IllegalArgumentException.class, () -> new CommandResult(true, -1, null));
        assertThrows(IllegalArgumentException.class, () -> new CommandResult(false, 1, null));
    }

    @Test
    void validResultComponentsRemainAvailableTest() {
        CommandResult acted = CommandResult.acted(1);
        CommandResult rejected = CommandResult.rejected("blocked");

        assertTrue(acted.performed());
        assertEquals(1, acted.timeCost());
        assertNull(acted.message());
        assertFalse(rejected.performed());
        assertEquals(0, rejected.timeCost());
        assertEquals("blocked", rejected.message());
    }
}
