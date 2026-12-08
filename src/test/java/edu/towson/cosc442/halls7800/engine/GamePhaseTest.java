package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GamePhaseTest {

    @Test
    void victoryAndDeathAreTerminalAndCannotBeSetAsPlayingTest() {
        GameSession victory = EngineTestFixtures.newGame();
        victory.endGame(GamePhase.VICTORY, "You escaped.");
        assertEquals(GamePhase.VICTORY, victory.phase());
        assertFalse(victory.submit(new WaitCommand()).performed());

        GameSession dead = EngineTestFixtures.newGame();
        dead.endGame(GamePhase.DEAD, "You fell.");
        assertEquals(GamePhase.DEAD, dead.phase());
        assertTrue(dead.submit(new WaitCommand()).message().contains("run is over"));
        assertThrows(IllegalArgumentException.class, () -> dead.endGame(GamePhase.PLAYING, "Continue"));
    }
}
