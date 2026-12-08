package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class MoveCommandTest {

    @Test
    void waterMovementAddsWadingCostAndMovesThePlayerTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position destination = new Position(2, 1);
        game.floor().setTerrain(destination, Terrain.WATER);

        CommandResult result = game.submit(new MoveCommand(Direction.EAST));

        assertTrue(result.performed());
        assertEquals(destination, game.player().position());
        assertEquals(GameRules.NORMAL_ACTION_COST + GameRules.WATER_EXTRA_COST, result.timeCost());
    }

    @Test
    void diagonalMovementCannotCutSolidCornersTest() {
        GameSession game = EngineTestFixtures.newGame();
        game.floor().setTerrain(new Position(2, 1), Terrain.WALL);

        CommandResult result = new MoveCommand(Direction.SOUTH_EAST).execute(game);

        assertFalse(result.performed());
        assertEquals(new Position(1, 1), game.player().position());
        assertTrue(result.message().contains("squeeze through diagonally"));
    }

    @Test
    void walkingIntoSleepingMonsterAttacksInsteadOfMovingIntoItsTileTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position enemyPosition = new Position(2, 1);
        game.player().setWeapon(null);
        Monster monster = EngineTestFixtures.addMonster(game, MonsterType.TRAINING_DUMMY, enemyPosition, true);

        CommandResult result = new MoveCommand(Direction.EAST).execute(game);

        assertTrue(result.performed());
        assertEquals(new Position(1, 1), game.player().position());
        assertEquals(Monster.State.HUNTING, monster.state());
    }

    @Test
    void nullDirectionIsRejectedAndDirectionIsEncodedTest() {
        assertThrows(NullPointerException.class, () -> new MoveCommand(null));
        assertEquals("M:SOUTH_WEST", new MoveCommand(Direction.SOUTH_WEST).encode());
    }
}
