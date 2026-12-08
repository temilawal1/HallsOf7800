package edu.towson.cosc442.halls7800.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import javafx.scene.canvas.Canvas;
import org.junit.jupiter.api.Test;

class SymbolLegendTest {

    @Test
    void drawsEveryLegendEntryOnBothSidesOfTheColumnBreakpointTest() {
        assertDoesNotThrow(() -> drawLegend(899, 600));
        assertDoesNotThrow(() -> drawLegend(900, 600));
    }

    private static void drawLegend(int width, int height) {
        Canvas canvas = new Canvas(width, height);
        SymbolLegend.draw(canvas.getGraphicsContext2D(), width, height);
    }
}
