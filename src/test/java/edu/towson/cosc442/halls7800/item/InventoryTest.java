package edu.towson.cosc442.halls7800.item;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class InventoryTest {

    @Test
    void matchingPotionsShareOneSlotTest() {
        Inventory pack = new Inventory(5);

        pack.add(new Potion(Potion.Kind.HEALING, 1));
        pack.add(new Potion(Potion.Kind.HEALING, 2));

        assertEquals(1, pack.size());
        assertEquals(3, pack.get(0).quantity());
    }

    @Test
    void invalidCapacityIsRejectedTest() {
        assertThrows(IllegalArgumentException.class, () -> new Inventory(0));
        assertThrows(IllegalArgumentException.class, () -> new Inventory(27));
    }

    @Test
    void fullPackRejectsAnItemInANewSlotTest() {
        Inventory pack = new Inventory(1);
        assertEquals(true, pack.add(new Potion(Potion.Kind.HEALING, 1)));

        assertFalse(pack.add(new Potion(Potion.Kind.SHIELDING, 1)));
        assertEquals(1, pack.size());
    }

    @Test
    void invalidRemovalCountIsRejectedTest() {
        Inventory pack = new Inventory();
        Potion potion = new Potion(Potion.Kind.HEALING, 2);
        pack.add(potion);

        assertThrows(IllegalArgumentException.class, () -> pack.remove(potion, 0));
        assertThrows(IllegalArgumentException.class, () -> pack.remove(potion, 3));
    }

    @Test
    void removingAnItemOutsideThePackIsRejectedTest() {
        Inventory pack = new Inventory();

        assertThrows(IllegalArgumentException.class,
                () -> pack.remove(new Potion(Potion.Kind.HEALING, 1), 1));
    }

    @Test
    void goldAndNullItemsCannotEnterThePackTest() {
        Inventory pack = new Inventory();

        assertThrows(IllegalArgumentException.class, () -> pack.add(new Gold(10)));
        assertThrows(NullPointerException.class, () -> pack.add(null));
    }
}
