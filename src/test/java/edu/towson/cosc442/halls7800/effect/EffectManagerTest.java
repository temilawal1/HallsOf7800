package edu.towson.cosc442.halls7800.effect;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EffectManagerTest {

    @Test
    void repeatedPoisonIntensifiesTest() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.POISONED, 2, 1);

        assertEquals(2, effects.magnitude(EffectType.POISONED));
        assertEquals(4, effects.remaining(EffectType.POISONED));
    }

    @Test
    void zeroOrNegativeDurationIsInvalidTest() {
        EffectManager effects = new EffectManager();

        assertThrows(IllegalArgumentException.class,
                () -> effects.apply(EffectType.POISONED, 0, 1));
        assertThrows(IllegalArgumentException.class,
                () -> effects.apply(EffectType.POISONED, -1, 1));
    }

    @Test
    void hasteAndSlowCancelInsteadOfStackingTest() {
        EffectManager effects = new EffectManager();

        assertEquals(EffectManager.Outcome.APPLIED, effects.apply(EffectType.HASTED, 4, 0));
        assertEquals(EffectManager.Outcome.CANCELED, effects.apply(EffectType.SLOWED, 4, 0));
        assertFalse(effects.has(EffectType.HASTED));
        assertFalse(effects.has(EffectType.SLOWED));
    }

    @Test
    void burningCannotBeAppliedWhileWetTest() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.WET, 5, 0);

        assertEquals(EffectManager.Outcome.RESISTED, effects.apply(EffectType.BURNING, 5, 2));
        assertFalse(effects.has(EffectType.BURNING));
    }

    @Test
    void repeatingStunnedEffectIsResistedTest() {
        EffectManager effects = new EffectManager();

        assertEquals(EffectManager.Outcome.APPLIED, effects.apply(EffectType.STUNNED, 3, 0));
        assertEquals(EffectManager.Outcome.RESISTED, effects.apply(EffectType.STUNNED, 5, 0));
        assertEquals(3, effects.remaining(EffectType.STUNNED));
    }

    @Test
    void shieldAbsorbsPartOrAllOfIncomingDamageAndThenBreaksTest() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.SHIELDED, 5, 3);

        assertEquals(2, effects.absorb(5));
        assertEquals(0, effects.absorb(0));
        assertFalse(effects.has(EffectType.SHIELDED));
    }

    @Test
    void curingHarmfulEffectsLeavesBenefitsIntactTest() {
        EffectManager effects = new EffectManager();
        effects.apply(EffectType.POISONED, 4, 1);
        effects.apply(EffectType.STUNNED, 4, 0);
        effects.apply(EffectType.HASTED, 4, 0);

        assertEquals(2, effects.cureHarmful());
        assertFalse(effects.has(EffectType.POISONED));
        assertFalse(effects.has(EffectType.STUNNED));
        assertTrue(effects.has(EffectType.HASTED));
    }
}
