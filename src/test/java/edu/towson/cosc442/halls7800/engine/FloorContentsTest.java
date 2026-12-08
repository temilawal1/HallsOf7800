package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.item.Gold;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import java.util.List;
import org.junit.jupiter.api.Test;

class FloorContentsTest {

    private static final Position TILE = new Position(2, 2);

    @Test
    void tracksMonsterAndNpcLocationsAndReturnsReadOnlyCollectionsTest() {
        FloorContents contents = new FloorContents();
        Monster monster = new Monster(MonsterType.GIANT_RAT, TILE, false);
        contents.addMonster(monster);

        assertEquals(monster, contents.monsterAt(TILE));
        assertTrue(contents.removeMonster(monster));
        assertFalse(contents.removeMonster(monster));
        assertEquals(null, contents.monsterAt(TILE));
        assertThrows(UnsupportedOperationException.class,
                () -> contents.monsters().add(new Monster(MonsterType.GIANT_RAT, TILE, false)));
        assertThrows(NullPointerException.class, () -> contents.addMonster(null));
    }

    @Test
    void mergesStackableItemsAndRemovesEmptyPilesTest() {
        FloorContents contents = new FloorContents();
        Potion first = new Potion(Potion.Kind.POISON, 2);
        contents.addItem(TILE, first);
        contents.addItem(TILE, new Potion(Potion.Kind.POISON, 3));
        contents.addItem(TILE, new Gold(5));

        assertEquals(5, first.quantity());
        assertEquals(2, contents.itemStackCount());
        assertEquals(List.of(first), contents.itemsAt(TILE).stream()
                .filter(Potion.class::isInstance).toList());
        assertTrue(contents.removeItem(TILE, first));
        assertTrue(contents.removeItem(TILE, contents.itemsAt(TILE).get(0)));
        assertTrue(contents.piles().isEmpty());
        assertFalse(contents.removeItem(TILE, first));
    }

    @Test
    void managesTrapsAndBurnDurationsTest() {
        FloorContents contents = new FloorContents();
        Trap trap = new Trap(Trap.Type.SNARE, true);
        contents.addTrap(TILE, trap);
        contents.addFire(TILE, 3);

        assertEquals(trap, contents.trapAt(TILE));
        assertEquals(3, contents.fireAt(TILE));
        assertEquals(1, contents.traps().size());
        assertThrows(IllegalArgumentException.class, () -> contents.addFire(TILE, 0));
        contents.removeFire(TILE);
        assertEquals(0, contents.fireAt(TILE));
        assertTrue(contents.fires().isEmpty());
    }
}
