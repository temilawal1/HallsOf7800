package edu.towson.cosc442.halls7800.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ProgressionTest {

    @Test
    void experienceThresholdAndLevelBoundariesAreExactTest() {
        assertEquals(1, Experience.levelFor(0));
        assertEquals(1, Experience.levelFor(7));
        assertEquals(2, Experience.levelFor(8));
        assertEquals(3, Experience.levelFor(20));
        assertEquals(15, Experience.levelFor(Integer.MAX_VALUE));

        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(0));
        assertThrows(IllegalArgumentException.class, () -> Experience.thresholdFor(16));
    }

    @Test
    void perkAndEvasionMilestonesFollowTheirIntervalsTest() {
        assertTrue(Experience.grantsPerk(3));
        assertTrue(Experience.grantsPerk(15));
        assertFalse(Experience.grantsPerk(4));
        assertTrue(Experience.grantsEvasion(2));
        assertFalse(Experience.grantsEvasion(3));
    }

    @Test
    void gainingALevelRaisesHpAndCanOfferPerksTest() {
        Player player = new Player("Tester", new Position(1, 1));
        SplitMixRng rng = new SplitMixRng(42L);

        player.gainExperience(976, rng);

        assertEquals(15, player.level());
        assertEquals(100, player.maxHp());
        assertEquals(976, player.experience());
    }

    @Test
    void toughnessPerkRaisesMaximumHpAndHealsTheGainedAmountTest() {
        Player player = new Player("Tester", new Position(1, 1));
        player.gainExperience(20, new ScriptedRng(0, 0, 0, 0, 0, 0, 0));

        assertEquals(3, player.level());
        assertEquals(40, player.maxHp());
        assertEquals(3, player.perkChoices().size());

        Perk chosen = player.perkChoices().get(0);
        assertTrue(player.choosePerk(chosen, new ScriptedRng()));
        assertTrue(player.hasPerk(chosen));
        assertTrue(player.perkChoices().isEmpty());
        assertEquals(chosen == Perk.TOUGHNESS ? 50 : 40, player.maxHp());
    }
}
