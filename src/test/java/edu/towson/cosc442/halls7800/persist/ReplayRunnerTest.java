package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    @Test
    void savedRecordReplaysToTheSameStateTest() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.render(), restored.render());
    }

    @Test
    void savedRecordIncludesActionsSpentStunnedTest() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);
        original.player().applyEffect(EffectType.STUNNED, 2, 0);

        original.submit(new WaitCommand());

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        assertEquals(List.of("W"), saved.actions());
        assertEquals(1, original.turn());
    }

    @Test
    void malformedRunRecordIsRejectedTest() {
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("not a run"));
        assertThrows(IllegalArgumentException.class,
                () -> RunRecord.parse("HALLS7800-RUN 999\nseed=1\ndifficulty=UNDERGRADUATE\nname=Ada\n"));
    }

    @Test
    void runRecordRoundTripPreservesInvalidLookingActionTextAsDataTest() {
        RunRecord record = new RunRecord(7L, Difficulty.UNDERGRADUATE, "Ada", List.of("M:NORTH"));

        RunRecord parsed = RunRecord.parse(record.toText());

        assertEquals(record.seed(), parsed.seed());
        assertEquals(record.difficulty(), parsed.difficulty());
        assertEquals(record.playerName(), parsed.playerName());
        assertTrue(parsed.actions().contains("M:NORTH"));
    }
}
