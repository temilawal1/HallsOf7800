package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class SearchCommandTest {

    @Test
    void searchFindsAdjacentSecretDoorAndHiddenTrapTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position door = new Position(2, 1);
        Position trapPosition = new Position(1, 2);
        game.floor().setTerrain(door, Terrain.SECRET_DOOR);
        Trap trap = new Trap(Trap.Type.SNARE, true);
        game.contents().addTrap(trapPosition, trap);
        game.setRng(RandomStream.EFFECTS, alwaysLowestValue());

        CommandResult result = new SearchCommand().execute(game);

        assertTrue(result.performed());
        assertEquals(0, game.turn());
        assertEquals(GameRules.NORMAL_ACTION_COST, result.timeCost());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(door));
        assertFalse(trap.isHidden());
        assertNull(result.message());
        assertEquals("F", new SearchCommand().encode());
    }

    @Test
    void emptySearchConsumesAnActionAndExplainsNoFindingsTest() {
        GameSession game = EngineTestFixtures.newGame();

        CommandResult result = new SearchCommand().execute(game);

        assertTrue(result.performed());
        assertTrue(result.message().contains("find nothing"));
        assertEquals(0, game.turn());
    }

    private static Rng alwaysLowestValue() {
        return new Rng() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public int nextInt(int bound) {
                return 0;
            }

            @Override
            public double nextDouble() {
                return 0;
            }
        };
    }
}
