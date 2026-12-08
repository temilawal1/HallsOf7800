package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TileRendererTest {

    @Test
    void tileVariationHashIsStableAndNonNegativeTest() {
        int first = TileRenderer.hash(12, 7);

        assertEquals(first, TileRenderer.hash(12, 7));
        assertTrue(first >= 0);
    }

    @Test
    void differentTileCoordinatesProduceDifferentVariationSeedsTest() {
        assertNotEquals(TileRenderer.hash(12, 7), TileRenderer.hash(13, 7));
    }
}
