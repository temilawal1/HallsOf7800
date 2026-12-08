package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import org.junit.jupiter.api.Test;

class RunStatsTest {

    @Test
    void countersIgnoreNegativeAmountsAndTrackPositiveTotalsTest() {
        RunStats stats = new RunStats();

        stats.addDamageDealt(-5);
        stats.addDamageTaken(-2);
        stats.addGoldCollected(-100);
        stats.addDamageDealt(12);
        stats.addDamageTaken(7);
        stats.addGoldCollected(40);

        assertEquals(12, stats.damageDealt());
        assertEquals(7, stats.damageTaken());
        assertEquals(40, stats.goldCollected());
    }

    @Test
    void repeatedKillsAreGroupedAndTotalledTest() {
        RunStats stats = new RunStats();

        stats.recordKill(MonsterType.GIANT_RAT);
        stats.recordKill(MonsterType.GIANT_RAT);
        stats.recordKill(MonsterType.MUTANT);

        assertEquals(2, stats.killsByType().get(MonsterType.GIANT_RAT));
        assertEquals(1, stats.killsByType().get(MonsterType.MUTANT));
        assertEquals(3, stats.totalKills());
    }

    @Test
    void potionScrollTrapBossAndDeathCountersWorkIndependentlyTest() {
        RunStats stats = new RunStats();

        stats.recordPotion();
        stats.recordPotion();
        stats.recordScroll();
        stats.recordTrap();
        stats.recordBoss();
        stats.recordBoss();

        assertEquals(2, stats.potionsDrunk());
        assertEquals(1, stats.scrollsRead());
        assertEquals(1, stats.trapsTriggered());
        assertEquals(2, stats.bossesDefeated());
        assertNull(stats.causeOfDeath());

        stats.setCauseOfDeath("overcome by poison");
        assertEquals("overcome by poison", stats.causeOfDeath());
    }
}
