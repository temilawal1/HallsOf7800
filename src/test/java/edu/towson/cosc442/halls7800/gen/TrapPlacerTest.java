package edu.towson.cosc442.halls7800.gen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapPlacerTest {

    @Test
    void trapdoorsAreExcludedFromGuardianFloorsAndTheFloorsBeforeThemTest() {
        for (int depth : new int[] {2, 3, 5, 6, 8, 9}) {
            assertEquals(0, TrapPlacer.tableFor(depth).weightOf(Trap.Type.TRAPDOOR),
                    "depth " + depth);
        }

        assertTrue(TrapPlacer.tableFor(1).weightOf(Trap.Type.TRAPDOOR) > 0);
    }

    @Test
    void trapTypesUnlockAtTheirDocumentedDepthsTest() {
        assertEquals(0, TrapPlacer.tableFor(1).weightOf(Trap.Type.POISON_NEEDLE));
        assertTrue(TrapPlacer.tableFor(2).weightOf(Trap.Type.POISON_NEEDLE) > 0);
        assertEquals(0, TrapPlacer.tableFor(2).weightOf(Trap.Type.TELEPORTER));
        assertTrue(TrapPlacer.tableFor(3).weightOf(Trap.Type.TELEPORTER) > 0);
        assertEquals(0, TrapPlacer.tableFor(3).weightOf(Trap.Type.FLAME_VENT));
        assertTrue(TrapPlacer.tableFor(4).weightOf(Trap.Type.FLAME_VENT) > 0);
    }

    @Test
    void trapCountGrowsWithDepthTest() {
        assertEquals(1, TrapPlacer.trapCount(0));
        assertEquals(2, TrapPlacer.trapCount(3));
        assertEquals(6, TrapPlacer.trapCount(10));
    }
}
