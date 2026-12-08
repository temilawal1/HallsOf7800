package edu.towson.cosc442.halls7800.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.combat.DamageType;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class MonsterTest {

    @Test
    void sleepingMonsterWakesWhenAlertedTest() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), true);

        assertTrue(monster.isAsleep());
        monster.alert();
        assertEquals(Monster.State.HUNTING, monster.state());
        assertFalse(monster.isAsleep());
    }

    @Test
    void frightenKeepsLongestFearDurationAndCountdownStopsAtZeroTest() {
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(2, 2), false);

        monster.frighten(3);
        monster.frighten(1);
        assertEquals(3, monster.fearTurns());
        assertEquals(Monster.State.FLEEING, monster.state());

        monster.countDownFear();
        monster.countDownFear();
        monster.countDownFear();
        monster.countDownFear();
        assertEquals(0, monster.fearTurns());
    }

    @Test
    void monsterTypeImmunitiesAndSplitGenerationAreTrackedTest() {
        Monster ooze = new Monster(MonsterType.MEMORY_LEAK_OOZE, new Position(1, 1), false);
        ooze.setGeneration(2);
        ooze.incrementGeneration();

        assertTrue(ooze.isImmuneTo(DamageType.POISON));
        assertEquals(3, ooze.generation());
    }

    @Test
    void nullMonsterTypeOrStateIsRejectedTest() {
        assertThrows(NullPointerException.class,
                () -> new Monster(null, new Position(1, 1), false));
        Monster monster = new Monster(MonsterType.GIANT_RAT, new Position(1, 1), false);
        assertThrows(NullPointerException.class, () -> monster.setState(null));
    }
}
