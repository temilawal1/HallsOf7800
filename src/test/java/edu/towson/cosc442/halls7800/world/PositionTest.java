package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void stepEastIncreasesColumnTest() {
        assertEquals(new Position(4, 2), new Position(3, 2).step(Direction.EAST));
    }

    @Test
    void stepNorthDecreasesRowTest() {
        assertEquals(new Position(3, 1), new Position(3, 2).step(Direction.NORTH));
    }
}
