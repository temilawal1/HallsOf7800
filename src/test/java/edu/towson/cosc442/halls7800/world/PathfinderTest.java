package edu.towson.cosc442.halls7800.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PathfinderTest {

    @Test
    void findsShortestPathAroundAWallTest() {
        Floor floor = FloorParser.parse("test", 1,
                "#######",
                "#@.#..#",
                "#..#..#",
                "#.....#",
                "#######");

        List<Position> path = Pathfinder.findPath(floor, new Position(1, 1), new Position(5, 1));

        assertEquals(new Position(5, 1), path.get(path.size() - 1));
        // 6, not 5: diagonal steps may not cut the corner at the bottom of the wall.
        assertEquals(6, path.size());
    }

    @Test
    void samePositionAndOutOfBoundsGoalReturnNoPathTest() {
        Floor floor = FloorParser.parse("test", 1, "#####", "#@..#", "#####");
        Position start = new Position(1, 1);

        assertTrue(Pathfinder.findPath(floor, start, start).isEmpty());
        assertTrue(Pathfinder.findPath(floor, start, new Position(-1, 1)).isEmpty());
    }

    @Test
    void completelySeparatedTargetsAreUnreachableTest() {
        Floor floor = FloorParser.parse("test", 1,
                "#######",
                "#@#...#",
                "#.#...#",
                "#.#...#",
                "#######");

        assertTrue(Pathfinder.findPath(floor, new Position(1, 1), new Position(5, 3)).isEmpty());
    }

    @Test
    void blockedGoalIsNotTreatedAsBlockedForPathingTest() {
        Floor floor = FloorParser.parse("test", 1, "#####", "#@..#", "#####");
        Position goal = new Position(3, 1);

        List<Position> path = Pathfinder.findPath(
                floor, new Position(1, 1), goal, false, p -> p.equals(goal));

        assertEquals(goal, path.get(path.size() - 1));
    }
}
