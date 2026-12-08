package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CommandTest {

    @Test
    void submittedCommandExecutesAndItsEncodingIsRecordedTest() {
        GameSession game = EngineTestFixtures.newGame();
        Command command = new Command() {
            @Override
            public CommandResult execute(GameSession session) {
                return CommandResult.acted(50, "A custom action.");
            }

            @Override
            public String encode() {
                return "CUSTOM";
            }
        };

        CommandResult result = game.submit(command);

        assertTrue(result.performed());
        assertEquals(50, result.timeCost());
        assertEquals(1, game.turn());
        assertEquals("CUSTOM", game.recording().get(0));
    }
}
