package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class ExaminerTest {

    @Test
    void describesVisiblePlayerMonsterItemsAndTerrainTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position monsterPosition = new Position(3, 1);
        game.floor().setTerrain(monsterPosition, Terrain.TALL_GRASS);
        EngineTestFixtures.addMonster(game, MonsterType.GIANT_RAT, monsterPosition, true);
        game.placeItem(monsterPosition, new Potion(Potion.Kind.HEALING, 1));

        String playerDescription = Examiner.describe(game, game.player().position());
        String monsterDescription = Examiner.describe(game, monsterPosition);

        assertTrue(playerDescription.contains("That's you, Tester"));
        assertTrue(monsterDescription.toLowerCase().contains("giant rat"));
        assertTrue(monsterDescription.contains("asleep"));
        assertTrue(monsterDescription.contains("On the floor:"));
        assertTrue(monsterDescription.contains("tall grass"));
    }

    @Test
    void distinguishesUnseenTilesFromExploredButCurrentlyHiddenTilesTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position known = new Position(7, 3);
        game.floor().revealAll();
        game.setSightRadius(0);

        assertTrue(Examiner.describe(game, known).contains("You remember"));
        assertTrue(Examiner.describe(game, new Position(-1, 0)).contains("haven't seen"));
    }

    @Test
    void reportsVisibleFireAndDiscoveredTrapsTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position position = new Position(2, 1);
        game.contents().addFire(position, 2);
        game.contents().addTrap(position, new edu.towson.cosc442.halls7800.world.Trap(
                edu.towson.cosc442.halls7800.world.Trap.Type.SPIKE, false));

        String description = Examiner.describe(game, position);

        assertTrue(description.contains("Flames are burning here"));
        assertTrue(description.contains("spike trap"));
    }
}
