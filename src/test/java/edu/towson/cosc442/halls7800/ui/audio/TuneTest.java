package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class TuneTest {

    @Test
    void parsesNotesRestsAndTotalMusicalLengthTest() {
        List<Tune.Note> notes = Tune.parse("C4:2 R:1 | D#4:3");

        assertEquals(3, notes.size());
        assertEquals(60, notes.get(0).midi());
        assertEquals(-1, notes.get(1).midi());
        assertEquals(6, Tune.lengthOf("C4:2 R:1 | D#4:3"));
    }

    @Test
    void titleAndVictoryTunesHaveExpectedLoopBehaviorTest() {
        assertTrue(Tune.TITLE.loops());
        assertFalse(Tune.VICTORY.loops());
        assertFalse(Tune.DEFEAT.loops());
    }

    @Test
    void renderedTuneProducesMonoPcmDataTest() {
        byte[] rendered = Tune.TITLE.render(0.3);

        assertTrue(rendered.length > 0);
        assertEquals(0, rendered.length % 2);
    }

    @Test
    void completedGameSelectsTheMatchingJingleTest() {
        GameSession game = new GameSession(1L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"), "Tester");

        assertEquals(Tune.ATRIUM, Tune.forSession(game));
        game.endGame(GamePhase.VICTORY, "won");
        assertEquals(Tune.VICTORY, Tune.forSession(game));
    }
}
