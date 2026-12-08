package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.world.Direction;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class InputMapperTest {

    @Test
    void movementKeysMapToTheirDirectionsTest() {
        assertEquals(Direction.NORTH, InputMapper.directionFor(KeyCode.W));
        assertEquals(Direction.SOUTH, InputMapper.directionFor(KeyCode.DOWN));
        assertEquals(Direction.WEST, InputMapper.directionFor(KeyCode.A));
        assertEquals(Direction.EAST, InputMapper.directionFor(KeyCode.RIGHT));
        assertEquals(Direction.NORTH_WEST, InputMapper.directionFor(KeyCode.Q));
        assertEquals(Direction.NORTH_EAST, InputMapper.directionFor(KeyCode.NUMPAD9));
        assertEquals(Direction.SOUTH_WEST, InputMapper.directionFor(KeyCode.NUMPAD1));
        assertEquals(Direction.SOUTH_EAST, InputMapper.directionFor(KeyCode.C));
    }

    @Test
    void actionKeysCreateTheCorrespondingCommandsTest() {
        assertEquals(new WaitCommand().encode(), InputMapper.fromKey(KeyCode.SPACE).encode());
        assertEquals("X:*", InputMapper.fromKey(KeyCode.X).encode());
        assertEquals(new PickUpCommand().encode(), InputMapper.fromKey(KeyCode.G).encode());
        assertEquals(new SearchCommand().encode(), InputMapper.fromKey(KeyCode.F).encode());
        assertEquals(StairsCommand.descend().encode(), InputMapper.fromKey(KeyCode.PAGE_DOWN).encode());
        assertEquals(StairsCommand.ascend().encode(), InputMapper.fromKey(KeyCode.PAGE_UP).encode());
    }

    @Test
    void typedStairSymbolsMapCorrectlyAndUnsupportedInputHasNoActionTest() {
        assertEquals(StairsCommand.descend().encode(), InputMapper.fromTyped(">").encode());
        assertEquals(StairsCommand.ascend().encode(), InputMapper.fromTyped("<").encode());
        assertNull(InputMapper.fromTyped("x"));
        assertNull(InputMapper.fromKey(KeyCode.ESCAPE));
        assertNull(InputMapper.directionFor(KeyCode.ESCAPE));
    }
}
