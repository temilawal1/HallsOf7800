package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.persist.HighScoreTable;
import edu.towson.cosc442.halls7800.persist.LifetimeStats;
import edu.towson.cosc442.halls7800.progression.Achievement;
import java.util.List;
import java.util.Set;
import javafx.scene.input.KeyCode;
import org.junit.jupiter.api.Test;

class TitleScreenTest {

    @Test
    void wrappingKeepsWordsTogetherAndRespectsLineWidthTest() {
        List<String> lines = TitleScreen.wrap("find the hidden bug", 9);

        assertEquals(List.of("find the", "hidden", "bug"), lines);
    }

    @Test
    void enterStartsANewGameWithDefaultNameAndSelectedDifficultyTest() {
        ActionProbe actions = new ActionProbe();
        TitleScreen screen = new TitleScreen(actions, "  ", Difficulty.UNDERGRADUATE,
                false, new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);

        screen.keyPressed(KeyCode.ENTER);

        assertEquals("Adventurer", actions.startedName);
        assertEquals(Difficulty.UNDERGRADUATE, actions.startedDifficulty);
    }

    @Test
    void escapeQuitsFromTheTitleMenuTest() {
        ActionProbe actions = new ActionProbe();
        TitleScreen screen = new TitleScreen(actions, "Tester", Difficulty.FRESHMAN,
                false, new HighScoreTable(), Set.of(), new LifetimeStats(), 0, null);

        screen.keyPressed(KeyCode.ESCAPE);

        assertEquals(1, actions.quitCalls);
    }

    private static final class ActionProbe implements TitleScreen.Actions {
        private String startedName;
        private Difficulty startedDifficulty;
        private int quitCalls;

        @Override
        public void newGame(String name, Difficulty difficulty) {
            startedName = name;
            startedDifficulty = difficulty;
        }

        @Override
        public void tutorial(String name) {
        }

        @Override
        public void continueGame() {
        }

        @Override
        public void quit() {
            quitCalls++;
        }
    }
}
