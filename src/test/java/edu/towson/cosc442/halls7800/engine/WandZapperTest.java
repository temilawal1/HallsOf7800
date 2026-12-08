package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class WandZapperTest {

    @Test
    void rejectsZappingWithoutVisibleTargetsWithoutSpendingAChargeTest() {
        GameSession game = EngineTestFixtures.newGame();
        Wand wand = new Wand(Wand.Kind.THROTTLING, 2);

        CommandResult result = WandZapper.zap(game, wand);

        assertFalse(result.performed());
        assertEquals(2, wand.charges());
        assertTrue(result.message().contains("nothing in view"));
    }

    @Test
    void throttlingBoltSlowsAndAlertsItsTargetTest() {
        GameSession game = EngineTestFixtures.newGame();
        Monster target = EngineTestFixtures.addMonster(game, MonsterType.GIANT_RAT,
                new Position(4, 1), true);
        Wand wand = new Wand(Wand.Kind.THROTTLING, 2);

        CommandResult result = WandZapper.zap(game, wand);

        assertTrue(result.performed());
        assertEquals(1, wand.charges());
        assertEquals(8, target.effects().remaining(EffectType.SLOWED));
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(game.player().position(), target.lastKnownPlayerPosition());
    }

    @Test
    void fireboltIgnitesGrassAlongItsFlightPathTest() {
        GameSession game = EngineTestFixtures.newGame();
        Position grass = new Position(4, 1);
        game.floor().setTerrain(grass, Terrain.TALL_GRASS);
        EngineTestFixtures.addMonster(game, MonsterType.GIANT_RAT, grass, true);
        Wand wand = new Wand(Wand.Kind.FIREBOLT, 1);

        WandZapper.zap(game, wand);

        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(grass));
        assertEquals(0, wand.charges());
    }

    @Test
    void emptyWandChargeStillUsesATurnButDoesNotEmitZapEventTest() {
        GameSession game = EngineTestFixtures.newGame();
        EngineTestFixtures.addMonster(game, MonsterType.GIANT_RAT, new Position(4, 1), true);
        Wand wand = new Wand(Wand.Kind.INTERRUPTS, 1);
        wand.useCharge();
        int[] zapEvents = {0};
        game.events().subscribe(event -> {
            if (event.type() == GameEvent.Type.WAND_ZAPPED) {
                zapEvents[0]++;
            }
        });

        CommandResult result = WandZapper.zap(game, wand);

        assertTrue(result.performed());
        assertTrue(result.message().contains("no charges"));
        assertEquals(0, zapEvents[0]);
    }
}
