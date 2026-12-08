package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameRulesTest {

    @Test
    void sessionUsesConfiguredDefaultVisibilityAndMessageCapacityTest() {
        GameSession game = EngineTestFixtures.newGame();

        assertEquals(GameRules.DEFAULT_SIGHT_RADIUS, game.sightRadius());
        for (int i = 0; i <= GameRules.MESSAGE_LOG_CAPACITY; i++) {
            game.message("message-" + i);
        }

        assertEquals(GameRules.MESSAGE_LOG_CAPACITY, game.messages().size());
        assertEquals("message-" + GameRules.MESSAGE_LOG_CAPACITY, game.messages().lastText());
    }
}
