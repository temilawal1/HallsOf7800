package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Weapon;
import org.junit.jupiter.api.Test;

class PickUpCommandTest {

    @Test
    void picksUpTopItemAndAddsItToThePackTest() {
        GameSession game = EngineTestFixtures.newGame();
        Potion bottom = new Potion(Potion.Kind.POISON, 1);
        Potion top = new Potion(Potion.Kind.BLINDNESS, 1);
        game.placeItem(game.player().position(), bottom);
        game.placeItem(game.player().position(), top);

        CommandResult result = new PickUpCommand().execute(game);

        assertTrue(result.performed());
        assertTrue(game.player().inventory().contains(top));
        assertFalse(game.player().inventory().contains(bottom));
        assertEquals(1, game.itemsAt(game.player().position()).size());
        assertEquals("G", new PickUpCommand().encode());
    }

    @Test
    void goldGoesToPurseAndUpdatesRunStatisticsTest() {
        GameSession game = EngineTestFixtures.newGame();
        Gold gold = new Gold(17);
        game.placeItem(game.player().position(), gold);
        int packSize = game.player().inventory().size();

        CommandResult result = new PickUpCommand().execute(game);

        assertTrue(result.performed());
        assertEquals(17, game.player().gold());
        assertEquals(17, game.stats().goldCollected());
        assertEquals(packSize, game.player().inventory().size());
        assertTrue(game.itemsAt(game.player().position()).isEmpty());
    }

    @Test
    void emptyTileAndFullPackAreRejectedWithoutRemovingTheItemTest() {
        GameSession empty = EngineTestFixtures.newGame();
        assertFalse(new PickUpCommand().execute(empty).performed());

        GameSession full = EngineTestFixtures.newGame();
        while (!full.player().inventory().isFull()) {
            full.player().inventory().add(new Weapon(Weapon.Kind.DAGGER, 0, true));
        }
        Weapon floorItem = new Weapon(Weapon.Kind.SPEAR, 0, true);
        full.placeItem(full.player().position(), floorItem);

        CommandResult result = new PickUpCommand().execute(full);

        assertFalse(result.performed());
        assertTrue(result.message().contains("pack is full"));
        assertTrue(full.itemsAt(full.player().position()).contains(floorItem));
    }
}
