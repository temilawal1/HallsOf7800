package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EquipmentTest {

    @Test
    void weaponUpgradesIncreaseDamageAccuracyAndValueTest() {
        Weapon dagger = new Weapon(Weapon.Kind.DAGGER, 2, true);

        assertEquals(4, dagger.accuracyBonus());
        assertEquals(4, dagger.profile(6).minDamage());
        assertEquals(6, dagger.profile(6).maxDamage());
        assertEquals(30, dagger.value());
        assertTrue(dagger.isKnown());
    }

    @Test
    void armorUpgradeCannotReduceArmorBelowZeroTest() {
        Armor leather = new Armor(Armor.Kind.LEATHER, -10, true);

        assertTrue(leather.isCursed());
        assertEquals(0, leather.armorValue());
        assertEquals(1, leather.value());
    }

    @Test
    void revealingAndLiftingCurseUpdatesEquipmentStateTest() {
        Weapon axe = new Weapon(Weapon.Kind.WAR_AXE, -1, false);

        assertEquals("war axe", axe.name(null));
        axe.reveal();
        assertTrue(axe.isKnown());
        assertEquals("-1 war axe", axe.name(null));

        axe.removeCurse();
        assertFalse(axe.isCursed());
        assertEquals(0, axe.upgrade());
        assertEquals("+0 war axe", axe.name(null));
    }

    @Test
    void weaponWithNullKindIsRejectedTest() {
        assertThrows(NullPointerException.class, () -> new Weapon(null, 0, true));
    }
}
