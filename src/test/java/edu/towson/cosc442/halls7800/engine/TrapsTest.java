package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.Test;

class TrapsTest {

    @Test
    void alarmWakesMonstersAndRecordsTheTrapTest() {
        GameSession game = EngineTestFixtures.newGame();
        Monster monster = EngineTestFixtures.addMonster(game, MonsterType.GIANT_RAT,
                new Position(4, 2), true);
        Trap alarm = new Trap(Trap.Type.ALARM, true);

        Traps.trigger(game, alarm);

        assertTrue(!alarm.isHidden());
        assertEquals(Monster.State.HUNTING, monster.state());
        assertEquals(game.player().position(), monster.lastKnownPlayerPosition());
        assertEquals(1, game.stats().trapsTriggered());
        assertTrue(game.messages().lastText().contains("Everything on this floor heard that"));
    }

    @Test
    void poisonNeedleAndSnareApplyTheirStatusEffectsTest() {
        GameSession poisoned = EngineTestFixtures.newGame();
        Trap needle = new Trap(Trap.Type.POISON_NEEDLE, true);

        Traps.trigger(poisoned, needle);

        assertTrue(poisoned.player().effects().has(EffectType.POISONED));
        assertEquals(5, poisoned.player().effects().remaining(EffectType.POISONED));
        assertEquals(1, poisoned.player().effects().magnitude(EffectType.POISONED));

        GameSession snared = EngineTestFixtures.newGame();
        Traps.trigger(snared, new Trap(Trap.Type.SNARE, true));

        assertTrue(snared.player().effects().has(EffectType.STUNNED));
    }

    @Test
    void teleporterMovesPlayerToAnUnoccupiedDistantTileTest() {
        GameSession game = new GameSession(EngineTestFixtures.SEED,
                new FixedFloorSource().add("Wide room",
                        "###############",
                        "#@............#",
                        "#.............#",
                        "#.............#",
                        "###############"), "Tester");
        game.setRng(RandomStream.EFFECTS, alwaysLowestValue());
        Position start = game.player().position();

        Traps.trigger(game, new Trap(Trap.Type.TELEPORTER, true));

        assertNotEquals(start, game.player().position());
        assertTrue(start.distanceTo(game.player().position()) > 6);
        assertTrue(game.floor().isPassable(game.player().position()));
    }

    @Test
    void trapdoorMovesToNextFloorWhenOneIsAvailableAndJamsAtTheLastFloorTest() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Top", "#####", "#@..#", "#####")
                .add("Middle", "#####", "#<..#", "#####")
                .add("Bottom", "#####", "#<..#", "#####");
        GameSession falling = new GameSession(EngineTestFixtures.SEED, source, "Tester");
        Traps.trigger(falling, new Trap(Trap.Type.TRAPDOOR, true));
        assertEquals(1, falling.depth());

        GameSession jammed = EngineTestFixtures.newGame();
        Traps.trigger(jammed, new Trap(Trap.Type.TRAPDOOR, true));
        assertEquals(0, jammed.depth());
        assertTrue(jammed.messages().lastText().contains("jammed"));
    }

    @Test
    void flameVentIgnitesNearbyGrassAndSpikesDealDeterministicDamageTest() {
        GameSession fire = EngineTestFixtures.newGame();
        Position grass = new Position(2, 1);
        fire.floor().setTerrain(grass, Terrain.TALL_GRASS);
        Traps.trigger(fire, new Trap(Trap.Type.FLAME_VENT, true));
        assertEquals(Hazards.FIRE_DURATION, fire.contents().fireAt(grass));
        assertTrue(fire.player().effects().has(EffectType.BURNING));

        GameSession spikes = EngineTestFixtures.newGame();
        spikes.setRng(RandomStream.EFFECTS, alwaysLowestValue());
        int hp = spikes.player().hp();
        Traps.trigger(spikes, new Trap(Trap.Type.SPIKE, true));
        assertEquals(hp - 2, spikes.player().hp());
    }

    private static Rng alwaysLowestValue() {
        return new Rng() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public int nextInt(int bound) {
                return 0;
            }

            @Override
            public double nextDouble() {
                return 0;
            }
        };
    }
}
