package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class CloseDoorCommandTest {

    private static final Position EAST_DOOR = new Position(2, 1);

    @Test
    void closesSpecifiedOpenDoorAndPublishesChangeTest() {
        GameSession game = EngineTestFixtures.newGame();
        game.floor().setTerrain(EAST_DOOR, Terrain.DOOR_OPEN);
        int[] changedEvents = {0};
        game.events().subscribe(event -> {
            if (event.type() == GameEvent.Type.DOOR_CHANGED && EAST_DOOR.equals(event.position())) {
                changedEvents[0]++;
            }
        });

        CommandResult result = new CloseDoorCommand(Direction.EAST).execute(game);

        assertTrue(result.performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(EAST_DOOR));
        assertEquals(1, changedEvents[0]);
        assertEquals("X:EAST", new CloseDoorCommand(Direction.EAST).encode());
    }

    @Test
    void nearestClosesOnlyAdjacentOpenDoorTest() {
        GameSession game = EngineTestFixtures.newGame();
        game.floor().setTerrain(EAST_DOOR, Terrain.DOOR_OPEN);

        CommandResult result = CloseDoorCommand.nearest().execute(game);

        assertTrue(result.performed());
        assertEquals(Terrain.DOOR_CLOSED, game.floor().terrainAt(EAST_DOOR));
        assertEquals("X:*", CloseDoorCommand.nearest().encode());
    }

    @Test
    void refusesAmbiguousOrOccupiedDoorwaysWithoutChangingTerrainTest() {
        GameSession ambiguous = EngineTestFixtures.newGame();
        ambiguous.floor().setTerrain(EAST_DOOR, Terrain.DOOR_OPEN);
        ambiguous.floor().setTerrain(new Position(1, 2), Terrain.DOOR_OPEN);
        assertFalse(CloseDoorCommand.nearest().execute(ambiguous).performed());
        assertEquals(Terrain.DOOR_OPEN, ambiguous.floor().terrainAt(EAST_DOOR));

        GameSession occupied = EngineTestFixtures.newGame();
        occupied.floor().setTerrain(EAST_DOOR, Terrain.DOOR_OPEN);
        EngineTestFixtures.addMonster(occupied, MonsterType.GIANT_RAT, EAST_DOOR, false);
        CommandResult result = new CloseDoorCommand(Direction.EAST).execute(occupied);

        assertFalse(result.performed());
        assertTrue(result.message().contains("standing in the doorway"));
        assertEquals(Terrain.DOOR_OPEN, occupied.floor().terrainAt(EAST_DOOR));
    }
}
