package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.towson.cosc442.halls7800.world.Direction;
import org.junit.jupiter.api.Test;

class CommandCodecTest {

    @Test
    void decodesEveryTimedCommandTokenIntoItsCommandTest() {
        assertEquals(new MoveCommand(Direction.NORTH), CommandCodec.decode("M:NORTH"));
        assertInstanceOf(WaitCommand.class, CommandCodec.decode("W"));
        assertInstanceOf(SearchCommand.class, CommandCodec.decode("F"));
        assertInstanceOf(PickUpCommand.class, CommandCodec.decode("G"));
        assertInstanceOf(StairsCommand.class, CommandCodec.decode("S:D"));
        assertEquals("S:D", CommandCodec.decode("S:D").encode());
        assertInstanceOf(StairsCommand.class, CommandCodec.decode("S:U"));
        assertEquals("S:U", CommandCodec.decode("S:U").encode());
        assertInstanceOf(CloseDoorCommand.class, CommandCodec.decode("X:EAST"));
        assertEquals("X:EAST", CommandCodec.decode("X:EAST").encode());
        assertInstanceOf(CloseDoorCommand.class, CommandCodec.decode("X:*"));
        assertEquals("X:*", CommandCodec.decode("X:*").encode());
        assertEquals(new DropCommand(2), CommandCodec.decode("R:2"));
        assertEquals(new UseItemCommand(3), CommandCodec.decode("U:3"));
        assertEquals(new ThrowCommand(4), CommandCodec.decode("T:4"));
    }

    @Test
    void recognizesMenuTokensAsActionsRatherThanTimedCommandsTest() {
        assertNull(CommandCodec.decode("BUY:0"));
        assertNull(CommandCodec.decode("SELL:2"));
        assertNull(CommandCodec.decode("PERK:TOUGHNESS"));
        assertNull(CommandCodec.decode("SHOP:CLOSE"));
    }

    @Test
    void rejectsUnknownAndMalformedTimedTokensTest() {
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("NOPE"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("M:UP"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("R:not-a-number"));
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.decode("X:"));
    }

    @Test
    void appliesDecodedCommandToTheSessionTest() {
        GameSession game = EngineTestFixtures.newGame();

        CommandCodec.apply(game, "W");

        assertEquals(1, game.turn());
        assertEquals(1, game.recording().size());
    }
}
