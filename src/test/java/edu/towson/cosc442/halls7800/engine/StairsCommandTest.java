package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class StairsCommandTest {

    @Test
    void descentIsBlockedUntilGuardianIsDefeatedTest() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Guardian floor",
                        "########",
                        "#@.>...#",
                        "#......#",
                        "########")
                .add("Below",
                        "#####",
                        "#<..#",
                        "#####");
        GameSession game = new GameSession(1L, source, "Tester");
        game.submit(new MoveCommand(Direction.EAST));
        game.submit(new MoveCommand(Direction.EAST));
        Monster guardian = new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(5, 2), false);
        game.addMonster(guardian);

        CommandResult blocked = game.submit(StairsCommand.descend());

        assertFalse(blocked.performed());
        assertTrue(blocked.message().contains("must be defeated first"));
        assertEquals(0, game.depth());

        game.killMonster(guardian, null);
        CommandResult descended = game.submit(StairsCommand.descend());

        assertTrue(descended.performed());
        assertEquals(1, game.depth());
    }

    @Test
    void descendingWhereNoDownStairsExistIsRejectedTest() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");

        CommandResult result = game.submit(StairsCommand.descend());

        assertFalse(result.performed());
        assertTrue(result.message().contains("no staircase leading down"));
    }

    @Test
    void ascendingWhereNoUpStairsExistIsRejectedTest() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");

        CommandResult result = game.submit(StairsCommand.ascend());

        assertFalse(result.performed());
        assertTrue(result.message().contains("no staircase leading up"));
    }

    @Test
    void leavingAtriumWithoutDiplomaIsRejectedTest() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub", "#####", "#@<.#", "#####");
        GameSession game = new GameSession(1L, source, "Tester");
        game.submit(new MoveCommand(Direction.EAST));

        CommandResult result = game.submit(StairsCommand.ascend());

        assertFalse(result.performed());
        assertTrue(result.message().contains("without the Diploma"));
        assertEquals(1, game.turn());
    }
}
