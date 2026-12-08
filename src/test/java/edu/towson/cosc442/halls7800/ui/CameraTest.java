package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CameraTest {

    @Test
    void centersAFloorThatFitsInsideTheViewportTest() {
        assertEquals(-3, Camera.origin(4, 12, 6));
    }

    @Test
    void clampsLargeFloorViewportToBothEdgesTest() {
        assertEquals(0, Camera.origin(1, 10, 30));
        assertEquals(20, Camera.origin(29, 10, 30));
    }

    @Test
    void centersViewportOnPlayerWhenThereIsRoomOnBothSidesTest() {
        assertEquals(15, Camera.origin(20, 10, 40));
    }
}
