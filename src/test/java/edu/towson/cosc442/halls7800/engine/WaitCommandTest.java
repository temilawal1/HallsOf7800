package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaitCommandTest {

    @Test
    void waitingUsesNormalActionCostAndRecordsTheWaitTokenTest() {
        GameSession game = EngineTestFixtures.newGame();

        CommandResult result = game.submit(new WaitCommand());

        assertTrue(result.performed());
        assertEquals(GameRules.NORMAL_ACTION_COST, result.timeCost());
        assertEquals(1, game.turn());
        assertEquals("W", game.recording().get(0));
        assertEquals("W", new WaitCommand().encode());
    }
}
