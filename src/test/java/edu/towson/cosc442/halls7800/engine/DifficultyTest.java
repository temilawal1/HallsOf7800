package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class DifficultyTest {

    @Test
    void difficultySettingsMatchPlayerAndScoreTradeoffsTest() {
        assertEquals(10, Difficulty.FRESHMAN.bonusHp());
        assertEquals(-1, Difficulty.FRESHMAN.extraMonsterGroups());
        assertEquals(1, Difficulty.FRESHMAN.extraHealingPotions());
        assertEquals(50, Difficulty.FRESHMAN.scorePercent());
        assertEquals(0, Difficulty.UNDERGRADUATE.bonusHp());
        assertEquals(100, Difficulty.UNDERGRADUATE.scorePercent());
        assertEquals(-5, Difficulty.GRADUATE.bonusHp());
        assertEquals(125, Difficulty.GRADUATE.monsterHpPercent());
        assertEquals(200, Difficulty.GRADUATE.scorePercent());
    }

    @Test
    void easierAndHarderStopAtTheDifficultyBoundariesTest() {
        assertEquals(Difficulty.FRESHMAN, Difficulty.FRESHMAN.easier());
        assertEquals(Difficulty.UNDERGRADUATE, Difficulty.FRESHMAN.harder());
        assertEquals(Difficulty.FRESHMAN, Difficulty.UNDERGRADUATE.easier());
        assertEquals(Difficulty.GRADUATE, Difficulty.UNDERGRADUATE.harder());
        assertEquals(Difficulty.UNDERGRADUATE, Difficulty.GRADUATE.easier());
        assertEquals(Difficulty.GRADUATE, Difficulty.GRADUATE.harder());
    }
}
