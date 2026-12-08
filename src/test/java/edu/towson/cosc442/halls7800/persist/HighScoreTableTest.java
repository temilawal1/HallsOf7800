package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import org.junit.jupiter.api.Test;

class HighScoreTableTest {

    private static HighScoreTable.Entry entry(String name, int score) {
        return new HighScoreTable.Entry(score, name, 3, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 500, 1L, "2026-11-09");
    }

    @Test
    void entriesAreKeptHighestFirstTest() {
        HighScoreTable table = new HighScoreTable();
        table.add(entry("Low", 100));
        int rank = table.add(entry("High", 900));

        assertEquals(1, rank);
        assertEquals("High", table.entries().get(0).name());
    }

    @Test
    void tieBreakersPreferDepthThenFewerTurnsTest() {
        HighScoreTable table = new HighScoreTable();
        HighScoreTable.Entry deeper = new HighScoreTable.Entry(
                500, "Deep", 5, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 100, 1L, "2026-11-09");
        HighScoreTable.Entry faster = new HighScoreTable.Entry(
                500, "Fast", 5, GamePhase.DEAD, Difficulty.UNDERGRADUATE, 80, 2L, "2026-11-09");

        table.add(deeper);
        table.add(faster);

        assertEquals("Fast", table.entries().get(0).name());
        assertTrue(table.qualifies(600));
    }

    @Test
    void tableKeepsOnlyTenBestEntriesTest() {
        HighScoreTable table = new HighScoreTable();
        for (int i = 0; i < 12; i++) {
            table.add(entry("Runner" + i, i * 100));
        }

        assertEquals(10, table.entries().size());
        assertEquals("Runner11", table.entries().get(0).name());
        assertFalse(table.qualifies(100));
    }

    @Test
    void malformedHighScoreLinesAreSkippedTest() {
        HighScoreTable table = HighScoreTable.parse(
                "bad line\n"
                + "900|Good|3|DEAD|UNDERGRADUATE|500|1|2026-11-09\n"
                + "oops|Bad|3|NO_SUCH_PHASE|UNDERGRADUATE|500|1|2026-11-09\n");

        assertEquals(1, table.entries().size());
        assertEquals("Good", table.entries().get(0).name());
    }
}
