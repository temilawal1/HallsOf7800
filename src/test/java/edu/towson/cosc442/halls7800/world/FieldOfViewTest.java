package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class FieldOfViewTest {

    @Test
    void wallHidesTilesBehindItTest() {
        Floor floor = FloorParser.parse("test", 1,
                "#########",
                "#@..#...#",
                "#########");

        Set<Position> visible = FieldOfView.compute(floor, new Position(1, 1), 8);

        assertTrue(visible.contains(new Position(3, 1)));
        assertTrue(visible.contains(new Position(4, 1)), "the wall itself is visible");
        assertFalse(visible.contains(new Position(5, 1)));
    }

    @Test
    void negativeRadiusIsRejectedTest() {
        Floor floor = FloorParser.parse("test", 1, "#####", "#@..#", "#####");

        assertThrows(IllegalArgumentException.class,
                () -> FieldOfView.compute(floor, new Position(1, 1), -1));
    }

    @Test
    void zeroRadiusOnlyShowsOriginTest() {
        Floor floor = FloorParser.parse("test", 1, "#####", "#@..#", "#####");

        Set<Position> visible = FieldOfView.compute(floor, new Position(1, 1), 0);

        assertEquals(1, visible.size());
        assertTrue(visible.contains(new Position(1, 1)));
    }

    @Test
    void outOfBoundsOriginProducesNoVisibilityTest() {
        Floor floor = FloorParser.parse("test", 1, "#####", "#@..#", "#####");

        assertTrue(FieldOfView.compute(floor, new Position(-1, 1), 8).isEmpty());
    }
}
