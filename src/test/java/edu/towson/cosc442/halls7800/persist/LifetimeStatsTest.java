package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GamePhase;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import org.junit.jupiter.api.Test;

class LifetimeStatsTest {

    private GameSession newGame(GamePhase phase) {
        GameSession game = new GameSession(
                42L,
                new FixedFloorSource().add("Room", "#####", "#@..#", "#####"),
                "Tester");
        if (phase == GamePhase.VICTORY) {
            game.endGame(GamePhase.VICTORY, "win");
        } else if (phase == GamePhase.DEAD) {
            game.endGame(GamePhase.DEAD, "dead");
        }
        return game;
    }

    @Test
    void recordsAWinAndTracksBestAndAverageValuesTest() {
        LifetimeStats stats = new LifetimeStats();
        GameSession win = newGame(GamePhase.VICTORY);

        stats.record(win, 500);

        assertEquals(1, stats.runs());
        assertEquals(1, stats.wins());
        assertEquals(0, stats.deaths());
        assertEquals(500, stats.bestScore());
        assertEquals(1, stats.runsByDifficulty().get(Difficulty.UNDERGRADUATE));
    }

    @Test
    void recordsADeathCauseAndMostCommonCauseTest() {
        LifetimeStats stats = new LifetimeStats();
        GameSession dead = newGame(GamePhase.DEAD);
        dead.stats().setCauseOfDeath("poison");
        stats.record(dead, 100);

        assertEquals(1, stats.deaths());
        assertEquals("poison", stats.mostCommonCause());
        assertEquals(1, stats.causesOfDeath().get("poison"));
    }

    @Test
    void emptyStatsAndMalformedTextUseSafeDefaultsTest() {
        LifetimeStats empty = new LifetimeStats();
        assertEquals(0, empty.winPercent());
        assertEquals(0, empty.averageTurns());
        assertNull(empty.mostCommonCause());

        LifetimeStats parsed = LifetimeStats.parse(
                "runs=2\nwins=bad\ngoldCollected=not-a-number\n"
                + "difficulty:NOT_A_REAL_DIFFICULTY=4\ncause:poison=3\n");

        assertEquals(2, parsed.runs());
        assertEquals(0, parsed.wins());
        assertEquals(3, parsed.causesOfDeath().get("poison"));
        assertTrue(parsed.runsByDifficulty().isEmpty());
    }

    @Test
    void textRoundTripPreservesRecordedTotalsAndIgnoreUnknownLinesTest() {
        LifetimeStats stats = new LifetimeStats();
        stats.record(newGame(GamePhase.VICTORY), 900);
        stats.record(newGame(GamePhase.DEAD), 400);

        LifetimeStats parsed = LifetimeStats.parse(stats.toText());

        assertEquals(stats.runs(), parsed.runs());
        assertEquals(stats.wins(), parsed.wins());
        assertEquals(stats.deaths(), parsed.deaths());
        assertEquals(stats.bestScore(), parsed.bestScore());
        assertEquals(stats.runsByDifficulty(), parsed.runsByDifficulty());
    }
}
