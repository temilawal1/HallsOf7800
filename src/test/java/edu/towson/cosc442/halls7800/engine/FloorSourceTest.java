package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class FloorSourceTest {

    @Test
    void defaultPopulationAndMetadataSupportSimpleFloorSourcesTest() {
        FloorSource source = new FloorSource() {
            @Override
            public Floor createFloor(int depth) {
                Floor floor = new Floor(5, 3, depth, "Custom");
                floor.fill(Terrain.FLOOR);
                floor.setEntrance(new Position(1, 1));
                return floor;
            }

            @Override
            public int deepestDepth() {
                return 0;
            }
        };
        Floor floor = source.createFloor(0);

        assertEquals(0, source.deepestDepth());
        assertTrue(source.populate(floor).monsters().isEmpty());
        assertTrue(source.populate(floor).piles().isEmpty());
        assertTrue(source.welcomeMessage().contains("Atrium"));
        assertFalse(source.isTutorial());
    }
}
