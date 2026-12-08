package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

class DropCommandTest {

    @Test
    void dropsTheWholeStackFromThePackOntoThePlayerTileTest() {
        GameSession game = EngineTestFixtures.newGame();
        Potion stack = new Potion(Potion.Kind.POISON, 3);
        assertTrue(game.player().inventory().add(stack));
        int slot = game.player().inventory().indexOf(stack);

        CommandResult result = new DropCommand(slot).execute(game);

        assertTrue(result.performed());
        assertFalse(game.player().inventory().contains(stack));
        assertTrue(game.itemsAt(game.player().position()).contains(stack));
        assertTrue(result.message().contains("drop"));
        assertEquals("R:" + slot, new DropCommand(slot).encode());
    }

    @Test
    void unequipsDroppableGearButKeepsCursedGearEquippedTest() {
        GameSession game = EngineTestFixtures.newGame();
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        assertTrue(game.player().inventory().add(weapon));
        game.player().setWeapon(weapon);
        int slot = game.player().inventory().indexOf(weapon);

        assertTrue(new DropCommand(slot).execute(game).performed());
        assertNull(game.player().weapon());
        assertTrue(game.itemsAt(game.player().position()).contains(weapon));

        Weapon cursed = new Weapon(Weapon.Kind.DAGGER, -1, true);
        assertTrue(game.player().inventory().add(cursed));
        game.player().setWeapon(cursed);
        int cursedSlot = game.player().inventory().indexOf(cursed);
        CommandResult rejected = new DropCommand(cursedSlot).execute(game);

        assertFalse(rejected.performed());
        assertTrue(game.player().inventory().contains(cursed));
        assertEquals(cursed, game.player().weapon());
    }

    @Test
    void invalidSlotIsRejectedWithoutDroppingAnythingTest() {
        GameSession game = EngineTestFixtures.newGame();

        CommandResult result = new DropCommand(-1).execute(game);

        assertFalse(result.performed());
        assertTrue(result.message().contains("don't have"));
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }
}
