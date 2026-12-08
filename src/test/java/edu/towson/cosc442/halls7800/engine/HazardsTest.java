package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class HazardsTest {

    @Test
    void onlyTallGrassCanBeIgnitedAndExistingFireIsNotRefreshedTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position grass = new Position(2, 1);
        Position floor = new Position(3, 1);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);

        assertTrue(Hazards.ignite(game, grass));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
        game.contents().addFire(grass, 2);
        assertFalse(Hazards.ignite(game, grass));
        assertEquals(2, game.contents().fireAt(grass));
        assertFalse(Hazards.ignite(game, floor));
    }

    @Test
    void fireBurnsDownAndTurnsTheLastGrassTileIntoFloorTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position grass = new Position(5, 3);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        assertTrue(Hazards.ignite(game, grass));

        for (int i = 0; i < Hazards.FIRE_DURATION; i++) {
            Hazards.tick(game);
        }

        assertEquals(0, game.contents().fireAt(grass));
        assertEquals(Terrain.FLOOR, game.floor().terrainAt(grass));
    }

    @Test
    void enteringFireBurnsDryCreaturesButNotWetCreaturesTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position fire = game.player().position();
        game.contents().addFire(fire, 2);

        Hazards.enter(game, game.player(), fire);

        assertTrue(game.player().effects().has(EffectType.BURNING));
        assertTrue(game.messages().lastText().contains("step into the flames"));

        game.player().effects().apply(EffectType.WET, 5, 0);
        game.player().effects().remove(EffectType.BURNING);
        Hazards.enter(game, game.player(), fire);
        assertFalse(game.player().effects().has(EffectType.BURNING));
    }
}
