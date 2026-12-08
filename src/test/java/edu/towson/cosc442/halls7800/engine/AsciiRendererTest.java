package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.world.Floor;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AsciiRendererTest {

    @Test
    void fogHidesUnexploredOverlaysAndPlayerDrawsLastTest() {
        Floor floor = new Floor(5, 3, 0, "Room");
        floor.fill(Terrain.FLOOR);
        floor.updateVisibility(List.of(new Position(1, 1), new Position(2, 1)));

        String rendered = AsciiRenderer.render(floor, new Position(1, 1), true,
                Map.of(new Position(1, 1), 'M', new Position(2, 1), 'M', new Position(3, 1), 'I'));

        assertEquals("     \n @M  \n     ", rendered);
    }

    @Test
    void fullMapRenderShowsTerrainAndOverlayWithoutTrailingNewlineTest() {
        Floor floor = new Floor(4, 3, 0, "Room");
        floor.fill(Terrain.WALL);
        floor.setTerrain(new Position(1, 1), Terrain.FLOOR);

        String rendered = AsciiRenderer.render(floor, null, false, Map.of(new Position(1, 1), 'X'));

        assertEquals("####\n#X##\n####", rendered);
    }
}
